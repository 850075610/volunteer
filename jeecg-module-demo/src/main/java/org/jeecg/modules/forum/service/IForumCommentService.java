package org.jeecg.modules.forum.service;

import org.jeecg.modules.forum.entity.ForumComment;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @Description: 论坛评论管理
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
public interface IForumCommentService extends IService<ForumComment> {

    List<Map<String, Object>> getCommentsByPostId(String postId);
}
