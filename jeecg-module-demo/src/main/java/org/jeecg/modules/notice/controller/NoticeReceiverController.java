package org.jeecg.modules.notice.controller;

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
import org.jeecg.modules.notice.entity.NoticeReceiver;
import org.jeecg.modules.notice.service.INoticeReceiverService;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;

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
 * @Description: 通知接收表
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
@Api(tags="通知接收表")
@RestController
@RequestMapping("/notice/noticeReceiver")
@Slf4j
public class NoticeReceiverController extends JeecgController<NoticeReceiver, INoticeReceiverService> {
	@Autowired
	private INoticeReceiverService noticeReceiverService;
	
	/**
	 * 分页列表查询
	 *
	 * @param noticeReceiver
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "通知接收表-分页列表查询")
	@ApiOperation(value="通知接收表-分页列表查询", notes="通知接收表-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<NoticeReceiver>> queryPageList(NoticeReceiver noticeReceiver,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<NoticeReceiver> queryWrapper = QueryGenerator.initQueryWrapper(noticeReceiver, req.getParameterMap());
		Page<NoticeReceiver> page = new Page<NoticeReceiver>(pageNo, pageSize);
		IPage<NoticeReceiver> pageList = noticeReceiverService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param noticeReceiver
	 * @return
	 */
	@AutoLog(value = "通知接收表-添加")
	@ApiOperation(value="通知接收表-添加", notes="通知接收表-添加")
	//@RequiresPermissions("org.jeecg.modules.demo:notice_receiver:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody NoticeReceiver noticeReceiver) {
		noticeReceiverService.save(noticeReceiver);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param noticeReceiver
	 * @return
	 */
	@AutoLog(value = "通知接收表-编辑")
	@ApiOperation(value="通知接收表-编辑", notes="通知接收表-编辑")
	//@RequiresPermissions("org.jeecg.modules.demo:notice_receiver:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody NoticeReceiver noticeReceiver) {
		noticeReceiverService.updateById(noticeReceiver);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "通知接收表-通过id删除")
	@ApiOperation(value="通知接收表-通过id删除", notes="通知接收表-通过id删除")
	//@RequiresPermissions("org.jeecg.modules.demo:notice_receiver:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		noticeReceiverService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "通知接收表-批量删除")
	@ApiOperation(value="通知接收表-批量删除", notes="通知接收表-批量删除")
	//@RequiresPermissions("org.jeecg.modules.demo:notice_receiver:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.noticeReceiverService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "通知接收表-通过id查询")
	@ApiOperation(value="通知接收表-通过id查询", notes="通知接收表-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<NoticeReceiver> queryById(@RequestParam(name="id",required=true) String id) {
		NoticeReceiver noticeReceiver = noticeReceiverService.getById(id);
		if(noticeReceiver==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(noticeReceiver);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param noticeReceiver
    */
    //@RequiresPermissions("org.jeecg.modules.demo:notice_receiver:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, NoticeReceiver noticeReceiver) {
        return super.exportXls(request, noticeReceiver, NoticeReceiver.class, "通知接收表");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("notice_receiver:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, NoticeReceiver.class);
    }

}
