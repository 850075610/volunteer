package org.jeecg.modules.forum.service;

import org.jeecg.modules.forum.entity.ForumPost;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @Description: 论坛发帖管理
 * @Author: jeecg-boot
 * @Date:   2025-03-08
 * @Version: V1.0
 */
public interface IForumPostService extends IService<ForumPost> {

    List<ForumPost> updateFields(List<ForumPost> records);
}
