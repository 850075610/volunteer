package org.jeecg.modules.orgMember.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.activity.entity.ActivityParticipant;
import org.jeecg.modules.activity.mapper.ActivityMapper;
import org.jeecg.modules.activity.mapper.ActivityParticipantMapper;
import org.jeecg.modules.orgMember.entity.OrganizationMember;
import org.jeecg.modules.orgMember.mapper.OrganizationMemberMapper;
import org.jeecg.modules.orgMember.service.IOrganizationMemberService;
import org.jeecg.modules.organization.entity.Organization;
import org.jeecg.modules.organization.mapper.OrganizationMapper;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.mapper.SysUserMapper;
import org.apache.shiro.SecurityUtils;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description: 社团成员表
 * @Author: jeecg-boot
 * @Date: 2025-03-07
 * @Version: V1.0
 */
@Service
public class OrganizationMemberServiceImpl extends ServiceImpl<OrganizationMemberMapper, OrganizationMember> implements IOrganizationMemberService {
    @Resource
    private SysUserMapper userMapper;
    @Resource
    private OrganizationMapper organizationMapper;
    @Resource
    private ISysBaseAPI sysBaseAPI;
    @Resource
    private ActivityMapper activityMapper;
    @Resource
    private ActivityParticipantMapper activityParticipantMapper;

    /**
     * 更新组织和用户信息并计算活动参与率
     *
     * @param records 成员记录列表
     * @return 更新后的成员记录列表
     */
    @Override
    public List<OrganizationMember> updateOrgAndUser(List<OrganizationMember> records) {
        if (records == null || records.isEmpty()) {
            return Collections.emptyList();
        }
        
        // 获取所有用户和组织信息
        List<SysUser> sysUsers = userMapper.selectList(null);
        List<Organization> organizations = organizationMapper.selectList(null);
        
        // 创建ID到姓名的映射
        Map<String, String> id2NameMap = sysUsers.stream()
                .collect(Collectors.toMap(SysUser::getId, SysUser::getRealname));
        Map<String, String> id2OrgNameMap = organizations.stream()
                .collect(Collectors.toMap(Organization::getId, Organization::getName));
        
        // 获取所有组织ID
        List<String> organizationIds = records.stream()
                .map(OrganizationMember::getOrganizationId)
                .distinct()
                .collect(Collectors.toList());
        
        // 获取所有用户ID
        List<String> userIds = records.stream()
                .map(OrganizationMember::getUserId)
                .distinct()
                .collect(Collectors.toList());
        
        // 查询每个组织发布的所有活动
        QueryWrapper<Activity> activityQuery = new QueryWrapper<>();
        activityQuery.in("organization_id", organizationIds);
        List<Activity> allActivities = activityMapper.selectList(activityQuery);
        
        // 计算每个组织发布的活动数量
        Map<String, Long> orgActivitiesCount = allActivities.stream()
                .collect(Collectors.groupingBy(Activity::getOrganizationId, Collectors.counting()));
        
        // 查询用户参与的活动
        QueryWrapper<ActivityParticipant> participantQuery = new QueryWrapper<>();
        participantQuery.in("volunteer_id", userIds)
                       .eq("status", "2"); // 只统计已完成的活动
        List<ActivityParticipant> participants = activityParticipantMapper.selectList(participantQuery);
        
        // 查找每个活动的组织ID
        Map<String, String> activityToOrgMap = new HashMap<>();
        for (Activity activity : allActivities) {
            activityToOrgMap.put(activity.getId(), activity.getOrganizationId());
        }
        
        // 计算每个用户在每个组织的活动参与数量
        Map<String, Map<String, Long>> userOrgActivityCount = new HashMap<>();
        
        for (ActivityParticipant participant : participants) {
            String userId = participant.getVolunteerId();
            String activityId = participant.getActivityId();
            String orgId = activityToOrgMap.get(activityId);
            
            if (orgId == null) continue; // 跳过无法找到组织的活动
            
            // 初始化用户-组织映射
            userOrgActivityCount.computeIfAbsent(userId, k -> new HashMap<>());
            
            // 更新参与次数
            Map<String, Long> orgCounts = userOrgActivityCount.get(userId);
            orgCounts.put(orgId, orgCounts.getOrDefault(orgId, 0L) + 1);
        }
        
        // 更新记录信息和计算活动参与率
        for (OrganizationMember record : records) {
            // 设置用户名称和组织名称
            record.setUser(id2NameMap.getOrDefault(record.getUserId(), "未知"));
            record.setOrganization(id2OrgNameMap.getOrDefault(record.getOrganizationId(), "未知"));
            
            // 计算活动参与率
            String userId = record.getUserId();
            String orgId = record.getOrganizationId();
            
            // 获取该组织发布的活动总数
            long totalOrgActivities = orgActivitiesCount.getOrDefault(orgId, 0L);
            
            // 获取用户参与该组织活动的次数
            long userParticipatedCount = 0;
            if (userOrgActivityCount.containsKey(userId)) {
                Map<String, Long> orgCounts = userOrgActivityCount.get(userId);
                userParticipatedCount = orgCounts.getOrDefault(orgId, 0L);
            }
            
            // 计算参与率 (保留两位小数)
            double activityRate = 0.0;
            if (totalOrgActivities > 0) {
                activityRate = (double) userParticipatedCount / totalOrgActivities;
                // 转换为百分比并保留两位小数
                activityRate = BigDecimal.valueOf(activityRate * 100)
                        .setScale(2, RoundingMode.HALF_UP)
                        .doubleValue();
            }
            
            record.setActivityRate(activityRate);
        }
        
        return records;
    }

    /**
     * 重写分页方法，实现协会会长只能看到自己管理的社团的申请情况
     *
     * @param page         分页参数
     * @param queryWrapper 查询条件
     * @param <E>          分页类型
     * @return 分页结果
     */
    @Override
    public <E extends IPage<OrganizationMember>> E page(E page, Wrapper<OrganizationMember> queryWrapper) {
        // 获取当前用户
        LoginUser currentUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (currentUser != null) {
            String username = currentUser.getUsername();
            String userId = currentUser.getId();

            // 获取用户角色
            Set<String> roleSet = sysBaseAPI.getUserRoleSet(username);

            // 处理查询条件
            if (queryWrapper instanceof QueryWrapper) {
                QueryWrapper<OrganizationMember> query = (QueryWrapper<OrganizationMember>) queryWrapper;

                // 协会会长：只能查看自己管理的协会的申请情况
                if (roleSet.contains("hr")) {
                    // 查询该用户管理的所有协会ID
                    QueryWrapper<Organization> orgQuery = new QueryWrapper<>();
                    orgQuery.eq("leader_id", userId);
                    List<Organization> organizations = organizationMapper.selectList(orgQuery);

                    if (organizations != null && !organizations.isEmpty()) {
                        // 获取所有管理的协会ID
                        List<String> managedOrgIds = organizations.stream()
                                .map(Organization::getId)
                                .collect(Collectors.toList());

                        // 只查询这些协会的申请
                        query.in("organization_id", managedOrgIds);
                    } else {
                        // 如果没有管理的协会，则不返回任何结果
                        query.eq("organization_id", "no_results");
                    }
                }
                // 管理员 admin：无需过滤，查询全部
                // 其他角色按需处理
            }
        }

        // 执行分页查询
        E result = super.page(page, queryWrapper);

        // 更新查询结果中的用户名和组织名称
        if (result.getRecords() != null && !result.getRecords().isEmpty()) {
            updateOrgAndUser(result.getRecords());
        }

        return result;
    }

    /**
     * 获取指定协会的所有申请
     *
     * @param organizationId 协会ID
     * @return 申请列表
     */
    @Override
    public Result<List<OrganizationMember>> getApplicationsByOrgId(String organizationId) {
        // 获取当前用户
        LoginUser currentUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        if (currentUser == null) {
            return Result.error("未登录或登录已过期");
        }

        String username = currentUser.getUsername();
        String userId = currentUser.getId();

        // 获取用户角色
        Set<String> roleSet = sysBaseAPI.getUserRoleSet(username);

        // 协会会长：只能查看自己管理的协会的申请情况
        if (roleSet.contains("hr")) {
            // 查询该协会是否由当前用户管理
            QueryWrapper<Organization> orgQuery = new QueryWrapper<>();
            orgQuery.eq("id", organizationId).eq("leader_id", userId);
            Organization organization = organizationMapper.selectOne(orgQuery);

            if (organization == null) {
                return Result.error("您没有权限查看该协会的申请");
            }
        }

        // 查询该协会的所有申请
        QueryWrapper<OrganizationMember> query = new QueryWrapper<>();
        query.eq("organization_id", organizationId);
        List<OrganizationMember> applications = this.list(query);

        // 更新用户名和组织名称
        if (applications != null && !applications.isEmpty()) {
            updateOrgAndUser(applications);
        }

        return Result.OK(applications);
    }
}
