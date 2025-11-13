package org.jeecg.modules.forum.controller;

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
import org.jeecg.modules.forum.entity.ForumComment;
import org.jeecg.modules.forum.service.IForumCommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @Description: 论坛评论管理
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Api(tags = "论坛评论管理")
@RestController
@RequestMapping("/forum/forumComment")
@Slf4j
public class ForumCommentController extends JeecgController<ForumComment, IForumCommentService> {
    @Autowired
    private IForumCommentService forumCommentService;

    /**
     * 分页列表查询
     *
     * @param forumComment
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "论坛评论管理-分页列表查询")
    @ApiOperation(value = "论坛评论管理-分页列表查询", notes = "论坛评论管理-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<ForumComment>> queryPageList(ForumComment forumComment,
                                                     @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                     @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                     HttpServletRequest req) {
        QueryWrapper<ForumComment> queryWrapper = QueryGenerator.initQueryWrapper(forumComment, req.getParameterMap());
        Page<ForumComment> page = new Page<>(pageNo, pageSize);
        IPage<ForumComment> pageList = forumCommentService.page(page, queryWrapper);
        return Result.OK(pageList);
    }

    @GetMapping("/comments/{postId}")
    public Result<?> getCommentList(@PathVariable String postId) {
        List<Map<String, Object>> comments = forumCommentService.getCommentsByPostId(postId);
        return Result.OK(comments);
    }

    /**
     * 添加
     *
     * @param forumComment
     * @return
     */
    @AutoLog(value = "论坛评论管理-添加")
    @ApiOperation(value = "论坛评论管理-添加", notes = "论坛评论管理-添加")
    //@RequiresPermissions("org.jeecg.modules.demo:forum_comment:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody ForumComment forumComment) {
//		设置 authorId 为当前登录用户的 id
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        forumComment.setAuthorId(user.getId());
        forumCommentService.save(forumComment);
        return Result.OK("添加成功！");
    }

    /**
     * 编辑
     *
     * @param forumComment
     * @return
     */
    @AutoLog(value = "论坛评论管理-编辑")
    @ApiOperation(value = "论坛评论管理-编辑", notes = "论坛评论管理-编辑")
    //@RequiresPermissions("org.jeecg.modules.demo:forum_comment:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody ForumComment forumComment) {
        forumCommentService.updateById(forumComment);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "论坛评论管理-通过id删除")
    @ApiOperation(value = "论坛评论管理-通过id删除", notes = "论坛评论管理-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.demo:forum_comment:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        forumCommentService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "论坛评论管理-批量删除")
    @ApiOperation(value = "论坛评论管理-批量删除", notes = "论坛评论管理-批量删除")
    //@RequiresPermissions("org.jeecg.modules.demo:forum_comment:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.forumCommentService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "论坛评论管理-通过id查询")
    @ApiOperation(value = "论坛评论管理-通过id查询", notes = "论坛评论管理-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<ForumComment> queryById(@RequestParam(name = "id", required = true) String id) {
        ForumComment forumComment = forumCommentService.getById(id);
        if (forumComment == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(forumComment);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param forumComment
     */
    //@RequiresPermissions("org.jeecg.modules.demo:forum_comment:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, ForumComment forumComment) {
        return super.exportXls(request, forumComment, ForumComment.class, "论坛评论管理");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("forum_comment:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, ForumComment.class);
    }

}
