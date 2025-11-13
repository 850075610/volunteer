package org.jeecg.modules.orgMember.service;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.jeecg.common.api.vo.Result;
import org.jeecg.modules.orgMember.entity.OrganizationMember;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 社团成员表
 * @Author: jeecg-boot
 * @Date:   2025-03-07
 * @Version: V1.0
 */
public interface IOrganizationMemberService extends IService<OrganizationMember> {

    /**
     * 更新组织和用户信息并计算活动参与率
     * @param records 成员记录列表
     * @return 更新后的成员记录列表
     */
    List<OrganizationMember> updateOrgAndUser(List<OrganizationMember> records);
    
    /**
     * 重写分页方法，实现协会会长只能看到自己管理的社团的申请情况
     * @param page 分页参数
     * @param queryWrapper 查询条件
     * @param <E> 分页类型
     * @return 分页结果
     */
    <E extends IPage<OrganizationMember>> E page(E page, Wrapper<OrganizationMember> queryWrapper);
    
    /**
     * 获取指定协会的所有申请
     * @param organizationId 协会ID
     * @return 申请列表
     */
    Result<List<OrganizationMember>> getApplicationsByOrgId(String organizationId);
}
