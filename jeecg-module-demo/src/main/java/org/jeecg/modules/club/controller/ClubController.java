package org.jeecg.modules.club.controller;

import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.modules.club.entity.Club;
import org.jeecg.modules.club.entity.ClubMember;
import org.jeecg.modules.club.service.IClubService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/club")
public class ClubController {

    @Autowired
    private IClubService clubService;

    /**
     * AutoDict 注解用来渲染 role 字典的枚举
     *
     * @return
     */
    @AutoDict
    @GetMapping("/my/joined")
    public Result<?> getMyJoinedClubs() {
        return Result.OK(clubService.getMyJoinedClubs());
    }

    @GetMapping("/my/applies")
    public Result<?> getMyApplies() {
        return Result.OK(clubService.getMyApplies());
    }

    @PostMapping("/apply/join")
    public Result<?> applyJoin(@RequestBody ClubMember clubMember) {
        clubService.applyJoin(clubMember);
        return Result.OK("申请提交成功！");
    }

    @PostMapping("/member/approve")
    public Result<?> approveMember(@RequestParam String memberId, @RequestParam String status) {
        clubService.approveMember(memberId, status);
        return Result.OK("处理成功！");
    }
}