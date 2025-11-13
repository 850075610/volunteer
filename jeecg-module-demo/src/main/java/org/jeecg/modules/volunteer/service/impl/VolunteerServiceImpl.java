package org.jeecg.modules.volunteer.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.activity.entity.ActivityParticipant;
import org.jeecg.modules.activity.mapper.ActivityMapper;
import org.jeecg.modules.activity.mapper.ActivityParticipantMapper;
import org.jeecg.modules.activity.service.impl.ActivityParticipantServiceImpl;
import org.jeecg.modules.orgMember.entity.OrganizationMember;
import org.jeecg.modules.orgMember.mapper.OrganizationMemberMapper;
import org.jeecg.modules.volunteer.entity.Volunteer;
import org.jeecg.modules.volunteer.entity.VolunteerRecord;
import org.jeecg.modules.volunteer.mapper.VolunteerMapper;
import org.jeecg.modules.volunteer.mapper.VolunteerRecordMapper;
import org.jeecg.modules.volunteer.service.IVolunteerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @Description: 志愿者表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Service
public class VolunteerServiceImpl extends ServiceImpl<VolunteerMapper, Volunteer> implements IVolunteerService {
    @Autowired
    private VolunteerRecordMapper recordMapper;
    @Autowired
    private ActivityMapper activityMapper;
    @Autowired
    private ActivityParticipantServiceImpl activityParticipantService;
    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;
    @Autowired
    private OrganizationMemberMapper organizationMemberMapper;

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> result = new HashMap<>();

        // 获取总时长
        Double totalHours = recordMapper.selectTotalHours();
        result.put("totalHours", totalHours != null ? totalHours : 0);

        // 获取活动次数，this.count() 统计的是表中的记录数，检查当前用户 id 在 activityparticipant 表中出现了几次
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = user.getId();
        // 假设有ActivityParticipantService继承了IService接口
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);

        // 调用count方法统计记录数
        long count = activityParticipantService.count(queryWrapper);

        Integer activityCount = Math.toIntExact(count);
        result.put("activityCount", activityCount);

        // 获取志愿者人数
        Integer volunteerCount = recordMapper.selectVolunteerCount();
        result.put("volunteerCount", volunteerCount);

        return result;
    }

    @Override
    public List<Activity> getRecentActivities() {
        QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
        queryWrapper.orderByDesc("create_time").last("limit 10");
        return activityMapper.selectList(queryWrapper);
    }

    @Override
    public List<Map<String, Object>> getTopVolunteers() {
        return recordMapper.selectTopVolunteers();
    }

    @Override
    @Transactional
    public void joinActivity(String activityId) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = user.getId();

        // 检查是否已报名
        QueryWrapper<VolunteerRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId).eq("activity_id", activityId);
        if (recordMapper.selectCount(queryWrapper) > 0) {
            throw new RuntimeException("您已报名该活动");
        }

        // 检查活动是否已满
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动名额已满");
        }

        // 创建报名记录
        VolunteerRecord record = new VolunteerRecord();
        record.setUserId(userId);
        record.setActivityId(activityId);
        record.setJoinTime(new Date());
        recordMapper.insert(record);

        // 更新活动参与人数
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activityMapper.updateById(activity);
    }

    @Override
    public Map<String, Object> getVolunteerStats() {
        // 获取当前登录用户
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null) {
            throw new RuntimeException("用户未登录");
        }
        String userId = user.getId();

        Map<String, Object> stats = new HashMap<>();

        // 1. 查询已完成的活动数量
        QueryWrapper<ActivityParticipant> completedQuery = new QueryWrapper<>();
        completedQuery.eq("volunteer_id", userId)
                .eq("status", "2");
        int completedActivities = Math.toIntExact(activityParticipantMapper.selectCount(completedQuery));
        stats.put("completedActivities", completedActivities);

        // 2. 计算总服务时长
        Double totalHours = activityParticipantMapper.sumServiceHours(userId);
        stats.put("totalHours", totalHours != null ? totalHours : 0);

        // 3. 查询已加入的社团数量
        QueryWrapper<OrganizationMember> clubQuery = new QueryWrapper<>();
        clubQuery.eq("user_id", userId)
                .eq("status", 1); // 1表示已通过的社团成员
        int joinedClubs = Math.toIntExact(organizationMemberMapper.selectCount(clubQuery));
        stats.put("joinedClubs", joinedClubs);

        // 4. 计算总积分
        Integer totalPoints = activityParticipantMapper.sumPoints(userId);
        stats.put("totalPoints", totalPoints != null ? totalPoints : 0);

        return stats;
    }
}
