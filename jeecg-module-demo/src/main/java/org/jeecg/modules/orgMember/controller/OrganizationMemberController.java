package org.jeecg.modules.orgMember.controller;

import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.google.common.base.Joiner;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.api.vo.Result;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.jeecg.common.system.query.QueryGenerator;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.common.util.oConvertUtils;
import org.jeecg.modules.orgMember.entity.OrganizationMember;
import org.jeecg.modules.orgMember.service.IOrganizationMemberService;
import org.jeecg.modules.organization.entity.Organization;
import org.jeecg.modules.organization.mapper.OrganizationMapper;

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
 * @Description: 社团成员表
 * @Author: jeecg-boot
 * @Date: 2025-03-07
 * @Version: V1.0
 */
@Api(tags = "社团成员表")
@RestController
@RequestMapping("/orgMember/organizationMember")
@Slf4j
public class OrganizationMemberController extends JeecgController<OrganizationMember, IOrganizationMemberService> {
    @Autowired
    private IOrganizationMemberService organizationMemberService;
    
    @Autowired
    private OrganizationMapper organizationMapper;
    
    @Autowired
    private ISysBaseAPI sysBaseAPI;

    /**
     * 分页列表查询
     *
     * @param organizationMember
     * @param pageNo
     * @param pageSize
     * @param req
     * @return
     */
    //@AutoLog(value = "社团成员表-分页列表查询")
    @ApiOperation(value = "社团成员表-分页列表查询", notes = "社团成员表-分页列表查询")
    @GetMapping(value = "/list")
    public Result<IPage<OrganizationMember>> queryPageList(OrganizationMember organizationMember,
                                                           @RequestParam(name = "pageNo", defaultValue = "1") Integer pageNo,
                                                           @RequestParam(name = "pageSize", defaultValue = "10") Integer pageSize,
                                                           HttpServletRequest req) {
        QueryWrapper<OrganizationMember> queryWrapper = QueryGenerator.initQueryWrapper(organizationMember, req.getParameterMap());
        Page<OrganizationMember> page = new Page<>(pageNo, pageSize);
        IPage<OrganizationMember> pageList = organizationMemberService.page(page, queryWrapper);
        List<OrganizationMember> records = pageList.getRecords();
        List<OrganizationMember> recordList = organizationMemberService.updateOrgAndUser(records);
        Page<OrganizationMember> page1 = new Page<>(pageNo, pageSize);
        List<OrganizationMember> list = recordList.stream().skip((long) (pageNo - 1) * pageSize).limit(pageSize).collect(Collectors.toList());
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
     * @param organizationMember
     * @return
     */
    @AutoLog(value = "社团成员表-添加")
    @ApiOperation(value = "社团成员表-添加", notes = "社团成员表-添加")
    //@RequiresPermissions("org.jeecg.modules.demo:organization_member:add")
    @PostMapping(value = "/add")
    public Result<String> add(@RequestBody OrganizationMember organizationMember) {
        organizationMemberService.save(organizationMember);
        return Result.OK("添加成功！");
    }

    /**
     * 往社团成员表（organization_member）里添加一条记录，设置状态为待审核，只有对应社团的会长以及超级管理员才能审核通过
     *
     * @return Result<String>
     */
    @PostMapping(value = "/applyEnter")
    public Result<String> applyEnter(@RequestBody Organization organization) {
//        当前 UserId 也要作为参数传进来
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        String userId = user.getId();
        OrganizationMember member = new OrganizationMember(organization, userId, "普通成员/志愿者");
        organizationMemberService.save(member);
        return Result.ok("请等待审批");
    }

    /**
     * 编辑
     *
     * @param organizationMember
     * @returnl
     */
    @AutoLog(value = "社团成员表-编辑")
    @ApiOperation(value = "社团成员表-编辑", notes = "社团成员表-编辑")
    //@RequiresPermissions("org.jeecg.modules.demo:organization_member:edit")
    @RequestMapping(value = "/edit", method = {RequestMethod.PUT, RequestMethod.POST})
    public Result<String> edit(@RequestBody OrganizationMember organizationMember) {
        organizationMemberService.updateById(organizationMember);
        return Result.OK("编辑成功!");
    }

    /**
     * 通过id删除
     *
     * @param id
     * @return
     */
    @AutoLog(value = "社团成员表-通过id删除")
    @ApiOperation(value = "社团成员表-通过id删除", notes = "社团成员表-通过id删除")
    //@RequiresPermissions("org.jeecg.modules.demo:organization_member:delete")
    @DeleteMapping(value = "/delete")
    public Result<String> delete(@RequestParam(name = "id", required = true) String id) {
        organizationMemberService.removeById(id);
        return Result.OK("删除成功!");
    }

    /**
     * 批量删除
     *
     * @param ids
     * @return
     */
    @AutoLog(value = "社团成员表-批量删除")
    @ApiOperation(value = "社团成员表-批量删除", notes = "社团成员表-批量删除")
    //@RequiresPermissions("org.jeecg.modules.demo:organization_member:deleteBatch")
    @DeleteMapping(value = "/deleteBatch")
    public Result<String> deleteBatch(@RequestParam(name = "ids", required = true) String ids) {
        this.organizationMemberService.removeByIds(Arrays.asList(ids.split(",")));
        return Result.OK("批量删除成功!");
    }

    /**
     * 通过id查询
     *
     * @param id
     * @return
     */
    //@AutoLog(value = "社团成员表-通过id查询")
    @ApiOperation(value = "社团成员表-通过id查询", notes = "社团成员表-通过id查询")
    @GetMapping(value = "/queryById")
    public Result<OrganizationMember> queryById(@RequestParam(name = "id", required = true) String id) {
        OrganizationMember organizationMember = organizationMemberService.getById(id);
        if (organizationMember == null) {
            return Result.error("未找到对应数据");
        }
        return Result.OK(organizationMember);
    }

    /**
     * 导出excel
     *
     * @param request
     * @param organizationMember
     */
    //@RequiresPermissions("org.jeecg.modules.demo:organization_member:exportXls")
    @RequestMapping(value = "/exportXls")
    public ModelAndView exportXls(HttpServletRequest request, OrganizationMember organizationMember) {
        return super.exportXls(request, organizationMember, OrganizationMember.class, "社团成员表");
    }

    /**
     * 通过excel导入数据
     *
     * @param request
     * @param response
     * @return
     */
    //@RequiresPermissions("organization_member:importExcel")
    @RequestMapping(value = "/importExcel", method = RequestMethod.POST)
    public Result<?> importExcel(HttpServletRequest request, HttpServletResponse response) {
        return super.importExcel(request, response, OrganizationMember.class);
    }

    /**
     * 获取指定协会的所有申请
     *
     * @param organizationId 协会ID
     * @return 申请列表
     */
    @AutoLog(value = "社团成员表-获取指定协会的所有申请")
    @ApiOperation(value = "社团成员表-获取指定协会的所有申请", notes = "社团成员表-获取指定协会的所有申请")
    @GetMapping(value = "/getApplicationsByOrgId")
    public Result<List<OrganizationMember>> getApplicationsByOrgId(@RequestParam(name = "organizationId", required = true) String organizationId) {
        return organizationMemberService.getApplicationsByOrgId(organizationId);
    }
    
    /**
     * 获取当前用户管理的协会的所有申请
     *
     * @return 申请列表
     */
    @AutoLog(value = "社团成员表-获取当前用户管理的协会的所有申请")
    @ApiOperation(value = "社团成员表-获取当前用户管理的协会的所有申请", notes = "社团成员表-获取当前用户管理的协会的所有申请")
    @GetMapping(value = "/getMyManagedApplications")
    public Result<List<OrganizationMember>> getMyManagedApplications() {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null) {
            return Result.error("未登录或登录已过期");
        }
        
        String userId = user.getId();
        String username = user.getUsername();
        
        // 获取用户角色
        Set<String> roleSet = sysBaseAPI.getUserRoleSet(username);
        
        // 如果不是协会会长，返回错误
        if (!roleSet.contains("hr")) {
            return Result.error("您不是协会会长，无权查看申请");
        }
        
        // 查询该用户管理的所有协会ID
        QueryWrapper<Organization> orgQuery = new QueryWrapper<>();
        orgQuery.eq("leader_id", userId);
        List<Organization> organizations = organizationMapper.selectList(orgQuery);
        
        if (organizations == null || organizations.isEmpty()) {
            return Result.error("您没有管理的协会");
        }
        
        // 获取所有管理的协会ID
        List<String> managedOrgIds = organizations.stream()
                .map(Organization::getId)
                .collect(Collectors.toList());
        
        // 查询这些协会的所有申请
        QueryWrapper<OrganizationMember> query = new QueryWrapper<>();
        query.in("organization_id", managedOrgIds);
        // 只查询待审核的申请
        query.eq("status", 0);
        List<OrganizationMember> applications = organizationMemberService.list(query);
        
        // 更新用户名和组织名称
        if (applications != null && !applications.isEmpty()) {
            applications = organizationMemberService.updateOrgAndUser(applications);
        }
        
        return Result.OK(applications);
    }

    /**
     * 获取当前用户在所有社团的申请状态
     * 返回格式: { organizationId: status }
     * status: 
     * - 'member': 已是成员
     * - 'pending': 申请待审核
     * - null: 未申请
     *
     * @return Result<Map<String, String>>
     */
    @GetMapping(value = "/getApplicationStatus")
    public Result<Map<String, String>> getApplicationStatus() {
        try {
            // 获取当前登录用户
            LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
            if (user == null) {
                return Result.error("未登录或登录已过期");
            }
            String userId = user.getId();

            // 查询该用户的所有社团申请记录
            QueryWrapper<OrganizationMember> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("user_id", userId);
            List<OrganizationMember> memberRecords = organizationMemberService.list(queryWrapper);

            // 构建返回结果
            Map<String, String> statusMap = memberRecords.stream()
                .collect(Collectors.toMap(
                    OrganizationMember::getOrganizationId,
                    member -> {
                        // status: 0-待审核, 1-已通过, 2-已拒绝
                        Integer status = member.getStatus();
                        if (status == null) return null;
                        switch (status) {
                            case 1:
                                return "member";
                            case 0:
                                return "pending";
                            default:
                                return null;
                        }
                    }
                ));

            return Result.OK(statusMap);
        } catch (Exception e) {
            log.error("获取申请状态失败", e);
            return Result.error("获取申请状态失败：" + e.getMessage());
        }
    }

    /**
     * 退出社团
     */
    @AutoLog(value = "社团成员表-退出社团")
    @ApiOperation(value = "社团成员表-退出社团", notes = "退出社团")
    @PostMapping(value = "/quit")
    public Result<?> quit(@RequestParam(name = "organizationId", required = true) String organizationId) {
        // 获取当前登录用户
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null) {
            return Result.error("未登录或登录已过期");
        }

        // 查询成员记录
        QueryWrapper<OrganizationMember> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("organization_id", organizationId)
                .eq("user_id", user.getId())
                .eq("status", 1); // 只有正式成员才能退出

        OrganizationMember member = organizationMemberService.getOne(queryWrapper);
        if (member == null) {
            return Result.error("您不是该社团的成员");
        }

        // 删除成员记录
        boolean success = organizationMemberService.removeById(member.getId());
        if (success) {
            return Result.OK("退出社团成功");
        } else {
            return Result.error("退出社团失败");
        }
    }

    /**
     * 取消入团申请
     */
    @AutoLog(value = "社团成员表-取消入团申请")
    @ApiOperation(value = "社团成员表-取消入团申请", notes = "取消入团申请")
    @PostMapping(value = "/cancel")
    public Result<?> cancel(@RequestParam(name = "organizationId", required = true) String organizationId) {
        // 获取当前登录用户
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        if (user == null) {
            return Result.error("未登录或登录已过期");
        }

        // 查询申请记录
        QueryWrapper<OrganizationMember> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("organization_id", organizationId)
                .eq("user_id", user.getId())
                .eq("status", 0); // 只能取消待审核的申请

        OrganizationMember member = organizationMemberService.getOne(queryWrapper);
        if (member == null) {
            return Result.error("未找到待审核的入团申请");
        }

        // 删除申请记录
        boolean success = organizationMemberService.removeById(member.getId());
        if (success) {
            return Result.OK("取消申请成功");
        } else {
            return Result.error("取消申请失败");
        }
    }

}
