package org.jeecg.modules.forum.service.impl;

import org.jeecg.modules.forum.entity.ForumPost;
import org.jeecg.modules.forum.mapper.ForumPostMapper;
import org.jeecg.modules.forum.service.IForumPostService;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.mapper.SysUserMapper;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Description: 论坛发帖管理
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Service
public class ForumPostServiceImpl extends ServiceImpl<ForumPostMapper, ForumPost> implements IForumPostService {

    @Resource
    private SysUserMapper userMapper;

    /**
     * @param records
     * @return
     */
    @Override
    public List<ForumPost> updateFields(List<ForumPost> records) {
        List<SysUser> sysUsers = userMapper.selectList(null);
        Map<String, String> userId2NameMap = sysUsers.stream().collect(Collectors.toMap(SysUser::getId, SysUser::getRealname));
        for (ForumPost record : records) {
            record.setAuthor(userId2NameMap.getOrDefault(record.getAuthorId(), "未知作者"));
        }
        return records;
    }
}
