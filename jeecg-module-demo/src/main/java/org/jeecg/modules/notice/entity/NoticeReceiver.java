package org.jeecg.modules.notice.entity;

import java.io.Serializable;
import java.io.UnsupportedEncodingException;
import java.util.Date;
import java.math.BigDecimal;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.annotation.TableLogic;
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
 * @Description: 通知接收表
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
@Data
@TableName("notice_receiver")
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="notice_receiver对象", description="通知接收表")
public class NoticeReceiver implements Serializable {
    private static final long serialVersionUID = 1L;

	/**id*/
	@TableId(type = IdType.ASSIGN_ID)
    @ApiModelProperty(value = "id")
    private Integer id;
	/**通知ID*/
	@Excel(name = "通知ID", width = 15)
    @ApiModelProperty(value = "通知ID")
    private String noticeId;
	/**接收者ID*/
	@Excel(name = "接收者ID", width = 15)
    @ApiModelProperty(value = "接收者ID")
    private String receiverId;
	/**是否已读：0-未读 1-已读*/
	@Excel(name = "是否已读：0-未读 1-已读", width = 15)
    @ApiModelProperty(value = "是否已读：0-未读 1-已读")
    private Integer isRead;
	/**阅读时间*/
	@Excel(name = "阅读时间", width = 15, format = "yyyy-MM-dd")
	@JsonFormat(timezone = "GMT+8",pattern = "yyyy-MM-dd")
    @DateTimeFormat(pattern="yyyy-MM-dd")
    @ApiModelProperty(value = "阅读时间")
    private Date readTime;
}
