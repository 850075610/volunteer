package org.jeecg.modules.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.activity.entity.ActivityParticipant;
import org.jeecg.modules.activity.service.IActivityParticipantService;
import org.jeecg.modules.activity.service.IActivityService;
import org.jeecg.modules.organization.entity.Organization;
import org.jeecg.modules.organization.service.IOrganizationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 活动参与者
 * @Author: jeecg-boot
 * @Date: 2025-03-07
 * @Version: V1.0
 */
@Api(tags = "活动参与者")
@RestController
@RequestMapping("/activity/activityParticipant")
@Slf4j
public class ActivityParticipantController extends JeecgController<ActivityParticipant, IActivityParticipantService> {
    @Autowired
    private IActivityParticipantService activityParticipantService;
    @Autowired
    private IActivityService activityService;
    @Autowired
    private IOrganizationService organizationService;

    /**
     * 获取当前用户在指定活动列表中的报名状态
     */
    @AutoLog(value = "活动参与者-获取报名状态")
    @ApiOperation(value = "活动参与者-获取报名状态", notes = "获取报名状态")
    @GetMapping("/getEnrollmentStatus")
    public Result<java.util.Map<String, String>> getEnrollmentStatus(@RequestParam String activityIds) {
        // 获取当前登录用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = sysUser.getId();

        // 将逗号分隔的活动ID转换为List
        List<String> activityIdList = Arrays.asList(activityIds.split(","));

        // 构建查询条件
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("volunteer_id", userId)
                .in("activity_id", activityIdList);

        // 查询用户在这些活动中的参与记录
        List<ActivityParticipant> participants = activityParticipantService.list(queryWrapper);

        // 构建返回结果Map
        java.util.Map<String, String> statusMap = new java.util.HashMap<>();

        // 初始化所有活动的状态为未报名
        for (String activityId : activityIdList) {
            statusMap.put(activityId, "未报名");
        }

        // 更新已报名活动的状态
        for (ActivityParticipant participant : participants) {
            statusMap.put(participant.getActivityId(), participant.getStatus());
        }

        return Result.OK(statusMap);
    }

    /**
     * 分页列表查询
     *
     * @param activityParticipant
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "活动参与者-分页列表查询")
    @ApiOperation(value = "活动参与者-分页列表查询", notes = "活动参与者-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<ActivityParticipant>> queryPageList(ActivityParticipant activityParticipant,
                                                            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                            HttpServletRequest req) {
        QueryWrapper<ActivityParticipant> queryWrapper = QueryGenerator.initQueryWrapper(activityParticipant, req.getParameterMap());
        Page<ActivityParticipant> page = new Page<>(pageNo, pageSize);
        IPage<ActivityParticipant> pageList = activityParticipantService.page(page, queryWrapper);
        List<ActivityParticipant> records = pageList.getRecords();
        List<ActivityParticipant> recordList = activityParticipantService.updateFields(records);
        Page<ActivityParticipant> page1 = new Page<>(pageNo, pageSize);
        List<ActivityParticipant> list = recordList.stream().skip((long) (pageNo - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
        page1.setRecords(list);
        int size = recordList.size();
        page1.setTotal(size);
        page1.setSize(pageSize);
        page1.setPages(!recordList.isEmpty() && size % pageSize == 0 ? size / pageSize : size / pageSize + 1);
        return Result.OK(page1);
    }

    /**
     * 添加
     *
     * @param activityParticipant
     * @return
     */
    @AutoLog(value = "活动参与者-添加")
    @ApiOperation(value = "活动参与者-添加", notes = "活动参与者-添加")
    //@RequiresPermissions("org.jeecg.modules.demo:activity_participant:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody ActivityParticipant activityParticipant) {
        activityParticipantService.save(activityParticipant);
        return Result.OK("添加成功！");
    }

    /**
     * 报名参加活动
     */
    @AutoLog(value = "活动参与者-报名参加活动")
    @ApiOperation(value = "活动参与者-报名参加活动", notes = "报名参加活动")
    @PostMapping("/join")
    public Result<?> join(@RequestParam(value = "activityId") String activityId) {
        // 获取当前登录用户
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();

        // 检查活动是否存在
        Activity activity = activityService.getById(activityId);
        if (activity == null) {
            return Result.error("活动不存在！");
        }

        // 检查是否已经报名
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("activity_id", activityId)
                .eq("volunteer_id", sysUser.getId());
        if (activityParticipantService.count(queryWrapper) > 0) {
            return Result.error("您已经报名过此活动！");
        }

        // 检查活动人数是否已满
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            return Result.error("活动名额已满！");
        }

        ActivityParticipant activityParticipant = new ActivityParticipant();
        activityParticipant.setActivityId(activityId);
        activityParticipant.setVolunteerId(sysUser.getId());
        activityParticipant.setStatus("待参加");  // 修改为字符串状态
        activityParticipant.setSignUpTime(new Date());
        activityParticipant.setPoints(activity.getPoints());
        activityParticipant.setUserId(organizationService.getById(activity.getOrganizationId()).getLeaderId());

        // 保存报名记录
        activityParticipantService.save(activityParticipant);

        // 更新活动参与人数
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activityService.updateById(activity);

        return Result.OK("报名成功！");
    }

    /**
     * 编辑
     *
     * @param activityParticipant
     * @return
     */
    @AutoLog(value = "活动参与者-编辑")
    @ApiOperation(value = "活动参与者-编辑", notes = "活动参与者-编辑")
    //@RequiresPermissions("org.jeecg.modules.demo:activity_participant:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody ActivityParticipant activityParticipant) {
        activityParticipantService.updateById(activityParticipant);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "活动参与者-通过id删除")
    @ApiOperation(value = "活动参与者-通过id删除", notes = "活动参与者-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.demo:activity_participant:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id") String id) {
        activityParticipantService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "活动参与者-批量删除")
    @ApiOperation(value = "活动参与者-批量删除", notes = "活动参与者-批量删除")
    //@RequiresPermissions("org.jeecg.modules.demo:activity_participant:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.activityParticipantService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "活动参与者-通过id查询")
    @ApiOperation(value = "活动参与者-通过id查询", notes = "活动参与者-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<ActivityParticipant> queryById(@RequestParam(name = "id") String id) {
        ActivityParticipant activityParticipant = activityParticipantService.getById(id);
        if (activityParticipant == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(activityParticipant);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param activityParticipant
     */
    //@RequiresPermissions("org.jeecg.modules.demo:activity_participant:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ActivityParticipant activityParticipant) {
        return super.exportXls(request, activityParticipant, ActivityParticipant.class, "活动参与者");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("activity_participant:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ActivityParticipant.class);
    }

    /**
     * 获取我的活动列表
     */
    @AutoLog(value = "活动参与者-获取我的活动列表")
    @ApiOperation(value = "活动参与者-获取我的活动列表", notes = "获取我的活动列表")
    @GetMapping(value = "/getMyActivities")
    public Result<?> getMyActivities(@RequestParam(name = "userId") String userId) {
        List<ActivityParticipant> list = activityParticipantService.getMyActivities(userId);
        return Result.OK(list);
    }

    /**
     * 活动签到
     */
    @AutoLog(value = "活动参与者-活动签到")
    @ApiOperation(value = "活动参与者-活动签到", notes = "活动签到")
    @PostMapping(value = "/checkin")
    public Result<?> checkin(@RequestParam(name = "activityId") String activityId,
                             @RequestParam(name = "userId") String userId) {
        boolean success = activityParticipantService.checkin(activityId, userId);
        if (success) {
            return Result.OK("签到成功！");
        } else {
            return Result.error("签到失败，请确认活动状态！");
        }
    }

    /**
     * 活动评价
     */
    @AutoLog(value = "活动参与者-活动评价")
    @ApiOperation(value = "活动参与者-活动评价", notes = "活动评价")
    @PostMapping(value = "/evaluate")
    public Result<?> evaluate(@RequestParam(name = "activityId") String activityId,
                              @RequestParam(name = "userId") String userId,
                              @RequestParam(name = "rating") Integer rating,
                              @RequestParam(name = "comment") String comment) {
        boolean success = activityParticipantService.evaluate(activityId, userId, rating, comment);
        if (success) {
            return Result.OK("评价成功！");
        } else {
            return Result.error("评价失败，请确认活动状态！");
        }
    }

    /**
     * 取消报名
     */
    @AutoLog(value = "活动参与者-取消报名")
    @ApiOperation(value = "活动参与者-取消报名", notes = "取消报名")
    @PostMapping(value = "/cancel")
    public Result<?> cancel(@RequestParam(name = "activityId") String activityId,
                            @RequestParam(name = "userId") String userId) {
        boolean success = activityParticipantService.cancel(activityId, userId);
        if (success) {
            return Result.OK("取消报名成功！");
        } else {
            return Result.error("取消报名失败，请确认活动状态！");
        }
    }
}
