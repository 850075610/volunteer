package org.jeecg.modules.club.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.club.entity.Club;
import org.jeecg.modules.club.entity.ClubMember;
import org.jeecg.modules.orgMember.entity.OrganizationMember;

import java.util.List;

public interface IClubService extends IService<Club> {
    List<OrganizationMember> getMyJoinedClubs();
    List<ClubMember> getMyApplies();
    void applyJoin(ClubMember clubMember);
    void approveMember(String memberId, String status);
}