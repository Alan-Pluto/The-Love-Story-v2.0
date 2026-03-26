-- 用途：Love Story 2.0 Java 版纯净初始化脚本（仅保留必要基础数据，表结构与 AllData 保持一致）

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

CREATE DATABASE IF NOT EXISTS `lovestory` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `lovestory`;

SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `admin_security_alert_config`;
DROP TABLE IF EXISTS `admin_smtp_config`;
DROP TABLE IF EXISTS `security_event`;
DROP TABLE IF EXISTS `config`;
DROP TABLE IF EXISTS `lovelist`;
DROP TABLE IF EXISTS `loveImg`;
DROP TABLE IF EXISTS `users`;
DROP TABLE IF EXISTS `leavSet`;
DROP TABLE IF EXISTS `leaving`;
DROP TABLE IF EXISTS `article`;
SET FOREIGN_KEY_CHECKS = 1;

-- --------------------------------------------------------
-- 表的结构 `article`
-- --------------------------------------------------------
CREATE TABLE `article` (
  `id` int(11) NOT NULL,
  `articletext` longtext NOT NULL,
  `articlebg` varchar(255) NOT NULL DEFAULT '' COMMENT '文章卡片背景图',
  `articletime` varchar(100) NOT NULL,
  `articletitle` varchar(100) NOT NULL,
  `articlename` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 表的结构 `leaving`
-- --------------------------------------------------------
CREATE TABLE `leaving` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL COMMENT '用户名字',
  `QQ` varchar(100) NOT NULL COMMENT 'QQ号码',
  `text` text NOT NULL COMMENT '留言内容',
  `time` varchar(200) NOT NULL,
  `ip` varchar(30) NOT NULL COMMENT 'ip记录',
  `city` varchar(100) NOT NULL COMMENT '省/城市'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 表的结构 `leavSet`
-- --------------------------------------------------------
CREATE TABLE `leavSet` (
  `id` int(11) NOT NULL,
  `jiequ` varchar(10) NOT NULL COMMENT '截取长度',
  `lanjie` varchar(500) NOT NULL COMMENT '违禁符号',
  `lanjiezf` varchar(500) NOT NULL COMMENT '违禁词'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `leavSet` (`id`, `jiequ`, `lanjie`, `lanjiezf`) VALUES
(1, '100', '<>`$^|{}[]', '操,垃圾,傻逼,妈的,滚,废物,脑残,弱智,白痴,恶心,去死,混蛋,畜生,骗钱,诈骗,刷单,黄牛,约炮,招嫖,毒品,赌博');

-- --------------------------------------------------------
-- 表的结构 `users`
-- --------------------------------------------------------
CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(100) NOT NULL COMMENT '登录用户名',
  `password` varchar(100) NOT NULL COMMENT '登录密码（兼容MD5/BCrypt）',
  `email` varchar(120) DEFAULT NULL COMMENT '用户邮箱',
  `is_admin` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否管理员',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `users` (`id`, `username`, `password`, `email`, `is_admin`, `created_at`, `updated_at`) VALUES
(1, 'admin', '6f87ada9b67a092b27bcaf094c31aa41', NULL, 1, '2024-11-08 00:00:00', '2024-11-08 00:00:00');

-- --------------------------------------------------------
-- 表的结构 `admin_security_alert_config`
-- --------------------------------------------------------
CREATE TABLE `admin_security_alert_config` (
  `id` bigint NOT NULL,
  `admin_user_id` int(11) NOT NULL COMMENT '管理员用户ID',
  `alert_enabled` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否开启邮件提醒',
  `min_risk_level` varchar(20) NOT NULL DEFAULT 'HIGH' COMMENT '最低提醒风险等级(MEDIUM/HIGH/CRITICAL)',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 表的结构 `admin_smtp_config`
-- --------------------------------------------------------
CREATE TABLE `admin_smtp_config` (
  `id` bigint NOT NULL,
  `admin_user_id` int(11) NOT NULL COMMENT '管理员用户ID',
  `admin_email` varchar(120) NOT NULL COMMENT '管理员邮箱',
  `smtp_host` varchar(120) NOT NULL COMMENT 'SMTP主机',
  `smtp_port` int(11) NOT NULL COMMENT 'SMTP端口',
  `smtp_username` varchar(160) NOT NULL COMMENT 'SMTP用户名',
  `smtp_password` varchar(255) NOT NULL COMMENT 'SMTP密码/令牌',
  `smtp_ssl_enable` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用SSL',
  `smtp_starttls_enable` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否启用STARTTLS',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 表的结构 `loveImg`
-- --------------------------------------------------------
CREATE TABLE `loveImg` (
  `id` int(11) NOT NULL,
  `imgDatd` varchar(100) NOT NULL COMMENT '日期',
  `imgText` varchar(200) NOT NULL COMMENT '描述',
  `imgUrl` varchar(255) NOT NULL COMMENT '外链'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 表的结构 `lovelist`
-- --------------------------------------------------------
CREATE TABLE `lovelist` (
  `id` int(11) NOT NULL,
  `icon` int(1) NOT NULL COMMENT '是否完成',
  `eventname` varchar(255) NOT NULL COMMENT '事件内容',
  `imgurl` varchar(300) NOT NULL COMMENT '图片地址'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 表的结构 `config`
-- --------------------------------------------------------
CREATE TABLE `config` (
  `id` int(11) NOT NULL,
  `boy` varchar(20) NOT NULL COMMENT '男生昵称',
  `girl` varchar(20) NOT NULL COMMENT '女生昵称',
  `title` varchar(60) NOT NULL COMMENT '网站标题',
  `logo` varchar(60) NOT NULL COMMENT '网站logo',
  `writing` varchar(100) NOT NULL COMMENT '网站文案',
  `boyimg` varchar(30) NOT NULL COMMENT '男生QQ',
  `girlimg` varchar(30) NOT NULL COMMENT '女生QQ',
  `startTime` varchar(100) NOT NULL COMMENT '开始时间',
  `icp` varchar(80) NOT NULL COMMENT '网站备案号',
  `Copyright` varchar(150) NOT NULL COMMENT '网站版权',
  `card1` varchar(100) NOT NULL,
  `card2` varchar(100) NOT NULL,
  `card3` varchar(100) NOT NULL,
  `card4` varchar(100) NOT NULL,
  `card5` varchar(100) NOT NULL,
  `deci1` varchar(100) NOT NULL,
  `deci2` varchar(100) NOT NULL,
  `deci3` varchar(100) NOT NULL,
  `deci4` varchar(100) NOT NULL,
  `deci5` varchar(100) NOT NULL,
  `bgimg` varchar(255) NOT NULL COMMENT '首页背景图片地址'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

INSERT INTO `config` (`id`, `boy`, `girl`, `title`, `logo`, `writing`, `boyimg`, `girlimg`, `startTime`, `icp`, `Copyright`, `card1`, `card2`, `card3`, `card4`, `card5`, `deci1`, `deci2`, `deci3`, `deci4`, `deci5`, `bgimg`) VALUES
(1, 'Boy', 'Girl', 'Love Story v2.0', 'Love Story v2.0', '我们的故事', '647159607', '917640289', '2022-06-05T00:07', '', 'Copyright © 2026 Love Story All Rights Reserved.', '记事', '留言板', 'AI助手', 'Love Photo', 'Love List', '记录我们的点滴', '写下彼此的想念', '我们之间的羁绊', '恋爱相册 记录最美瞬间', '恋爱列表 你我之间的约定', 'Style/img/Cover.webp');

-- --------------------------------------------------------
-- 表的结构 `security_event`
-- --------------------------------------------------------
CREATE TABLE `security_event` (
  `id` bigint NOT NULL,
  `event_type` varchar(64) NOT NULL COMMENT '事件类型',
  `risk_level` varchar(20) NOT NULL COMMENT '风险等级',
  `source` varchar(64) NOT NULL COMMENT '检测来源',
  `request_method` varchar(16) DEFAULT NULL COMMENT '请求方法',
  `request_uri` varchar(500) DEFAULT NULL COMMENT '请求路径',
  `client_ip` varchar(64) DEFAULT NULL COMMENT '客户端IP',
  `qq` varchar(32) DEFAULT NULL COMMENT 'QQ号',
  `content` text COMMENT '触发内容摘要',
  `detail` varchar(1000) DEFAULT NULL COMMENT '事件详情',
  `user_agent` varchar(500) DEFAULT NULL COMMENT '用户代理',
  `event_time` datetime NOT NULL COMMENT '事件时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- 索引
-- --------------------------------------------------------
ALTER TABLE `article`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_article_time` (`articletime`),
  ADD KEY `idx_article_title` (`articletitle`);

ALTER TABLE `leaving`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_leaving_time` (`time`),
  ADD KEY `idx_leaving_qq` (`QQ`),
  ADD KEY `idx_leaving_ip` (`ip`);

ALTER TABLE `leavSet`
  ADD PRIMARY KEY (`id`);

ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_users_username` (`username`),
  ADD UNIQUE KEY `uk_users_email` (`email`),
  ADD KEY `idx_users_is_admin` (`is_admin`);

ALTER TABLE `admin_smtp_config`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_admin_smtp_admin_user` (`admin_user_id`),
  ADD KEY `idx_admin_smtp_email` (`admin_email`);

ALTER TABLE `admin_security_alert_config`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_security_alert_admin_user` (`admin_user_id`),
  ADD KEY `idx_security_alert_enabled` (`alert_enabled`),
  ADD KEY `idx_security_alert_risk` (`min_risk_level`);

ALTER TABLE `loveImg`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_loveimg_date` (`imgDatd`);

ALTER TABLE `lovelist`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_lovelist_icon` (`icon`);

ALTER TABLE `config`
  ADD PRIMARY KEY (`id`);

ALTER TABLE `security_event`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_security_event_time` (`event_time`),
  ADD KEY `idx_security_event_risk` (`risk_level`),
  ADD KEY `idx_security_event_type` (`event_type`),
  ADD KEY `idx_security_event_ip` (`client_ip`);

-- --------------------------------------------------------
-- AUTO_INCREMENT
-- --------------------------------------------------------
ALTER TABLE `article`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `leaving`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `leavSet`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

ALTER TABLE `admin_smtp_config`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

ALTER TABLE `admin_security_alert_config`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

ALTER TABLE `loveImg`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `lovelist`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT;

ALTER TABLE `config`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

ALTER TABLE `security_event`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
