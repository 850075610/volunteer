package org.jeecg.modules.points.service.impl;

import org.jeecg.modules.points.entity.PointsRecord;
import org.jeecg.modules.points.mapper.PointsRecordMapper;
import org.jeecg.modules.points.service.IPointsRecordService;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 积分记录表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Service
public class PointsRecordServiceImpl extends ServiceImpl<PointsRecordMapper, PointsRecord> implements IPointsRecordService {
    @Resource
    private SysUserMapper mapper;

    /**
     * @param records
     * @return
     */
    @Override
    public List<PointsRecord> updateFields(List<PointsRecord> records) {
        List<SysUser> sysUsers = mapper.selectList(null);
        Map<String, String> userId2NameMap = sysUsers.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealname));
        for (PointsRecord record : records) {
            record.setUser(userId2NameMap.getOrDefault(record.getUserId(), "未知用户"));
        }
        return records;
    }
}
