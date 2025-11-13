package org.jeecg.modules.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.activity.entity.ActivityParticipant;
import org.jeecg.modules.activity.mapper.ActivityMapper;
import org.jeecg.modules.activity.mapper.ActivityParticipantMapper;
import org.jeecg.modules.activity.service.IActivityService;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.modules.organization.entity.Organization;
import org.jeecg.modules.organization.mapper.OrganizationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description: 活动表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Service
public class ActivityServiceImpl extends ServiceImpl<ActivityMapper, Activity> implements IActivityService {
    @Resource
    private OrganizationMapper mapper;
    @Autowired
    private ActivityParticipantMapper participantMapper;
    @Autowired
    private ActivityMapper activityMapper;
    @Resource
    private ISysBaseAPI sysBaseAPI;

    /**
     * @param records
     * @return
     */
    @Override
    public List<Activity> updateOrganization(List<Activity> records) {
        List<Organization> organizations = mapper.selectList(null);
        Map<String, String> id2NameMap = organizations.stream().collect(Collectors.toMap(Organization::getId, Organization::getName));
        for (Activity record : records) {
            record.setOrganization(id2NameMap.getOrDefault(record.getOrganizationId(), "未知社团"));
        }
        return records;
    }

    /**
     * @param activityId
     * @return
     */
    @Override
    public Result<Object> joinActivity(String activityId) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = user.getId();

        // 检查活动是否存在
        Activity activity = this.getById(activityId);
        if (activity == null) {
            throw new JeecgBootException("活动不存在");
        }

        // 检查是否已经参加
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId)
                .eq("user_id", userId);

        if (participantMapper.selectCount(queryWrapper) > 0) {
            return Result.error("您已经参加过该活动");
        }

        // 添加参与记录
        ActivityParticipant participant = new ActivityParticipant();
        participant.setActivityId(activityId);
//        userId 是对应 activity 的 organization_id -> leaderId
        String leaderId = activityMapper.getLeaderIdByActivityId(activityId);
//        如果 leaderId 和 userId 相同说明在自己申请自己的活动：不支持
        if (userId.equals(leaderId)) {
            return Result.error("该活动是您自己组织的，没必要申请！");
        }
        participant.setUserId(leaderId);
        participant.setVolunteerId(userId);
        participant.setSignUpTime(new Date());
//        初始化状态为已申请，然后管理员和协会会长能看到申请情况
        participant.setStatus("4");
        participantMapper.insert(participant);
        return Result.OK("报名成功");
    }

    /**
     * 重写分页方法，实现基于角色的数据权限控制
     * @param page 分页参数
     * @param queryWrapper 查询条件
     * @param <E> 分页类型
     * @return 分页结果
     */
    @Override
    public <E extends IPage<Activity>> E page(E page, Wrapper<Activity> queryWrapper) {
        // 获取当前用户
        LoginUser currentUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        
        if (currentUser != null) {
            String username = currentUser.getUsername();
            String userId = currentUser.getId();
            
            // 获取用户角色
            Set<String> roleSet = sysBaseAPI.getUserRoleSet(username);
            
            // 处理查询条件
            if (queryWrapper instanceof QueryWrapper) {
                QueryWrapper<Activity> query = (QueryWrapper<Activity>) queryWrapper;
                
                // 协会会长：只能查看自己管理的协会发布的活动或自己参加的活动
                if (roleSet.contains("hr")) {
                    // 查询用户管理的组织ID
                    QueryWrapper<Organization> orgQuery = new QueryWrapper<>();
                    orgQuery.eq("leader_id", userId);
                    List<Organization> managedOrgs = mapper.selectList(orgQuery);
                    List<String> managedOrgIds = managedOrgs.stream()
                            .map(Organization::getId)
                            .collect(Collectors.toList());
                    
                    // 查询用户参与的活动ID
                    QueryWrapper<ActivityParticipant> participantQuery = new QueryWrapper<>();
                    participantQuery.eq("volunteer_id", userId);
                    List<ActivityParticipant> participations = participantMapper.selectList(participantQuery);
                    List<String> participatedActivityIds = participations.stream()
                            .map(ActivityParticipant::getActivityId)
                            .collect(Collectors.toList());
                    
                    // 构建OR条件：活动所属组织是用户管理的 OR 用户参与了该活动
                    if (!managedOrgIds.isEmpty() && !participatedActivityIds.isEmpty()) {
                        query.and(wrapper -> wrapper
                                .in("organization_id", managedOrgIds)
                                .or()
                                .in("id", participatedActivityIds));
                    } else if (!managedOrgIds.isEmpty()) {
                        query.in("organization_id", managedOrgIds);
                    } else if (!participatedActivityIds.isEmpty()) {
                        query.in("id", participatedActivityIds);
                    } else {
                        // 如果两个列表都为空，则不返回任何数据
                        query.eq("id", "-1"); // 使用一个不存在的ID确保不返回数据
                    }
                }
                // 管理员 admin：无需过滤，查询全部
                // 其他角色按需处理
            }
        }
        
        // 执行分页查询
        return super.page(page, queryWrapper);
    }
}
