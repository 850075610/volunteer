package org.jeecg.modules.volunteer.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoDict;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.volunteer.entity.Volunteer;
import org.jeecg.modules.volunteer.service.IVolunteerService;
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
 * @Description: 志愿者表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Api(tags = "志愿者表")
@RestController
@RequestMapping("/volunteer/volunteer")
@Slf4j
public class VolunteerController extends JeecgController<Volunteer, IVolunteerService> {
    @Autowired
    private IVolunteerService volunteerService;

    /**
     * 分页列表查询
     *
     * @param volunteer
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "志愿者表-分页列表查询")
    @ApiOperation(value = "志愿者表-分页列表查询", notes = "志愿者表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<Volunteer>> queryPageList(Volunteer volunteer,
                                                  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                  HttpServletRequest req) {
        QueryWrapper<Volunteer> queryWrapper = QueryGenerator.initQueryWrapper(volunteer, req.getParameterMap());
        Page<Volunteer> page = new Page<Volunteer>(pageNo, pageSize);
        IPage<Volunteer> pageList = volunteerService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    /**
     * 添加
     *
     * @param volunteer
     * @return
     */
    @AutoLog(value = "志愿者表-添加")
    @ApiOperation(value = "志愿者表-添加", notes = "志愿者表-添加")
    //@RequiresPermissions("org.jeecg.modules.demo:volunteer:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody Volunteer volunteer) {
        volunteerService.save(volunteer);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param volunteer
     * @return
     */
    @AutoLog(value = "志愿者表-编辑")
    @ApiOperation(value = "志愿者表-编辑", notes = "志愿者表-编辑")
    //@RequiresPermissions("org.jeecg.modules.demo:volunteer:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody Volunteer volunteer) {
        volunteerService.updateById(volunteer);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "志愿者表-通过id删除")
    @ApiOperation(value = "志愿者表-通过id删除", notes = "志愿者表-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.demo:volunteer:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        volunteerService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "志愿者表-批量删除")
    @ApiOperation(value = "志愿者表-批量删除", notes = "志愿者表-批量删除")
    //@RequiresPermissions("org.jeecg.modules.demo:volunteer:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.volunteerService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "志愿者表-通过id查询")
    @ApiOperation(value = "志愿者表-通过id查询", notes = "志愿者表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<Volunteer> queryById(@RequestParam(name = "id", required = true) String id) {
        Volunteer volunteer = volunteerService.getById(id);
        if (volunteer == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(volunteer);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param volunteer
     */
    //@RequiresPermissions("org.jeecg.modules.demo:volunteer:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Volunteer volunteer) {
        return super.exportXls(request, volunteer, Volunteer.class, "志愿者表");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("volunteer:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, Volunteer.class);
    }

    @GetMapping("/statistics")
    public Result<?> getStatistics() {
        return Result.OK(volunteerService.getStatistics());
    }

    /**
     * 获取志愿者统计数据
     * 包括已参加活动次数、服务时长、加入社团数、积分等
     *
     * @return Result<Map<String, Object>>
     */
    @GetMapping("/stats")
    public Result<?> stats() {
        try {
            // 获取当前登录用户的统计数据
            Map<String, Object> stats = volunteerService.getVolunteerStats();
            
            // 如果没有设置目标，添加默认目标值
            if (!stats.containsKey("targetHours")) {
                stats.put("targetHours", 50);
            }
            if (!stats.containsKey("targetPoints")) {
                stats.put("targetPoints", 200);
            }
            
            return Result.OK(stats);
        } catch (Exception e) {
            log.error("获取志愿者统计数据失败", e);
            return Result.error("获取统计数据失败：" + e.getMessage());
        }
    }

    /**
     * 加 AutoDict 注解是为了渲染 status 字段
     *
     * @return Result<?>
     */
    @AutoDict
    @GetMapping("/activities/recent")
    public Result<IPage<Activity>> getRecentActivities() {
        List<Activity> recordList = volunteerService.getRecentActivities();
        int pageSize = 10;
        Page<Activity> page1 = new Page<>();
        List<Activity> list = recordList.stream().skip(0).limit(pageSize).collect(Collectors.toList());
        page1.setRecords(list);
        int size = recordList.size();
        page1.setTotal(size);
        page1.setSize(pageSize);
        page1.setPages(!recordList.isEmpty() && size % pageSize == 0 ? size / pageSize : size / pageSize + 1);
        return Result.OK(page1);
    }

    @GetMapping("/top")
    public Result<?> getTopVolunteers() {
        return Result.OK(volunteerService.getTopVolunteers());
    }

    @GetMapping("/activity/join/{id}")
    public Result<?> joinActivity(@PathVariable String id) {
        volunteerService.joinActivity(id);
        return Result.OK("报名成功");
    }
}
