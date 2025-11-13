package org.jeecg.modules.club.controller;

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
import org.jeecg.modules.club.entity.ClubMember;
import org.jeecg.modules.club.service.IClubMemberService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;

 /**
 * @Description: 社团成员
 * @Author: jeecg-boot
 * @Date:   2025-03-07
 * @Version: V1.0
 */
@Api(tags="社团成员")
@RestController
@RequestMapping("/club/clubMember")
@Slf4j
public class ClubMemberController extends JeecgController<ClubMember, IClubMemberService> {
	@Autowired
	private IClubMemberService clubMemberService;
	
	/**
	 * 分页列表查询
	 *
	 * @param clubMember
	 * @param pageNo
	 * @param pageSize
	 * @param req
	 * @return
	 */
	//@AutoLog(value = "社团成员-分页列表查询")
	@ApiOperation(value="社团成员-分页列表查询", notes="社团成员-分页列表查询")
	@GetMapping(value = "/list")
	public Result<IPage<ClubMember>> queryPageList(ClubMember clubMember,
								   @RequestParam(name="pageNo", defaultValue="1") Integer pageNo,
								   @RequestParam(name="pageSize", defaultValue="10") Integer pageSize,
								   HttpServletRequest req) {
		QueryWrapper<ClubMember> queryWrapper = QueryGenerator.initQueryWrapper(clubMember, req.getParameterMap());
		Page<ClubMember> page = new Page<>(pageNo, pageSize);
		IPage<ClubMember> pageList = clubMemberService.page(page, queryWrapper);
		return Result.OK(pageList);
	}
	
	/**
	 *   添加
	 *
	 * @param clubMember
	 * @return
	 */
	@AutoLog(value = "社团成员-添加")
	@ApiOperation(value="社团成员-添加", notes="社团成员-添加")
	//@RequiresPermissions("org.jeecg.modules.demo:club_member:add")
	@PostMapping(value = "/add")
	public Result<String> add(@RequestBody ClubMember clubMember) {
		clubMemberService.save(clubMember);
		return Result.OK("添加成功！");
	}
	
	/**
	 *  编辑
	 *
	 * @param clubMember
	 * @return
	 */
	@AutoLog(value = "社团成员-编辑")
	@ApiOperation(value="社团成员-编辑", notes="社团成员-编辑")
	//@RequiresPermissions("org.jeecg.modules.demo:club_member:edit")
	@RequestMapping(value = "/edit", method = {RequestMethod.PUT,RequestMethod.POST})
	public Result<String> edit(@RequestBody ClubMember clubMember) {
		clubMemberService.updateById(clubMember);
		return Result.OK("编辑成功!");
	}
	
	/**
	 *   通过id删除
	 *
	 * @param id
	 * @return
	 */
	@AutoLog(value = "社团成员-通过id删除")
	@ApiOperation(value="社团成员-通过id删除", notes="社团成员-通过id删除")
	//@RequiresPermissions("org.jeecg.modules.demo:club_member:delete")
	@DeleteMapping(value = "/delete")
	public Result<String> delete(@RequestParam(name="id",required=true) String id) {
		clubMemberService.removeById(id);
		return Result.OK("删除成功!");
	}
	
	/**
	 *  批量删除
	 *
	 * @param ids
	 * @return
	 */
	@AutoLog(value = "社团成员-批量删除")
	@ApiOperation(value="社团成员-批量删除", notes="社团成员-批量删除")
	//@RequiresPermissions("org.jeecg.modules.demo:club_member:deleteBatch")
	@DeleteMapping(value = "/deleteBatch")
	public Result<String> deleteBatch(@RequestParam(name="ids",required=true) String ids) {
		this.clubMemberService.removeByIds(Arrays.asList(ids.split(",")));
		return Result.OK("批量删除成功!");
	}
	
	/**
	 * 通过id查询
	 *
	 * @param id
	 * @return
	 */
	//@AutoLog(value = "社团成员-通过id查询")
	@ApiOperation(value="社团成员-通过id查询", notes="社团成员-通过id查询")
	@GetMapping(value = "/queryById")
	public Result<ClubMember> queryById(@RequestParam(name="id",required=true) String id) {
		ClubMember clubMember = clubMemberService.getById(id);
		if(clubMember==null) {
			return Result.error("未找到对应数据");
		}
		return Result.OK(clubMember);
	}

    /**
    * 导出excel
    *
    * @param request
    * @param clubMember
    */
    //@RequiresPermissions("org.jeecg.modules.demo:club_member:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ClubMember clubMember) {
        return super.exportXls(request, clubMember, ClubMember.class, "社团成员");
    }

    /**
      * 通过excel导入数据
    *
    * @param request
    * @param response
    * @return
    */
    //@RequiresPermissions("club_member:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ClubMember.class);
    }

}
