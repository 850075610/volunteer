package org.jeecg.modules.volunteer.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("volunteer_record")
public class VolunteerRecord {
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    private String userId;
    private String activityId;
    private Double hours;
    private Date joinTime;
}