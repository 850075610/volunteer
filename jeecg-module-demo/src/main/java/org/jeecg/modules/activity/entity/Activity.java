package org.jeecg.modules.activity.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonFormat;
import org.quartz.SimpleTrigger;
import org.springframework.format.annotation.DateTimeFormat;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.jeecg.common.aspect.annotation.Dict;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

/**
 * @Description: 活动表
 * @Author: jeecg-boot
 * @Date: 2025-03-12
 * @Version: V1.0
 */
@Data
@TableName("activity")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "activity对象", description = "活动表")
public class Activity implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private String id;
    /**
     * 活动名称
     */
    @Excel(name = "活动名称", width = 15)
    @ApiModelProperty(value = "活动名称")
    private String title;
    /**
     * 描述
     */
    @Excel(name = "描述", width = 15)
    @ApiModelProperty(value = "描述")
    private String description;
    /**
     * 俱乐部Id
     */
    @Excel(name = "俱乐部Id", width = 15)
    @ApiModelProperty(value = "俱乐部Id")
    private String organizationId;

    @TableField(exist = false)
    private String organization;
    /**
     * 类型
     */
    @Excel(name = "类型", width = 15, dicCode = "activity_type")
    @Dict(dicCode = "activity_type")
    @ApiModelProperty(value = "类型")
    private String type;
    /**
     * 开始时间
     */
    @Excel(name = "开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间")
    private Date startTime;
    /**
     * 结束时间
     */
    @Excel(name = "结束时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "结束时间")
    private Date endTime;
    /**
     * 地点
     */
    @Excel(name = "地点", width = 15)
    @ApiModelProperty(value = "地点")
    private String location;
    /**
     * 最大参与人数
     */
    @Excel(name = "最大参与人数", width = 15)
    @ApiModelProperty(value = "最大参与人数")
    private Integer maxParticipants;
    /**
     * 现有参与人数
     */
    @Excel(name = "现有参与人数", width = 15)
    @ApiModelProperty(value = "现有参与人数")
    private Integer currentParticipants;
    /**
     * 创建时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "创建时间")
    private Date createTime;
    /**
     * 更新时间
     */
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "更新时间")
    private Date updateTime;
    /**
     * 状态：0-待审核，1-已通过，2-已拒绝，3-已结束，4-报名中，5-进行中
     */
    @Excel(name = "状态：0-待审核，1-已通过，2-已拒绝，3-已结束，4-报名中，5-进行中", width = 15, dicCode = "activity_status")
    @Dict(dicCode = "activity_status")
    @ApiModelProperty(value = "状态：0-待审核，1-已通过，2-已拒绝，3-已结束，4-报名中，5-进行中")
    private Integer status;
    /**
     * 积分
     */
    @Excel(name = "积分", width = 15)
    @ApiModelProperty(value = "积分")
    private Integer points;

    /**
     * 图片
     */
    @Excel(name = "图片", width = 15)
    @ApiModelProperty(value = "图片")
    private String pic;
}
