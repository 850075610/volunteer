package org.jeecg.modules.activity.service;

import org.jeecg.modules.activity.entity.ActivityParticipant;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * @Description: 活动参与者
 * @Author: jeecg-boot
 * @Date:   2025-03-07
 * @Version: V1.0
 */
public interface IActivityParticipantService extends IService<ActivityParticipant> {

    List<ActivityParticipant> updateFields(List<ActivityParticipant> records);

    List<ActivityParticipant> getMyActivities(String userId);

    @Transactional
    boolean checkin(String activityId, String userId);

    @Transactional
    boolean evaluate(String activityId, String userId, Integer rating, String comment);

    @Transactional
    boolean cancel(String activityId, String userId);
}
