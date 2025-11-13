package org.jeecg.modules.checkin.entity;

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
 * @Description: 签到表
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Data
@TableName("check_in")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value = "check_in对象", description = "签到表")
public class CheckIn implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Integer id;
    /**
     * 活动Id
     */
    @Excel(name = "活动Id", width = 15)
    @ApiModelProperty(value = "活动Id")
    private String activityId;
    @TableField(exist = false)
    private String activity;
    /**
     * 签到时间
     */
    @Excel(name = "签到时间", width = 15, format = "yyyy-MM-dd")
    @JsonFormat(timezone = "GMT+8", pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    @ApiModelProperty(value = "签到时间")
    private Date checkTime;
    /**
     * 纬度
     */
    @Excel(name = "纬度", width = 15)
    @ApiModelProperty(value = "纬度")
    private Double latitude;
    /**
     * 地点
     */
    @Excel(name = "地点", width = 15)
    @ApiModelProperty(value = "地点")
    private String location;
    /**
     * 精度
     */
    @Excel(name = "精度", width = 15)
    @ApiModelProperty(value = "精度")
    private Double longitude;
    /**
     * 备注
     */
    @Excel(name = "备注", width = 15)
    @ApiModelProperty(value = "备注")
    private String remark;
    /**
     * 类型
     */
    @Excel(name = "类型", width = 15)
    @ApiModelProperty(value = "类型")
    private Integer type;
    /**
     * 志愿者Id
     */
    @Excel(name = "志愿者Id", width = 15)
    @ApiModelProperty(value = "志愿者Id")
    private String volunteerId;
    @TableField(exist = false)
    private String volunteer;
}
