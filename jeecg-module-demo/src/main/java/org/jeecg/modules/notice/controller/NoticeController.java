package org.jeecg.modules.notice.controller;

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
import org.jeecg.modules.notice.entity.Notice;
import org.jeecg.modules.notice.service.INoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 通知表
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
@Api(tags="通知表")
@RestController
@RequestMapping("/notice/notice")
@Slf4j
public class NoticeController extends JeecgController<Notice, INoticeService> {
	@Autowired
	private INoticeService noticeService;
	
	/**
	 * 分页列表查询
	 *
	 * @param notice
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "通知表-分页列表查询")
	@ApiOperation(value="通知表-分页列表查询", notes="通知表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<Notice>> queryPageList(Notice notice,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<Notice> queryWrapper = QueryGenerator.initQueryWrapper(notice, req.getParameterMap());
		Page<Notice> page = new Page<Notice>(pageNo, pageSize);
		IPage<Notice> pageList = noticeService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param notice
	 * @return
	 */
	@AutoLog(value = "通知表-添加")
	@ApiOperation(value="通知表-添加", notes="通知表-添加")
	//@RequiresPermissions("org.jeecg.modules.demo:notice:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody Notice notice) {
		noticeService.save(notice);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param notice
	 * @return
	 */
	@AutoLog(value = "通知表-编辑")
	@ApiOperation(value="通知表-编辑", notes="通知表-编辑")
	//@RequiresPermissions("org.jeecg.modules.demo:notice:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody Notice notice) {
		noticeService.updateById(notice);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "通知表-通过id删除")
	@ApiOperation(value="通知表-通过id删除", notes="通知表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules.demo:notice:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		noticeService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "通知表-批量删除")
	@ApiOperation(value="通知表-批量删除", notes="通知表-批量删除")
	//@RequiresPermissions("org.jeecg.modules.demo:notice:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.noticeService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "通知表-通过id查询")
	@ApiOperation(value="通知表-通过id查询", notes="通知表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<Notice> queryById(@RequestParam(name="id",required=true) String id) {
		Notice notice = noticeService.getById(id);
		if(notice==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(notice);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param notice
    */
    //@RequiresPermissions("org.jeecg.modules.demo:notice:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, Notice notice) {
        return super.exportXls(request, notice, Notice.class, "通知表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("notice:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, Notice.class);
    }

}
