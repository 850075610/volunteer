package org.jeecg.modules.club.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

@Data
@TableName("club_member")
public class ClubMember {
    
    @TableId(type = IdType.ASSIGN_ID)
    private String id;
    
    private String clubId;
    
    private String userId;
    
    private String role; // ADMIN-管理员, MEMBER-普通成员
    
    private Date joinTime;
    
    private String status; // PENDING-待审核, APPROVED-已通过, REJECTED-已拒绝
    
    private String applyReason;
}