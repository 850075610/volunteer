package org.jeecg.modules.organization.service;

import org.jeecg.modules.organization.entity.Organization;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: organization
 * @Author: jeecg-boot
 * @Date:   2025-03-07
 * @Version: V1.0
 */
public interface IOrganizationService extends IService<Organization> {

    List<Organization> updateLeader(List<Organization> records);
}
