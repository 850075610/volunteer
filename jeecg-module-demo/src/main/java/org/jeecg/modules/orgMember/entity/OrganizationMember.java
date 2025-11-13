package org.jeecg.modules.orgMember.entity;

import java.io.Serializable;
import java.util.Date;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.NoArgsConstructor;
import org.jeecg.modules.organization.entity.Organization;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 社团成员表
 * @Author: jeecg-boot
 * @Date: 2025-03-07
 * @Version: V1.0
 */
@Data
@NoArgsConstructor
@TableName("organization_member")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "organization_member对象", description = "社团成员表")
public class OrganizationMember implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Integer id;
    /**
     * 社团Id
     */
    @Excel(name = "社团Id", width = 15)
    @ApiModelProperty(value = "社团Id")
    private String organizationId;
    /**
     * 社团
     */
    @TableField(exist = false)
    private String organization;
    /**
     * 用户Id
     */
    @Excel(name = "用户Id", width = 15)
    @ApiModelProperty(value = "用户Id")
    private String userId;
    /**
     * 用户
     */
    @TableField(exist = false)
    private String user;
    /**
     * 加入时间
     */
    @Excel(name = "加入时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "加入时间")
    private Date joinTime;
    /**
     * 状态：0-待审核，1-已通过，2-已拒绝
     */
    @Excel(name = "状态", width = 15, dicCode = "member_status")
    @Dict(dicCode = "member_status")
    @ApiModelProperty(value = "状态")
    private Integer status;
    /**
     * 角色
     */
    @Excel(name = "角色", width = 15, dicCode = "member_role")
    @Dict(dicCode = "member_role")
    @ApiModelProperty(value = "角色")
    private String role;

    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    /**
     * 活动参与率
     */
    @TableField(exist = false)
    private Double activityRate;

    public OrganizationMember(Organization organization, String userId, String role) {
        this.organizationId = organization.getId();
        this.userId = userId;
        this.status = 0;
        this.role = role;
    }
}
