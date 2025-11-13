package org.jeecg.modules.activity.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import org.jeecgframework.poi.excel.annotation.Excel;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * @Description: 活动参与者
 */
@Data
@TableName("activity_participant")
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@ApiModel(value = "activity_participant对象", description = "活动参与者")
public class ActivityParticipant implements Serializable {

    @ApiModelProperty(value = "ID")
    private String id;

    @ApiModelProperty(value = "活动ID")
    private String activityId;

    /**
     * 描述
     */
    @Excel(name = "描述", width = 15)
    @ApiModelProperty(value = "描述")
    @TableField(exist = false)
    private String description;

    @ApiModelProperty(value = "用户ID")
    private String userId;

    @ApiModelProperty(value = "志愿者ID")
    private String volunteerId;

    @Excel(name = "报名时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "报名时间")
    private Date signUpTime;

    @Excel(name = "签到时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "签到时间")
    private Date checkInTime;

    /**
     * 开始时间
     */
    @Excel(name = "开始时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "开始时间")
    @TableField(exist = false)
    private Date startTime;
    /**
     * 结束时间
     */
    @Excel(name = "结束时间", width = 15, format = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd HH:mm:ss")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @ApiModelProperty(value = "结束时间")
    @TableField(exist = false)
    private Date endTime;

    /**
     * 状态：0-已报名/待参加，1-已签到，2-已完成，3-已取消，4-已申请, 5-进行中
     */
    @Excel(name = "状态", width = 15)
    @ApiModelProperty(value = "状态")
    private String status;

    @Excel(name = "评分", width = 15)
    @ApiModelProperty(value = "评分")
    private Integer rating;

    @Excel(name = "评价", width = 30)
    @ApiModelProperty(value = "评价")
    private String comment;

    @Excel(name = "是否已评价", width = 15)
    @ApiModelProperty(value = "是否已评价")
    private Boolean evaluated;

    @Excel(name = "积分", width = 15)
    @ApiModelProperty(value = "积分")
    private Integer points;

    @Excel(name = "服务时长", width = 15)
    @ApiModelProperty(value = "服务时长")
    private Double serviceHours;

    @TableField(exist = false)
    @ApiModelProperty(value = "活动名称")
    private String activity;

    @TableField(exist = false)
    @ApiModelProperty(value = "用户名称")
    private String user;

    @TableField(exist = false)
    @ApiModelProperty(value = "志愿者名称")
    private String volunteer;
    @TableField(exist = false)
    private String location;
}
