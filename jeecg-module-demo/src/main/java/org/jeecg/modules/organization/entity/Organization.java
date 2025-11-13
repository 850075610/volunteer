package org.jeecg.modules.organization.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 协会
 * @Author: jeecg-boot
 * @Date: 2025-03-07
 * @Version: V1.0
 */
@Data
@TableName("organization")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "organization对象", description = "organization")
public class Organization implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
    /**
     * name
     */
    @Excel(name = "name", width = 15)
    @ApiModelProperty(value = "name")
    private String name;
    /**
     * description
     */
    @Excel(name = "description", width = 15)
    @ApiModelProperty(value = "description")
    private String description;
    /**
     * leaderId
     */
//    @Excel(name = "leaderId", width = 15)
    @ApiModelProperty(value = "leaderId")
    private String leaderId;
    /**
     * 协会会长名字
     */
    @Excel(name = "协会会长", width = 15)
    @ApiModelProperty(value = "leaderId")
    @TableField(exist = false)
    private String leader;
    /**
     * createTime
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "createTime")
    private Date createTime;
    /**
     * updateTime
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "updateTime")
    private Date updateTime;
    /**
     * 状态：0-禁用，1-启用
     */
    @Excel(name = "状态", width = 15, dicCode = "org_status")
    @Dict(dicCode = "org_status")
    @ApiModelProperty(value = "状态")
    private Integer status;

    /**类型*/
    @Excel(name = "类型", width = 15, dicCode = "org_type")
    @Dict(dicCode = "org_type")
    @ApiModelProperty(value = "类型")
    private String type;

    /**
     * logo
     */
    @Excel(name = "logo", width = 15)
    @ApiModelProperty(value = "logo")
    @TableField(exist = false)
    private String logo;
    @TableField(exist = false)
    private int members;
}
