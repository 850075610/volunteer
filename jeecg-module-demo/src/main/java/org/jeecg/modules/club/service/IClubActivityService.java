package org.jeecg.modules.club.service;


import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.club.entity.ClubActivity;

/**
 * @Description: 社团活动
 * @Author: jeecg-boot
 * @Date:   2025-03-07
 * @Version: V1.0
 */
public interface IClubActivityService extends IService<ClubActivity> {

    void joinActivity(String activityId);
}
