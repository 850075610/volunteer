-- 活动表
CREATE TABLE `volunteer_activity` (
  `id` varchar(32) NOT NULL COMMENT '主键',
  `activity_name` varchar(100) NOT NULL COMMENT '活动名称',
  `description` text COMMENT '活动描述',
  `location` varchar(200) NOT NULL COMMENT '活动地点',
  `start_time` datetime NOT NULL COMMENT '开始时间',
  `end_time` datetime NOT NULL COMMENT '结束时间',
  `status` varchar(20) NOT NULL COMMENT '活动状态',
  `points` int(11) DEFAULT '0' COMMENT '活动积分',
  `service_hours` decimal(10,1) DEFAULT '0.0' COMMENT '服务时长',
  `participant_count` int(11) DEFAULT '0' COMMENT '参与人数',
  `max_participants` int(11) DEFAULT '0' COMMENT '最大人数',
  `create_by` varchar(32) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(32) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_start_time` (`start_time`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿活动';

-- 活动参与者表
CREATE TABLE `volunteer_activity_participant` (
  `id` varchar(32) NOT NULL COMMENT '主键',
  `activity_id` varchar(32) NOT NULL COMMENT '活动ID',
  `user_id` varchar(32) NOT NULL COMMENT '用户ID',
  `signup_time` datetime NOT NULL COMMENT '报名时间',
  `checkin_time` datetime DEFAULT NULL COMMENT '签到时间',
  `status` varchar(20) NOT NULL COMMENT '状态',
  `rating` int(11) DEFAULT NULL COMMENT '评分',
  `comment` text COMMENT '评价',
  `evaluated` tinyint(1) DEFAULT '0' COMMENT '是否已评价',
  `create_by` varchar(32) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(32) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_activity_user` (`activity_id`,`user_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动参与者';

-- 志愿者统计表
CREATE TABLE `volunteer_stats` (
  `id` varchar(32) NOT NULL COMMENT '主键',
  `user_id` varchar(32) NOT NULL COMMENT '用户ID',
  `completed_activities` int(11) DEFAULT '0' COMMENT '已完成活动数',
  `total_hours` decimal(10,1) DEFAULT '0.0' COMMENT '总服务时长',
  `joined_clubs` int(11) DEFAULT '0' COMMENT '已加入社团数',
  `total_points` int(11) DEFAULT '0' COMMENT '总积分',
  `target_hours` decimal(10,1) DEFAULT '50.0' COMMENT '目标服务时长',
  `target_points` int(11) DEFAULT '200' COMMENT '目标积分',
  `create_by` varchar(32) DEFAULT NULL COMMENT '创建人',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `update_by` varchar(32) DEFAULT NULL COMMENT '更新人',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿者统计'; 