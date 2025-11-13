package org.jeecg.modules.organization.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.orgMember.entity.OrganizationMember;
import org.jeecg.modules.orgMember.mapper.OrganizationMemberMapper;
import org.jeecg.modules.organization.entity.Organization;
import org.jeecg.modules.organization.mapper.OrganizationMapper;
import org.jeecg.modules.organization.service.IOrganizationService;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.mapper.SysUserMapper;
import org.jeecg.common.system.api.ISysBaseAPI;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.Set;

/**
 * @Description: organization
 * @Author: jeecg-boot
 * @Date: 2025-03-07
 * @Version: V1.0
 */
@Service
public class OrganizationServiceImpl extends ServiceImpl<OrganizationMapper, Organization> implements IOrganizationService {
    @Resource
    private SysUserMapper userMapper;
    
    @Resource
    private ISysBaseAPI sysBaseAPI;

    @Resource
    private OrganizationMemberMapper memberMapper;

    /**
     * @param records
     * @return
     */
    @Override
    public List<Organization> updateLeader(List<Organization> records) {
        List<SysUser> sysUsers = userMapper.selectList(null);
        Map<String, String> id2NameMap = sysUsers.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealname));
        QueryWrapper<OrganizationMember> wrapper = new QueryWrapper<>();
        wrapper.eq("status",1);
        List<OrganizationMember> memberList = memberMapper.selectList(wrapper);
        Map<String, Long> id2CntMap = memberList.stream()
                .collect(Collectors.groupingBy(
                        OrganizationMember::getOrganizationId, // 按 organizationId 分组
                        Collectors.counting()                  // 统计每组的元素数量
                ));
        for (Organization record : records) {
            record.setLeader(id2NameMap.getOrDefault(record.getLeaderId(), "未知"));
            record.setMembers(Math.toIntExact(id2CntMap.getOrDefault(record.getId(), 0L)));
        }
        return records;
    }

    /**
     * @param page
     * @param queryWrapper
     * @param <E>
     * @return
     */
    @Override
    public <E extends IPage<Organization>> E page(E page, Wrapper<Organization> queryWrapper) {
        // 获取当前用户
        LoginUser currentUser = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        
        if (currentUser != null) {
            String username = currentUser.getUsername();
            String userId = currentUser.getId();
            
            // 获取用户角色
            Set<String> roleSet = sysBaseAPI.getUserRoleSet(username);
            
            // 处理查询条件
            if (queryWrapper instanceof QueryWrapper) {
                QueryWrapper<Organization> query = (QueryWrapper<Organization>) queryWrapper;
                
                // 协会会长：仅查询自己管理的协会（leader_id = 当前用户ID）
                if (roleSet.contains("hr")) {
                    query.eq("leader_id", userId);
                }
                // 管理员 admin：无需过滤，查询全部
                // 其他角色按需处理
            }
        }
        
        // 执行分页查询
        return super.page(page, queryWrapper);
    }
}
