package org.jeecg.modules.points.service;

import org.jeecg.modules.points.entity.PointsRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 积分记录表
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
public interface IPointsRecordService extends IService<PointsRecord> {

    List<PointsRecord> updateFields(List<PointsRecord> records);
}
