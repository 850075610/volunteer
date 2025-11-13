package org.jeecg.modules.volunteer.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.jeecg.modules.volunteer.entity.VolunteerRecord;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;

public interface VolunteerRecordMapper extends BaseMapper<VolunteerRecord> {
    
    @Select("SELECT SUM(hours) FROM volunteer_record")
    Double selectTotalHours();
    
    @Select("SELECT COUNT(DISTINCT id) FROM volunteer")
    Integer selectVolunteerCount();
    
    @Select("SELECT u.username as name, u.avatar, COUNT(r.id) as activityCount, " +
            "SUM(r.hours) as hours FROM volunteer_record r " +
            "LEFT JOIN sys_user u ON r.user_id = u.id " +
            "GROUP BY r.user_id ORDER BY hours DESC LIMIT 3")
    List<Map<String, Object>> selectTopVolunteers();
}