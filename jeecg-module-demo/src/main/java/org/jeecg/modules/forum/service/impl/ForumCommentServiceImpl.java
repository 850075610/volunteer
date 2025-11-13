package org.jeecg.modules.forum.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.jeecg.modules.forum.entity.ForumComment;
import org.jeecg.modules.forum.mapper.ForumCommentMapper;
import org.jeecg.modules.forum.service.IForumCommentService;
import org.jeecg.modules.system.entity.SysUser;
import org.jeecg.modules.system.mapper.SysUserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @Description: 论坛评论管理
 * @Author: jeecg-boot
 * @Date: 2025-03-08
 * @Version: V1.0
 */
@Service
public class ForumCommentServiceImpl extends ServiceImpl<ForumCommentMapper, ForumComment> implements IForumCommentService {
    @Autowired
    private SysUserMapper userMapper;

    /**
     * @param postId
     * @return
     */
    @Override
    public List<Map<String, Object>> getCommentsByPostId(String postId) {
        // 获取主评论
        QueryWrapper<ForumComment> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("post_id", postId)
                .isNull("parent_id")
                .orderByDesc("create_time");

        List<ForumComment> mainComments = this.list(queryWrapper);
        List<Map<String, Object>> result = new ArrayList<>();

        List<SysUser> users = userMapper.selectList(null);
        Map<String, SysUser> id2UserMap = users.stream()
                .collect(Collectors.toMap(SysUser::getId, Function.identity()));
        for (ForumComment comment : mainComments) {
            Map<String, Object> commentMap = new HashMap<>();
            // 设置评论基本信息
            commentMap.put("id", comment.getId());
            commentMap.put("content", comment.getContent());
            commentMap.put("createTime", comment.getCreateTime());

            // 获取评论用户信息
            SysUser user = id2UserMap.get(comment.getAuthorId());


            if (user != null) {
                commentMap.put("userName", user.getRealname());
                commentMap.put("userAvatar", user.getAvatar());
            }

            // 获取回复评论
            QueryWrapper<ForumComment> replyWrapper = new QueryWrapper<>();
            replyWrapper.eq("parent_id", comment.getId())
                    .orderByAsc("create_time");
            List<ForumComment> replies = this.list(replyWrapper);

            List<Map<String, Object>> replyList = new ArrayList<>();
            for (ForumComment reply : replies) {
                Map<String, Object> replyMap = new HashMap<>();
                replyMap.put("id", reply.getId());
                replyMap.put("content", reply.getContent());
                replyMap.put("createTime", reply.getCreateTime());

                // 获取回复用户信息
                SysUser replyUser = id2UserMap.get(reply.getAuthorId());
                if (replyUser != null) {
                    replyMap.put("userName", replyUser.getRealname());
                    replyMap.put("userAvatar", replyUser.getAvatar());
                }

                replyList.add(replyMap);
            }

            commentMap.put("replies", replyList);
            result.add(commentMap);
        }
        return result;
    }
}
