package org.jeecg.modules.club.controller;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.club.entity.ClubActivity;
import org.jeecg.modules.club.service.IClubActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/club/activity")
public class ClubActivityController {
    
    @Autowired
    private IClubActivityService activityService;
    
    @GetMapping("/list")
    public Result<?> list() {
        return Result.OK(activityService.list());
    }
    
    @PostMapping("/create")
    public Result<?> create(@RequestBody ClubActivity activity) {
        activityService.save(activity);
        return Result.OK("活动创建成功！");
    }
    
    @PostMapping("/join")
    public Result<?> join(@RequestParam(value = "activityId") String activityId) {
        activityService.joinActivity(activityId);
        return Result.OK("参加成功！");
    }
}