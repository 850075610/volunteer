package org.jeecg.modules.checkin.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.aspect.annotation.AutoLog;
import org.jeecg.common.system.base.controller.JeecgController;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.checkin.entity.CheckIn;
import org.jeecg.modules.checkin.service.ICheckInService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 签到表
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
@Api(tags="签到表")
@RestController
@RequestMapping("/checkin/checkIn")
@Slf4j
public class CheckInController extends JeecgController<CheckIn, ICheckInService> {
	@Autowired
	private ICheckInService checkInService;
	
	/**
	 * 分页列表查询
	 *
	 * @param checkIn
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "签到表-分页列表查询")
	@ApiOperation(value="签到表-分页列表查询", notes="签到表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<CheckIn>> queryPageList(CheckIn checkIn,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<CheckIn> queryWrapper = QueryGenerator.initQueryWrapper(checkIn, req.getParameterMap());
		Page<CheckIn> page = new Page<>(pageNo, pageSize);
		IPage<CheckIn> pageList = checkInService.page(page, queryWrapper);
		List<CheckIn> records = pageList.getRecords();
		List<CheckIn> recordList = checkInService.updateFields(records);
		Page<CheckIn> page1 = new Page<>(pageNo, pageSize);
		List<CheckIn> list = recordList.stream().skip((long) (pageNo - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
		page1.setRecords(list);
		int size = recordList.size();
		page1.setTotal(size);
		page1.setSize(pageSize);
		page1.setPages(!recordList.isEmpty() && size % pageSize == 0 ? size / pageSize : size / pageSize + 1);
		return Result.OK(page1);
	}
	
	/**
	 *   添加
	 *
	 * @param checkIn
	 * @return
	 */
	@AutoLog(value = "签到表-添加")
	@ApiOperation(value="签到表-添加", notes="签到表-添加")
	//@RequiresPermissions("org.jeecg.modules.demo:check_in:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody CheckIn checkIn) {
		checkInService.save(checkIn);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param checkIn
	 * @return
	 */
	@AutoLog(value = "签到表-编辑")
	@ApiOperation(value="签到表-编辑", notes="签到表-编辑")
	//@RequiresPermissions("org.jeecg.modules.demo:check_in:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody CheckIn checkIn) {
		checkInService.updateById(checkIn);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "签到表-通过id删除")
	@ApiOperation(value="签到表-通过id删除", notes="签到表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules.demo:check_in:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		checkInService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "签到表-批量删除")
	@ApiOperation(value="签到表-批量删除", notes="签到表-批量删除")
	//@RequiresPermissions("org.jeecg.modules.demo:check_in:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.checkInService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "签到表-通过id查询")
	@ApiOperation(value="签到表-通过id查询", notes="签到表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<CheckIn> queryById(@RequestParam(name="id",required=true) String id) {
		CheckIn checkIn = checkInService.getById(id);
		if(checkIn==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(checkIn);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param checkIn
    */
    //@RequiresPermissions("org.jeecg.modules.demo:check_in:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, CheckIn checkIn) {
        return super.exportXls(request, checkIn, CheckIn.class, "签到表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("check_in:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, CheckIn.class);
    }

}
