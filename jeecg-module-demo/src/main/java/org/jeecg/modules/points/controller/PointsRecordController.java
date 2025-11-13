package org.jeecg.modules.points.controller;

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
import org.jeecg.modules.activity.mapper.ActivityParticipantMapper;
import org.jeecg.modules.activity.service.IActivityParticipantService;
import org.jeecg.modules.activity.service.IActivityService;
import org.jeecg.modules.organization.entity.Organization;
import org.jeecg.modules.points.entity.PointsRecord;
import org.jeecg.modules.points.service.IPointsRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 积分记录表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Api(tags = "积分记录表")
@RestController
@RequestMapping("/points/pointsRecord")
@Slf4j
public class PointsRecordController extends JeecgController<PointsRecord, IPointsRecordService> {
    @Autowired
    private IPointsRecordService pointsRecordService;

    @Autowired
    private ActivityParticipantMapper activityParticipantMapper;

    @Autowired
    private IActivityParticipantService activityParticipantService;

    @Autowired
    private IActivityService activityService;

    /**
     * 分页列表查询
     *
     * @param pointsRecord
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "积分记录表-分页列表查询")
    @ApiOperation(value = "积分记录表-分页列表查询", notes = "积分记录表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<PointsRecord>> queryPageList(PointsRecord pointsRecord,
                                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                     HttpServletRequest req) {
        QueryWrapper<PointsRecord> queryWrapper = QueryGenerator.initQueryWrapper(pointsRecord, req.getParameterMap());
        Page<PointsRecord> page = new Page<>(pageNo, pageSize);
        IPage<PointsRecord> pageList = pointsRecordService.page(page, queryWrapper);
        List<PointsRecord> records = pageList.getRecords();
        List<PointsRecord> recordList = pointsRecordService.updateFields(records);
        Page<PointsRecord> page1 = new Page<>(pageNo, pageSize);
        List<PointsRecord> list = recordList.stream().skip((long) (pageNo - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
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
     * @param pointsRecord
     * @return
     */
    @AutoLog(value = "积分记录表-添加")
    @ApiOperation(value = "积分记录表-添加", notes = "积分记录表-添加")
    //@RequiresPermissions("org.jeecg.modules.demo:points_record:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody PointsRecord pointsRecord) {
        pointsRecordService.save(pointsRecord);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param pointsRecord
     * @return
     */
    @AutoLog(value = "积分记录表-编辑")
    @ApiOperation(value = "积分记录表-编辑", notes = "积分记录表-编辑")
    //@RequiresPermissions("org.jeecg.modules.demo:points_record:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody PointsRecord pointsRecord) {
        pointsRecordService.updateById(pointsRecord);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "积分记录表-通过id删除")
    @ApiOperation(value = "积分记录表-通过id删除", notes = "积分记录表-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.demo:points_record:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        pointsRecordService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "积分记录表-批量删除")
    @ApiOperation(value = "积分记录表-批量删除", notes = "积分记录表-批量删除")
    //@RequiresPermissions("org.jeecg.modules.demo:points_record:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.pointsRecordService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "积分记录表-通过id查询")
    @ApiOperation(value = "积分记录表-通过id查询", notes = "积分记录表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<PointsRecord> queryById(@RequestParam(name = "id", required = true) String id) {
        PointsRecord pointsRecord = pointsRecordService.getById(id);
        if (pointsRecord == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(pointsRecord);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param pointsRecord
     */
    //@RequiresPermissions("org.jeecg.modules.demo:points_record:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, PointsRecord pointsRecord) {
        return super.exportXls(request, pointsRecord, PointsRecord.class, "积分记录表");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("points_record:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, PointsRecord.class);
    }

    /**
     * 获取当前用户的积分记录
     *
     * @param pageNo
     * @param pageSize
     * @return
     */
    @ApiOperation(value = "获取当前用户的积分记录", notes = "获取当前用户的积分记录")
    @GetMapping(value = "/getCurrentUserPointsRecords")
    public Result<IPage<PointsRecord>> getCurrentUserPointsRecords(
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {

        // 从Shiro中获取当前用户ID
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            return Result.error("用户未登录");
        }

        // 构建查询条件
        QueryWrapper<PointsRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", sysUser.getId());
        queryWrapper.orderByDesc("create_time"); // 按创建时间倒序排列

        // 执行分页查询
        Page<PointsRecord> page = new Page<>(pageNo, pageSize);
        IPage<PointsRecord> pageList = pointsRecordService.page(page, queryWrapper);
        List<PointsRecord> records = pageList.getRecords();
        List<PointsRecord> recordList = pointsRecordService.updateFields(records);

        // 创建新的分页结果
        Page<PointsRecord> resultPage = new Page<>(pageNo, pageSize);
        resultPage.setRecords(recordList);
        resultPage.setTotal(pageList.getTotal());
        resultPage.setSize(pageSize);

        return Result.OK(resultPage);
    }

    /**
     * 获取当前用户活动参与积分记录
     * 从activity_participant表获取数据
     *
     * @param pageNo
     * @param pageSize
     * @return
     */
    @ApiOperation(value = "获取当前用户活动参与积分记录", notes = "获取当前用户活动参与积分记录")
    @GetMapping(value = "/getActivityPointsRecords")
    public Result<IPage<ActivityParticipant>> getActivityPointsRecords(
            @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
            @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize) {

        // 从Shiro中获取当前用户ID
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            return Result.error("用户未登录");
        }

        // 构建查询条件 - 查询已完成且有积分的活动记录
        QueryWrapper<ActivityParticipant> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("volunteer_id", sysUser.getId())
                .eq("status", "2")  // 状态为已完成
                .isNotNull("points") // 积分不为空
                .orderByDesc("check_in_time"); // 按签到时间倒序

        // 执行分页查询
        Page<ActivityParticipant> page = new Page<>(pageNo, pageSize);
        IPage<ActivityParticipant> pageList = activityParticipantService.page(page, queryWrapper);
        List<Activity> activities = activityService.list();
        Map<String, String> id2TitleMap = activities.stream().collect(Collectors.toMap(Activity::getId, Activity::getTitle));
        // 查询关联信息
        List<ActivityParticipant> records = pageList.getRecords();

        // 补充活动名称等信息
        for (ActivityParticipant record : records) {
            if (record.getPoints() == null) {
                record.setPoints(0);
            }
            record.setActivity(id2TitleMap.get(record.getActivityId()));
        }

        return Result.OK(pageList);
    }

    /**
     * 获取当前用户的总积分
     *
     * @return
     */
    @ApiOperation(value = "获取当前用户的总积分", notes = "获取当前用户的总积分")
    @GetMapping(value = "/getTotalPoints")
    public Result<Integer> getTotalPoints() {
        // 从Shiro中获取当前用户ID
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (sysUser == null) {
            return Result.error("用户未登录");
        }

        // 计算总积分
        Integer totalPoints = activityParticipantMapper.sumPoints(sysUser.getId());
        return Result.OK(totalPoints != null ? totalPoints : 0);
    }
}
