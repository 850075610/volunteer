package org.jeecg.modules.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.activity.entity.Activity;

/**
 * @Description: 活动表
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
public interface ActivityMapper extends BaseMapper<Activity> {

    String getLeaderIdByActivityId(String activityId);
}
