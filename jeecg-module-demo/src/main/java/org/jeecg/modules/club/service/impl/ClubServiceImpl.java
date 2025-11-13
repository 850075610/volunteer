package org.jeecg.modules.club.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.shiro.SecurityUtils;
import org.jeecg.common.system.vo.LoginUser;
import org.jeecg.modules.club.entity.Club;
import org.jeecg.modules.club.entity.ClubMember;
import org.jeecg.modules.club.mapper.ClubMapper;
import org.jeecg.modules.club.mapper.ClubMemberMapper;
import org.jeecg.modules.club.service.IClubService;
import org.jeecg.modules.orgMember.entity.OrganizationMember;
import org.jeecg.modules.orgMember.mapper.OrganizationMemberMapper;
import org.jeecg.modules.organization.entity.Organization;
import org.jeecg.modules.organization.mapper.OrganizationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ClubServiceImpl extends ServiceImpl<ClubMapper, Club> implements IClubService {

    @Autowired
    private ClubMemberMapper memberMapper;

    @Autowired
    private OrganizationMemberMapper organizationMemberMapper;
    @Autowired
    private OrganizationMapper organizationMapper;

    @Override
    public List<OrganizationMember> getMyJoinedClubs() {
        String userId = getUserId();
        QueryWrapper<OrganizationMember> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .eq("status", 1);
        List<OrganizationMember> organizationMembers = organizationMemberMapper.selectList(queryWrapper);
        List<Organization> organizations = organizationMapper.selectList(null);
        Map<String, String> id2NameMap = organizations.stream().collect(Collectors.toMap(Organization::getId, Organization::getName));
        Map<String, String> id2LeaderIdMap = organizations.stream().collect(Collectors.toMap(Organization::getId, Organization::getLeaderId));
        for (OrganizationMember member : organizationMembers) {
            String organizationId = member.getOrganizationId();
            member.setOrganization(id2NameMap.getOrDefault(organizationId, "未知社团"));
            if (userId.equals(id2LeaderIdMap.get(organizationId))) {
                member.setRole("协会会长");
            } else member.setRole("普通会员/志愿者");
        }
        return organizationMembers;
    }

    private static String getUserId() {
        LoginUser user = (LoginUser) SecurityUtils.getSubject().getPrincipal();
        return user.getId();
    }

    @Override
    public List<ClubMember> getMyApplies() {
        String userId = getUserId();
        QueryWrapper<ClubMember> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                .in("status", "PENDING", "REJECTED");
        return memberMapper.selectList(queryWrapper);
    }

    @Override
    @Transactional
    public void applyJoin(ClubMember clubMember) {
        clubMember.setUserId(getUserId());
        clubMember.setStatus("PENDING");
        clubMember.setJoinTime(new Date());
        clubMember.setRole("MEMBER");
        memberMapper.insert(clubMember);
    }

    @Override
    @Transactional
    public void approveMember(String memberId, String status) {
        ClubMember member = memberMapper.selectById(memberId);
        if (member != null) {
            member.setStatus(status);
            memberMapper.updateById(member);
        }
    }
}