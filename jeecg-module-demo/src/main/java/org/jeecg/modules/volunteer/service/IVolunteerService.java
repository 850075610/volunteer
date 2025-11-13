package org.jeecg.modules.volunteer.service;

import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.volunteer.entity.Volunteer;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: 志愿者表
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
public interface IVolunteerService extends IService<Volunteer> {
    Map<String, Object> getStatistics();
    
    /**
     * 获取当前登录用户的志愿者统计数据
     * @return 包含统计数据的Map
     */
    Map<String, Object> getVolunteerStats();
    
    List<Activity> getRecentActivities();
    List<Map<String, Object>> getTopVolunteers();
    void joinActivity(String activityId);
}
