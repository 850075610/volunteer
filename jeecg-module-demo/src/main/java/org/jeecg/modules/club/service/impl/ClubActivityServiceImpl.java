package org.jeecg.modules.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.exception.JeecgBootException;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activity.entity.ActivityParticipant;
import org.jeecg.modules.activity.mapper.ActivityParticipantMapper;
import org.jeecg.modules.club.entity.ClubActivity;
import org.jeecg.modules.club.mapper.ClubActivityMapper;
import org.jeecg.modules.club.service.IClubActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

@Service
public class ClubActivityServiceImpl extends ServiceImpl<ClubActivityMapper, ClubActivity> implements IClubActivityService {

    @Autowired
    private ActivityParticipantMapper participantMapper;

    @Override
    @Transactional
    public void joinActivity(String activityId) {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = user.getId();

        // 检查活动是否存在
        ClubActivity activity = this.getById(activityId);
        if (activity == null) {
            throw new JeecgBootException("活动不存在");
        }

        // 检查是否已经参加
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId)
                .eq("user_id", userId);

        if (participantMapper.selectCount(queryWrapper) > 0) {
            throw new JeecgBootException("您已经参加过该活动");
        }

        // 添加参与记录
        ActivityParticipant participant = new ActivityParticipant();
        participant.setActivityId(activityId);
        participant.setUserId(userId);
        participant.setCheckInTime(new Date());

        participantMapper.insert(participant);
    }
}