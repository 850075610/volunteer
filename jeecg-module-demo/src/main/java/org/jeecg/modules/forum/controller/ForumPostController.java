package org.jeecg.modules.forum.controller;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.activity.entity.Activity;
import org.jeecg.modules.forum.entity.ForumPost;
import org.jeecg.modules.forum.service.IForumPostService;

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
 * @Description: 论坛发帖管理
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Api(tags = "论坛发帖管理")
@RestController
@RequestMapping("/forum/forumPost")
@Slf4j
public class ForumPostController extends JeecgController<ForumPost, IForumPostService> {
    @Autowired
    private IForumPostService forumPostService;

    /**
     * 分页列表查询
     *
     * @param forumPost
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "论坛发帖管理-分页列表查询")
    @ApiOperation(value = "论坛发帖管理-分页列表查询", notes = "论坛发帖管理-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<ForumPost>> queryPageList(ForumPost forumPost,
                                                  @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                  @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                  HttpServletRequest req) {
        QueryWrapper<ForumPost> queryWrapper = QueryGenerator.initQueryWrapper(forumPost, req.getParameterMap());
        Page<ForumPost> page = new Page<>(pageNo, pageSize);
        IPage<ForumPost> pageList = forumPostService.page(page, queryWrapper);
        List<ForumPost> records = pageList.getRecords();
        List<ForumPost> recordList = forumPostService.updateFields(records);
        Page<ForumPost> page1 = new Page<>(pageNo, pageSize);
        List<ForumPost> list = recordList.stream().skip((long) (pageNo - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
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
     * @param forumPost
     * @return
     */
    @AutoLog(value = "论坛发帖管理-添加")
    @ApiOperation(value = "论坛发帖管理-添加", notes = "论坛发帖管理-添加")
    //@RequiresPermissions("org.jeecg.modules.demo:forum_post:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody ForumPost forumPost) {
//		默认设置 AuthorId 为当前登陆用户的 id
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        forumPost.setAuthorId(sysUser.getId());
        forumPostService.save(forumPost);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param forumPost
     * @return
     */
    @AutoLog(value = "论坛发帖管理-编辑")
    @ApiOperation(value = "论坛发帖管理-编辑", notes = "论坛发帖管理-编辑")
    //@RequiresPermissions("org.jeecg.modules.demo:forum_post:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody ForumPost forumPost) {
        //		默认设置 AuthorId 为当前登陆用户的 id
        LoginUser sysUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        forumPost.setAuthorId(sysUser.getId());
        forumPostService.updateById(forumPost);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "论坛发帖管理-通过id删除")
    @ApiOperation(value = "论坛发帖管理-通过id删除", notes = "论坛发帖管理-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.demo:forum_post:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        forumPostService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "论坛发帖管理-批量删除")
    @ApiOperation(value = "论坛发帖管理-批量删除", notes = "论坛发帖管理-批量删除")
    //@RequiresPermissions("org.jeecg.modules.demo:forum_post:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids") String ids) {
        this.forumPostService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "论坛发帖管理-通过id查询")
    @ApiOperation(value = "论坛发帖管理-通过id查询", notes = "论坛发帖管理-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<ForumPost> queryById(@RequestParam(name = "id") String id) {
        ForumPost forumPost = forumPostService.getById(id);
        if (forumPost == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(forumPost);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param forumPost
     */
    //@RequiresPermissions("org.jeecg.modules.demo:forum_post:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ForumPost forumPost) {
        return super.exportXls(request, forumPost, ForumPost.class, "论坛发帖管理");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("forum_post:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ForumPost.class);
    }

}
