package org.jeecg.modules.checkin.service;

import org.jeecg.modules.checkin.entity.CheckIn;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 签到表
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
public interface ICheckInService extends IService<CheckIn> {

    List<CheckIn> updateFields(List<CheckIn> records);
}
