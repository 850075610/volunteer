package org.jeecg.modules.activity.service;

import org.jeecg.modules.activity.entity.Activity;
import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.common.api.vo.Result;

import java.util.List;

/**
 * @Description: 活动表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
public interface IActivityService extends IService<Activity> {

    List<Activity> updateOrganization(List<Activity> records);

    Result<Object> joinActivity(String activityId);
}
