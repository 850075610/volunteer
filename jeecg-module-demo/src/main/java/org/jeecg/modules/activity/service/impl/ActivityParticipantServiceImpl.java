package org.jeecg.modules.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.activity.entity.ActivityParticipant;
import org.jeecg.modules.activity.mapper.ActivityMapper;
import org.jeecg.modules.activity.mapper.ActivityParticipantMapper;
import org.jeecg.modules.activity.service.IActivityParticipantService;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.mapper.SysUserMapper;
import org.jeecg.modules.volunteer.entity.Volunteer;
import org.jeecg.modules.volunteer.mapper.VolunteerMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 活动参与者
 * @Author: jeecg-boot
 * @Date: 2025-03-07
 * @Version: V1.0
 */
@Service
public class ActivityParticipantServiceImpl extends ServiceImpl<ActivityParticipantMapper, ActivityParticipant> implements IActivityParticipantService {
    @Resource
    private ActivityMapper activityMapper;
    @Resource
    private SysUserMapper userMapper;
    @Resource
    private VolunteerMapper volunteerMapper;

    /**
     * @param records
     * @return
     */
    @Override
    public List<ActivityParticipant> updateFields(List<ActivityParticipant> records) {
        List<Activity> activities = activityMapper.selectList(null);
        Map<String, String> activityId2TitleMap = activities.stream().collect(Collectors.toMap(Activity::getId, Activity::getTitle));

        List<SysUser> sysUsers = userMapper.selectList(null);
        Map<String, String> userId2NameMap = sysUsers.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealname));
        List<Volunteer> volunteers = volunteerMapper.selectList(null);
        Map<String, String> volunteerId2NameMap = volunteers.stream().collect(Collectors.toMap(Volunteer::getId, Volunteer::getName));
        for (ActivityParticipant record : records) {
            record.setActivity(activityId2TitleMap.getOrDefault(record.getActivityId(), "未知活动"));
            record.setUser(userId2NameMap.getOrDefault(record.getUserId(), "未知用户"));
            record.setVolunteer(volunteerId2NameMap.getOrDefault(record.getVolunteerId(), userId2NameMap.getOrDefault(record.getVolunteerId(), "未知志愿者")));
        }
        return records;
    }

    @Override
    public List<ActivityParticipant> getMyActivities(String userId) {
        List<ActivityParticipant> activityParticipants = this.baseMapper.listMyActivities(userId);
        for (ActivityParticipant activityParticipant : activityParticipants) {
            String status = activityParticipant.getStatus();
            switch (status) {
                case "0":
                    activityParticipant.setStatus("待参加");
                    break;
                case "1":
                    activityParticipant.setStatus("已签到");
                    break;
                case "2":
                    activityParticipant.setStatus("已完成");
                    break;
                case "3":
                    activityParticipant.setStatus("已取消");
                    break;
                case "4":
                    activityParticipant.setStatus("已申请");
                    break;
                case "5":
                    activityParticipant.setStatus("进行中");
                    break;
            }
        }
        return activityParticipants;
    }

    @Transactional
    @Override
    public boolean checkin(String activityId, String userId) {
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
//        此处的 activityId 实际上是 ActivityParticipant 表的 id
        queryWrapper.eq("id", activityId).eq("volunteer_id", userId);

        ActivityParticipant participant = this.getOne(queryWrapper);

        if (participant != null) {
//            设置为当前时间点
            Date checkInTime = new Date();
            participant.setCheckInTime(checkInTime);
//            将 service_hours 和 points 字段赋值, service_hours 需要通过 activityId 查到 对应的 activity 表的 （end_time-start_time + 1）*8， points 就是 对应的 activity 表对应活动的 points

            // 获取活动详情，用于计算 service_hours 和 points
            Activity activity = activityMapper.selectById(participant.getActivityId());

            if (activity != null) {
                // 计算服务时长: (end_time - start_time + 1) * 8
                if (participant.getServiceHours() == null && activity.getStartTime() != null && activity.getEndTime() != null) {
                    long diffInMillies = checkInTime.getTime() - activity.getStartTime().getTime();
                    // 转换为小时，加1表示包含开始时间那一天
                    long diffInDays = (diffInMillies / (1000 * 60 * 60 * 24)) + 1;
                    // 每天按8小时计算
                    double serviceHours = diffInDays * 8.0;
                    participant.setServiceHours(serviceHours);
                }
                if (participant.getPoints() == null) {
                    // 设置活动积分
                    participant.setPoints(activity.getPoints());
                }
            }
            //        活动状态改为已完成
            participant.setStatus("2");
            return this.updateById(participant);
        }
        return false;
    }

    @Transactional
    @Override
    public boolean evaluate(String activityId, String userId, Integer rating, String comment) {
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId).eq("user_id", userId);

        ActivityParticipant participant = this.getOne(queryWrapper);
        if (participant != null && participant.getStatus().equals("2") && !participant.getEvaluated()) {
            participant.setRating(rating);
            participant.setComment(comment);
            participant.setEvaluated(true);
            return this.updateById(participant);
        }
        return false;
    }

    @Transactional
    @Override
    public boolean cancel(String activityId, String userId) {
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId).eq("user_id", userId);

        ActivityParticipant participant = this.getOne(queryWrapper);
        if (participant != null && participant.getStatus().equals("0")) {
            participant.setStatus("3");
            return this.updateById(participant);
        }
        return false;
    }
}
