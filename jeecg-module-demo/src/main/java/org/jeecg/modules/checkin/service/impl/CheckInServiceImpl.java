package org.jeecg.modules.checkin.service.impl;

import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.activity.mapper.ActivityMapper;
import org.jeecg.modules.checkin.entity.CheckIn;
import org.jeecg.modules.checkin.mapper.CheckInMapper;
import org.jeecg.modules.checkin.service.ICheckInService;
import org.jeecg.modules.volunteer.entity.Volunteer;
import org.jeecg.modules.volunteer.mapper.VolunteerMapper;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 签到表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Service
public class CheckInServiceImpl extends ServiceImpl<CheckInMapper, CheckIn> implements ICheckInService {
    @Resource
    private ActivityMapper activityMapper;
    @Resource
    private VolunteerMapper volunteerMapper;

    /**
     * @param records
     * @return
     */
    @Override
    public List<CheckIn> updateFields(List<CheckIn> records) {
        List<Activity> activities = activityMapper.selectList(null);
        Map<String, String> activityId2TitleMap = activities.stream().collect(Collectors.toMap(Activity::getId, Activity::getTitle));
        List<Volunteer> volunteers = volunteerMapper.selectList(null);
        Map<String, String> volunteerId2NameMap = volunteers.stream().collect(Collectors.toMap(Volunteer::getId, Volunteer::getName));
        for (CheckIn record : records) {
            record.setActivity(activityId2TitleMap.getOrDefault(record.getActivityId(), "未知活动"));
            record.setVolunteer(volunteerId2NameMap.getOrDefault(record.getVolunteerId(), "未知志愿者"));
        }
        return records;
    }
}
