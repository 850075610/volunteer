package org.jeecg.modules.activity.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.activity.service.IActivityService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

import org.jeecg.modules.organization.entity.Organization;
import org.jeecgframework.poi.excel.ExcelImportUtil;
import org.jeecgframework.poi.excel.def.NormalExcelConstants;
import org.jeecgframework.poi.excel.entity.ExportParams;
import org.jeecgframework.poi.excel.entity.ImportParams;
import org.jeecgframework.poi.excel.view.JeecgEntityExcelView;
import org.jeecg.common.system.base.controller.JeecgController;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.multipart.MultipartHttpServletRequest;
import org.springframework.web.servlet.ModelAndView;
import com.alibaba.fastjson.JSON;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.jeecg.common.aspect.annotation.AutoLog;

/**
 * @Description: 活动表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Api(tags = "活动表")
@RestController
@RequestMapping("/activity/activity")
@Slf4j
public class ActivityController extends JeecgController<Activity, IActivityService> {
    @Autowired
    private IActivityService activityService;

    /**
     * 分页列表查询
     *
     * @param activity
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "活动表-分页列表查询")
    @ApiOperation(value = "活动表-分页列表查询", notes = "活动表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<Activity>> queryPageList(Activity activity,
                                                 @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                 @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                 HttpServletRequest req) {
        QueryWrapper<Activity> queryWrapper = QueryGenerator.initQueryWrapper(activity, req.getParameterMap());
        Page<Activity> page = new Page<>(pageNo, pageSize);
        IPage<Activity> pageList = activityService.page(page, queryWrapper);
        List<Activity> records = pageList.getRecords();
        List<Activity> recordList = activityService.updateOrganization(records);
        Page<Activity> page1 = new Page<>(pageNo, pageSize);
        List<Activity> list = recordList.stream().skip((long) (pageNo - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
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
     * @param activity
     * @return
     */
    @AutoLog(value = "活动表-添加")
    @ApiOperation(value = "活动表-添加", notes = "活动表-添加")
    //@RequiresPermissions("org.jeecg.modules.demo:activity:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody Activity activity) {
        activityService.save(activity);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param activity
     * @return
     */
    @AutoLog(value = "活动表-编辑")
    @ApiOperation(value = "活动表-编辑", notes = "活动表-编辑")
    //@RequiresPermissions("org.jeecg.modules.demo:activity:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody Activity activity) {
        activityService.updateById(activity);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "活动表-通过id删除")
    @ApiOperation(value = "活动表-通过id删除", notes = "活动表-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.demo:activity:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        activityService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "活动表-批量删除")
    @ApiOperation(value = "活动表-批量删除", notes = "活动表-批量删除")
    //@RequiresPermissions("org.jeecg.modules.demo:activity:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.activityService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "活动表-通过id查询")
    @ApiOperation(value = "活动表-通过id查询", notes = "活动表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<Activity> queryById(@RequestParam(name = "id", required = true) String id) {
        Activity activity = activityService.getById(id);
        if (activity == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(activity);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param activity
     */
    //@RequiresPermissions("org.jeecg.modules.demo:activity:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Activity activity) {
        return super.exportXls(request, activity, Activity.class, "活动表");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("activity:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, Activity.class);
    }

    @PostMapping("/join")
    public Result<?> join(@RequestParam(value = "activityId") String activityId) {
        return activityService.joinActivity(activityId);
//        return Result.OK("参加成功！");
    }

    /**
     * 获取近期活动列表
     * 按开始时间排序，返回最近的活动
     *
     * @return Result<List<Activity>>
     */
    @GetMapping("/recent")
    public Result<?> recent() {
        try {
            // 创建查询条件
            QueryWrapper<Activity> queryWrapper = new QueryWrapper<>();
            // 只查询未结束的活动
            queryWrapper.ge("end_time", new java.util.Date())
                    // 按开始时间升序排序
                    .orderByAsc("start_time")
                    // 限制返回数量为5条
                    .last("limit 5");

            List<Activity> activities = activityService.list(queryWrapper);
            
            // 更新组织信息
            activities = activityService.updateOrganization(activities);
            
            return Result.OK(activities);
        } catch (Exception e) {
            log.error("获取近期活动失败", e);
            return Result.error("获取近期活动失败：" + e.getMessage());
        }
    }
}
