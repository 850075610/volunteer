package org.jeecg.modules.activity.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Select;
import org.jeecg.modules.activity.entity.ActivityParticipant;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * @Description: 活动参与者
 * @Author: jeecg-boot
 * @Date: 2025-03-07
 * @Version: V1.0
 */
public interface ActivityParticipantMapper extends BaseMapper<ActivityParticipant> {

    /**
     * 计算用户的总服务时长
     *
     * @param userId 用户ID
     * @return 总服务时长（小时）
     */
    @Select("SELECT SUM(service_hours) FROM activity_participant WHERE volunteer_id = #{userId} AND status = '2'")
    Double sumServiceHours(String userId);

    /**
     * 计算用户的总积分
     *
     * @param userId 用户ID， status = 2: 已完成
     * @return 总积分
     */
    @Select("SELECT SUM(points) FROM activity_participant WHERE volunteer_id = #{userId} AND status = '2'")
    Integer sumPoints(String userId);

    List<ActivityParticipant> listMyActivities(String queryWrapper);
}
