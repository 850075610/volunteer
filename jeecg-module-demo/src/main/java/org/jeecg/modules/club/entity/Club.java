package org.jeecg.modules.club.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import org.jeecgframework.poi.excel.annotation.Excel;
import java.io.Serializable;
import java.util.Date;

@Data
@TableName("club")
public class Club implements Serializable {
    
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    
    @Excel(name = "社团名称", width = 15)
    private String clubName;
    
    @Excel(name = "创建时间", width = 20, format = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
    
    @Excel(name = "社团简介", width = 30)
    private String description;
    
    private String adminId; // 会长ID
}