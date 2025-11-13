package org.jeecg.modules.club.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("club_activity")
public class ClubActivity {

    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    private String clubId;

    private String activityName;

    private String location;

    private Date activityTime;

    private String description;

    private Date createTime;
}