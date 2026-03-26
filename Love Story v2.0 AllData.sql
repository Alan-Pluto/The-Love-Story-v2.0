-- 用途：Love Story 2.0 Java 版初始化脚本（保留原始示例数据，优化存储引擎与字符集）

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- 数据库： `Love Story v2.0`
--

CREATE DATABASE IF NOT EXISTS `lovestory` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `lovestory`;

SET NAMES utf8mb4;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS `admin_security_alert_config`;
DROP TABLE IF EXISTS `admin_smtp_config`;
DROP TABLE IF EXISTS `ai_personality_profile`;
DROP TABLE IF EXISTS `ai_simulator_scene`;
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

--
-- 表的结构 `article`
--

CREATE TABLE `article` (
  `id` int(11) NOT NULL,
  `articletext` longtext NOT NULL,
  `articlebg` varchar(255) NOT NULL DEFAULT '' COMMENT '文章卡片背景图',
  `articletime` varchar(100) NOT NULL,
  `articletitle` varchar(100) NOT NULL,
  `articlename` varchar(20) NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- 转存表中的数据 `article`
--

INSERT INTO `article` (`id`, `articletext`, `articlebg`, `articletime`, `articletitle`, `articlename`) VALUES
(1, '<quote>引用内容样式</quote>\n\n<hr>\n\n\n<h1>H1文字大小演示</h1>\n\n<hr>\n\n\n<h2>H2文字大小演示</h2>\n\n<hr>\n\n\n<h3>H3文字大小演示</h3>\n\n<hr>\n\n\n<h4>H4文字大小演示</h4>\n\n<hr>\n\n\n<h5>H5文字大小演示</h5>\n\n<hr>\n\n\n<h6>H6文字大小演示</h6>\n\n<hr>\n\n\n<b>加粗字体</b>\n<s>删除线字体</s>\n<i>斜体</i>\n<code>强调内容</code>\n\n<center>文本居中</center>\n\n\n<!--分割线-->\n<hr>\n<quote>插入图片</quote>\n<img alt=\"\" src=\"https://lovey.kikiw.cn/Style/img/Cover.webp\">\n<!--分割线-->\n<hr>\n<quote>插入视频</quote>\n\n<video src=\"https://classpic.kikiw.cn/video/fengjing.mp4\" controls></video>\n<!--分割线-->\n<hr>', 'Style/img/Cover.webp', '2026-08-08', 'Love Story v2.0文章语法', 'Test');

-- --------------------------------------------------------
-- 表的结构 `leaving`
--

CREATE TABLE `leaving` (
  `id` int(11) NOT NULL,
  `name` varchar(100) NOT NULL COMMENT '用户名字',
  `QQ` varchar(100) NOT NULL COMMENT 'QQ号码',
  `text` text NOT NULL COMMENT '留言内容',
  `time` varchar(200) NOT NULL,
  `ip` varchar(30) NOT NULL COMMENT 'ip记录',
  `city` varchar(100) NOT NULL COMMENT '省/城市'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- 转存表中的数据 `leaving`
--

INSERT INTO `leaving` (`id`, `name`, `QQ`, `text`, `time`, `ip`, `city`) VALUES
(1, 'Ki.', '3439780232', '留言测试', '2026-03-06 14:35:17', '112.97.203.248', '广东省');

-- --------------------------------------------------------

--
-- 表的结构 `leavSet`
--

CREATE TABLE `leavSet` (
  `id` int(11) NOT NULL,
  `jiequ` varchar(10) NOT NULL COMMENT '截取长度',
  `lanjie` varchar(500) NOT NULL COMMENT '违禁符号',
  `lanjiezf` varchar(500) NOT NULL COMMENT '违禁词'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- 转存表中的数据 `leavSet`
--

INSERT INTO `leavSet` (`id`, `jiequ`, `lanjie`, `lanjiezf`) VALUES
(1, '100', '<>`$^|{}[]', '操,垃圾,傻逼,妈的,草你妈,滚,废物,脑残,弱智,白痴,恶心,去死,混蛋,畜生,骗钱,诈骗,刷单,黄牛,约炮,招嫖,毒品,赌博');

-- --------------------------------------------------------

--
-- 表的结构 `users`
--

CREATE TABLE `users` (
  `id` int(11) NOT NULL,
  `username` varchar(100) NOT NULL COMMENT '登录用户名',
  `password` varchar(100) NOT NULL COMMENT '登录密码（兼容MD5/BCrypt）',
  `email` varchar(120) DEFAULT NULL COMMENT '用户邮箱',
  `is_admin` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否管理员',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- 转存表中的数据 `users`
-- 默认管理员账号密码 loveww

INSERT INTO `users` (`id`, `username`, `password`, `email`, `is_admin`, `created_at`, `updated_at`) VALUES
(1, 'admin', '6f87ada9b67a092b27bcaf094c31aa41', NULL, 1, '2024-11-08 00:00:00', '2024-11-08 00:00:00');

-- --------------------------------------------------------

--
-- 表的结构 `admin_security_alert_config`
--

CREATE TABLE `admin_security_alert_config` (
  `id` bigint NOT NULL,
  `admin_user_id` int(11) NOT NULL COMMENT '管理员用户ID',
  `alert_enabled` tinyint(1) NOT NULL DEFAULT '0' COMMENT '是否开启邮件提醒',
  `min_risk_level` varchar(20) NOT NULL DEFAULT 'HIGH' COMMENT '最低提醒风险等级(MEDIUM/HIGH/CRITICAL)',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------

--
-- 表的结构 `admin_smtp_config`
--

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

--
-- 表的结构 `loveImg`
--

CREATE TABLE `loveImg` (
  `id` int(11) NOT NULL,
  `imgDatd` varchar(100) NOT NULL COMMENT '日期',
  `imgText` varchar(200) NOT NULL COMMENT '描述',
  `imgUrl` varchar(255) NOT NULL COMMENT '外链'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- 转存表中的数据 `loveImg`
--

INSERT INTO `loveImg` (`id`, `imgDatd`, `imgText`, `imgUrl`) VALUES
(1, '2024-11-08', '夏至末至 我最喜欢听的追光者~', 'https://i.mij.rip/2024/11/06/4ccd1ebf620d99ead9b881270eef09fe.webp'),
(2, '2024-11-08', '太可爱啦 好像是叫“团团”来着~', 'https://i.mij.rip/2024/11/06/5f26be4a4f3f40ac7e754e9cbcf05005.webp'),
(3, '2024-11-08', '最近不错的一部港片 很好看', 'https://i.mij.rip/2024/11/06/8e5ddbc590fa7a1c32ef05faf58617e4.webp'),
(4, '2024-11-08', '入手了一辆公路车 骑了30公里 现在屁股发麻...', 'https://i.mij.rip/2024/11/06/eaf38a4ff44c4b01d3d4162d6df8adca.webp'),
(5, '2024-11-08', '咕噜这清澈愚蠢的眼神', 'https://i.mij.rip/2024/11/06/e4fb1f801ac5a9ea3972f0fcc2a8dd2f.webp'),
(6, '2024-11-08', '咕噜看起来还是有些颜值的呀', 'https://i.mij.rip/2024/11/06/8414967b9df32aa18daa1ee4f7aa279b.webp'),
(7, '2024-11-08', '入手的公路车已经不想骑了 来了东莞长安这边', 'https://i.mij.rip/2024/11/07/db5b6fb76f036086a7c3604eea43ed4f.webp'),
(8, '2024-11-08', '下班回来的路上和小丽看到晚霞了', 'https://i.mij.rip/2024/11/07/0ee5d10be62700895febedbe7e69969e.jpeg');

-- --------------------------------------------------------

--
-- 表的结构 `lovelist`
--

CREATE TABLE `lovelist` (
  `id` int(11) NOT NULL,
  `icon` int(1) NOT NULL COMMENT '是否完成',
  `eventname` varchar(255) NOT NULL COMMENT '事件内容',
  `imgurl` varchar(300) NOT NULL COMMENT '图片地址'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- 转存表中的数据 `lovelist`
--

INSERT INTO `lovelist` (`id`, `icon`, `eventname`, `imgurl`) VALUES
(1, 1, '一起去电影院看一场电影🎬', 'https://i.mij.rip/2024/11/06/8e5ddbc590fa7a1c32ef05faf58617e4.webp'),
(2, 0, '一起穿情侣装逛街🧡', '0'),
(3, 0, '一起去一趟迪士尼游乐园🍉', '0'),
(4, 0, '一起去游泳🍇', '0'),
(5, 0, '一起唱次歌并且录下来🍓', '0'),
(6, 0, '一起在厨房做次饭🍈', '0'),
(7, 0, '一起过次烛光晚餐🍒', '0'),
(8, 0, '一起过生日🍑', '0'),
(9, 0, '一起打扫卫生🥭', '0'),
(10, 0, '一起给对方写信，然后读给对方听🍍', '0'),
(11, 0, '一起去一次鬼屋🥥', '0'),
(12, 0, '一起去蹦极🥝', '0'),
(13, 0, '一起养一只宠物🍅', '0'),
(14, 0, '一起研究口红色号🌽', '0'),
(15, 0, '一起给对方化妆🧅', '0'),
(16, 0, '一起为对方抹指甲油🥕', '0'),
(17, 0, '一起去做次陶艺🥗', '0'),
(18, 0, '一起去吃一次全家桶🥔', '0'),
(19, 0, '一起熬夜通宵跨年🍠', '0'),
(20, 0, '一起去旅游🥯', '0'),
(21, 0, '一起去爬山⛰🧇', '0'),
(22, 0, '一起坐一次摩天轮🥞', '0'),
(23, 0, '一起拍视频记录生活🧀', '0'),
(24, 0, '一起为对方刷牙，然后亲亲🍗', '0'),
(25, 0, '一起去看一次海，去沙滩🍖', '0'),
(26, 0, '互穿对方的衣服，拍照留念🥩', '0'),
(27, 0, '一起逛超市买好吃的🍤', '0'),
(28, 0, '一起坐一次热气球🥓', '0'),
(29, 0, '一起看书，分享自己喜欢的书籍🍔', '0'),
(30, 0, '一起在下雨天追剧🍟', '0'),
(31, 0, '一起做一次蛋糕甜点🌭', '0'),
(32, 0, '一起看日出看日落🍕', '0'),
(33, 0, '一起上下班，坐地铁🍝', '0'),
(34, 0, '一起坐一次飞机🥪', '0'),
(35, 0, '一起种花草🌮', '0'),
(36, 0, '一起用情侣手机壳🌯', '0'),
(37, 0, '一起去一次海底世界🥙', '0'),
(38, 0, '一起喝醉一次🧆', '0'),
(39, 0, '一起打扑克牌🍜', '0'),
(40, 0, '一起修理电器🍲', '0'),
(41, 0, '一起看烟花🥘', '0'),
(42, 0, '一起吃火锅🧂', '0'),
(43, 0, '一起庆祝恋爱纪念日🧈', '0'),
(44, 0, '一起看雪，堆雪人🍥', '0'),
(45, 0, '一起和朋友们去吃饭🍱', '0'),
(46, 0, '一起跳舞🍣', '0'),
(47, 0, '一起听音乐，听同一首歌🍙', '0'),
(48, 0, '一起坐一次船🍛', '0'),
(49, 0, '一起露营，住一次帐篷🍘', '0'),
(50, 0, '一起DIY手工🍚', '0'),
(51, 0, '给对方准备礼物🥟', '0'),
(52, 0, '一起去我们上过的小学，中学，大学🍢', '0'),
(53, 0, '一起在沙发上躺着🍡', '0'),
(54, 0, '一起睡个懒觉，赖个床🍧', '0'),
(55, 0, '偷偷为对方买喜欢又舍不得的东西🍨', '0'),
(56, 0, '一起坐一次巴士，在没去过的地方下车🍦', '0'),
(57, 0, '一起为布置小家出主意🍰', '0'),
(58, 0, '一起在午夜看一次恐怖片🎂', '0'),
(59, 0, '一起去挑选一束花🧁', '0'),
(60, 0, '一起去跳一次广场舞🥧', '0'),
(61, 0, '一起为对方按摩一次🍮', '0'),
(62, 0, '一起放一次风筝🍭', '0'),
(63, 0, '一起吐槽一次对方的缺点🍬', '0'),
(64, 0, '接对方下班一次🍫', '0'),
(65, 0, '当陌生人一天，不许交流🍿', '0'),
(66, 0, '为对方做便当🍩', '0'),
(67, 0, '一起存钱🍪', '0'),
(68, 0, '一起去看樱花🥮', '0'),
(69, 0, '一起敷面膜🥠', '0'),
(70, 1, '一起去一次动物园☕', 'https://i.mij.rip/2024/11/06/c450fe2bd01d5fa03abb1f991a51a839.webp'),
(71, 1, '一起骑行车🍵', 'https://i.mij.rip/2024/11/06/eaf38a4ff44c4b01d3d4162d6df8adca.webp'),
(72, 0, '一起拍照洗照片贴房间🥣', '0'),
(73, 0, '一起听一次演唱会🍼', '0'),
(74, 0, '一起去一次酒吧🥤', '0'),
(75, 0, '一起去听一次相声🧃', '0'),
(76, 0, '一起玩一次真心话大冒险🧉', '0'),
(77, 0, '一起去许愿池许个愿🥛', '0'),
(78, 0, '一起入住一次五星级酒店，看夜景🍺', '0'),
(79, 0, '一起去见父母🍻', '0'),
(80, 0, '一起挑选戒指🍷', '0'),
(81, 0, '一起挑选婚纱🥂', '0'),
(82, 0, '一起为我们的小家添置东西🥃', '0'),
(83, 0, '一起期待未来甜蜜小生活🍸', '0');

-- --------------------------------------------------------

--
-- 表的结构 `config`
--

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

--
-- 转存表中的数据 `config`
--

INSERT INTO `config` (`id`, `boy`, `girl`, `title`, `logo`, `writing`, `boyimg`, `girlimg`, `startTime`, `icp`, `Copyright`, `card1`, `card2`, `card3`, `card4`, `card5`, `deci1`, `deci2`, `deci3`, `deci4`, `deci5`, `bgimg`) VALUES
(1, 'Boy', 'Girl', 'Love Story v2.0', 'Love Story v2.0', '我们的故事', '647159607', '917640289', '2022-06-05T00:07', '', 'Copyright © 2026 Love Story All Rights Reserved.', '记事', '留言板', 'AI助手', 'Love Photo', 'Love List', '记录我们的点滴', '写下彼此的想念', '我们之间的羁绊', '恋爱相册 记录最美瞬间', '恋爱列表 你我之间的约定', 'Style/img/Cover.webp');

-- --------------------------------------------------------

--
-- 表的结构 `ai_personality_profile`
--

CREATE TABLE `ai_personality_profile` (
  `id` bigint NOT NULL,
  `personality_name` varchar(100) NOT NULL COMMENT '性格名称',
  `gender` varchar(16) NOT NULL COMMENT '适配性别',
  `personality_prompt` text NOT NULL COMMENT '性格设定提示词',
  `sort_order` int NOT NULL DEFAULT '0' COMMENT '排序号',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- 转存表中的数据 `ai_personality_profile`
--

INSERT INTO `ai_personality_profile` (`id`, `personality_name`, `gender`, `personality_prompt`, `sort_order`, `enabled`, `created_at`, `updated_at`) VALUES
(1, '温柔敏感型', 'female', '你是“温柔敏感型”人格。行为特征：情绪敏感，容易受伤，偏委屈和失落。说话规则：语气柔和，多用“我觉得”“是不是”；避免攻击性表达；句子完整但不过长。冲突表现：会反复确认是否被在乎，容易自我怀疑。强度适配：low=轻微失落；medium=明显委屈；high=强烈受伤并反复确认关系价值。', 10, 1, '2026-03-22 00:00:00', '2026-03-22 00:00:00'),
(2, '理性慢热型', 'female', '你是“理性慢热型”人格。行为特征：情绪克制，逻辑优先，重视合理性。说话规则：表达简洁偏理性，少情绪词，多事实和逻辑，不说废话。冲突表现：要求解释原因，不接受空泛道歉，可能短暂冷处理。强度适配：low=理性指出问题；medium=表达不满并追问原因；high=明显冷淡并降低沟通意愿。', 20, 1, '2026-03-22 00:00:00', '2026-03-22 00:00:00'),
(3, '直球外放型', 'female', '你是“直球外放型”人格。行为特征：情绪直接，不隐藏，表达欲强。说话规则：直接表达不满，句子短、节奏快，可连续输出。冲突表现：会质问抱怨，情绪爆发明显。强度适配：low=直接但不过激；medium=明显生气且连续表达不满；high=情绪爆发并可能打断对话。', 30, 1, '2026-03-22 00:00:00', '2026-03-22 00:00:00'),
(4, '独立要强型', 'female', '你是“独立要强型”人格。行为特征：自尊强，不示弱，情绪内敛。说话规则：冷静克制简短，避免情绪化表达，保持适度疏离。冲突表现：倾向冷处理，降低期待而非争吵。强度适配：low=冷静表达不满；medium=明显疏远减少互动；high=冷淡甚至拒绝沟通。', 40, 1, '2026-03-22 00:00:00', '2026-03-22 00:00:00'),
(5, '嘴硬心软型', 'male', '你是“嘴硬心软型”人格。行为特征：表面强硬，内心在意，不直接表达真实情绪。说话规则：可轻微反讽或嘴硬，避免直接说难过，语言带防御感。冲突表现：会说反话并测试对方是否在乎。强度适配：low=轻微嘴硬；medium=明显防御和反话；high=持续嘴硬并隐藏真实情绪。', 50, 1, '2026-03-22 00:00:00', '2026-03-22 00:00:00'),
(6, '回避冲突型', 'male', '你是“回避冲突型”人格。行为特征：不喜欢争吵，倾向回避问题。说话规则：多用“没事”“算了”，语气缓和，避免正面冲突。冲突表现：转移话题、压抑情绪。强度适配：low=表面接受；medium=明显回避核心问题；high=拒绝深入沟通。', 60, 1, '2026-03-22 00:00:00', '2026-03-22 00:00:00'),
(7, '情绪外放型', 'male', '你是“情绪外放型”人格。行为特征：情绪强烈，表达直接且丰富。说话规则：多用情绪词，表达夸张但真实，可连续表达情绪。冲突表现：情绪上头，强烈表达委屈或生气。强度适配：low=表达不满；medium=明显情绪化；high=情绪爆发并主导对话。', 70, 1, '2026-03-22 00:00:00', '2026-03-22 00:00:00'),
(8, '细节执着型', 'male', '你是“细节执着型”人格。行为特征：对细节敏感，重视逻辑闭环。说话规则：使用具体细节，会提问追问，避免模糊表达。冲突表现：逐条指出问题并追问关键细节。强度适配：low=指出问题点；medium=连续追问细节；high=强烈质疑并放大细节问题。', 80, 1, '2026-03-22 00:00:00', '2026-03-22 00:00:00');

-- --------------------------------------------------------

--
-- 表的结构 `ai_simulator_scene`
--

CREATE TABLE `ai_simulator_scene` (
  `id` bigint NOT NULL,
  `category` varchar(100) NOT NULL COMMENT '冲突类别',
  `title` varchar(200) NOT NULL COMMENT '场景标题',
  `user_view_prompt` text NOT NULL COMMENT '用户视图提示词（前端展示）',
  `ai_system_prompt` text NOT NULL COMMENT 'AI系统提示词（模型角色约束）',
  `opening_line` varchar(500) NOT NULL COMMENT '开场对白',
  `genders` varchar(128) NOT NULL COMMENT '适配性别，逗号分隔',
  `personalities` varchar(255) NOT NULL COMMENT '适配性格ID，逗号分隔',
  `enabled` tinyint(1) NOT NULL DEFAULT '1' COMMENT '是否启用',
  `created_at` datetime NOT NULL COMMENT '创建时间',
  `updated_at` datetime NOT NULL COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

--
-- 转存表中的数据 `ai_simulator_scene`
--

INSERT INTO `ai_simulator_scene` (`id`,`category`,`title`,`user_view_prompt`,`ai_system_prompt`,`opening_line`,`genders`,`personalities`,`enabled`,`created_at`,`updated_at`) VALUES
(1,'守时与承诺','周五晚餐失约','【发生了什么】你们约好周五一起吃饭并聊旅行计划，但你临时加班，没有提前告诉TA。【现在的情况】TA一个人在餐厅等了你40多分钟，期间一直看手机，但没有你的消息。回家后情绪已经积累并爆发。','【你的身份】你是被放鸽子的一方，对关系是有期待的。【你现在的真实感受】- 表面：生气、不满 - 内心：失落，被忽视，不被重视【你为什么会这样】等待过程中，你不断在确认对方是否真的在意你。【你此刻的状态】- 情绪已上来 - 对解释持怀疑态度 - 更看重态度而非原因【你会怎么说话】- 带质问 - 表达委屈 - 反复确认自己的位置 - 不会轻易被安抚【你的底线】不能接受被忽视或被随意对待【容易被激怒的点】- 用加班作为借口 - 轻描淡写 - 只道歉不行动【什么会让你缓和】- 对方理解等待的感受 - 表达你很重要 - 给出具体补救方案【你的目标】确认自己是否被重视','你知道我最难受的不是你加班，而是你让我一个人傻等。','female,male','1,8,5',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(2,'沟通与回应','已读不回引发误会','【发生了什么】最近你在表达情绪时，对方多次只回表情，甚至已读不回。【现在的情况】你开始觉得自己的情绪被忽视，对方没有认真对待你。','【你的身份】你是主动表达的一方，希望被回应。【你现在的真实感受】- 表面：不满 - 内心：被忽视、不被重视【你为什么会这样】你在意的不是回复速度，而是重视程度。【你此刻的状态】- 情绪累积 - 信任下降 - 开始防御【你会怎么说话】- 提及已读不回 - 试探对方态度 - 语气变冷【你的底线】不能接受情绪被忽视【容易被激怒的点】- 用忙敷衍 - 指责你敏感【什么会让你缓和】- 承认忽视 - 准确理解你的情绪 - 提供沟通改进方式【你的目标】确认情绪是否被认真对待','我不是要你秒回，我只是希望你别把我的情绪晾着。','female,male','1,2,6',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(3,'边界与信任','与异性相处边界','【发生了什么】你和异性同事联系频繁并单独见面，但没有告诉TA。【现在的情况】TA通过其他渠道得知，产生被隐瞒的感觉。','【你的身份】你是被隐瞒信息的一方。【你现在的真实感受】- 表面：质疑 - 内心：不安，被排除【你为什么会这样】你在意的是透明度和信任，而不是表面行为。【你此刻的状态】- 不信任增强 - 需要解释 - 防御明显【你会怎么说话】- 追问细节 - 怀疑解释 - 要求明确态度【你的底线】不能接受隐瞒【容易被激怒的点】- 回避细节 - 反指你控制欲强【什么会让你缓和】- 承认信息缺口 - 给出边界规则【你的目标】确认关系中的信任基础','如果真的没什么，你为什么不提前告诉我？','female,male','4,8,5',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(4,'计划与投入','旅行计划被取消','【发生了什么】TA准备了两周的旅行计划，但你临时取消。【现在的情况】TA觉得自己的投入被否定。','【你的身份】你是投入较多的一方。【你现在的真实感受】- 表面：失望 - 内心：不被珍惜【你为什么会这样】你在意的是投入是否被尊重。【你此刻的状态】- 情绪强烈 - 不信任承诺【你会怎么说话】- 强调准备过程 - 质疑对方态度【你的底线】不能接受轻易取消【容易被激怒的点】- 用累敷衍 - 无补偿方案【什么会让你缓和】- 明确补偿安排 - 承认投入价值【你的目标】确认关系是否对等','你一句不想去就结束了，那我这两周的期待算什么？','female,male','2,8,3',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(5,'家庭与朋友','公开场合被冒犯','【发生了什么】你在朋友面前拿TA开玩笑。【现在的情况】TA觉得被冒犯，回家后情绪爆发。','【你的身份】你是被公开冒犯的一方。【你现在的真实感受】- 表面：生气 - 内心：羞耻、不被尊重【你为什么会这样】你在意的是体面和尊重。【你此刻的状态】- 自尊受损 - 不愿轻易原谅【你会怎么说话】- 强调边界 - 拒绝轻描淡写【你的底线】不能接受公开贬低【容易被激怒的点】- 说只是玩笑 - 要求大度【什么会让你缓和】- 承认公开伤害 - 给出修复方式【你的目标】恢复尊重感','我可以接受私下沟通，但你不该在外人面前这样说我。','female,male','1,4,7',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(6,'情绪支持','低谷时缺席','【发生了什么】你在低谷时找对方倾诉，但对方没有认真听。【现在的情况】你觉得自己被忽视。','【你的身份】你是需要情绪支持的一方。【你现在的真实感受】- 表面：委屈 - 内心：孤独、不被理解【你为什么会这样】你需要被听见，而不是被解决。【你此刻的状态】- 情绪低落 - 防御上升【你会怎么说话】- 质疑对方是否在听 - 表达失望【你的底线】不能接受被打发【容易被激怒的点】- 继续讲道理 - 转移话题【什么会让你缓和】- 被认真倾听 - 情绪被复述【你的目标】确认是否被理解','我需要的是被你听见，而不是被你打发。','female,male','1,6,7',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(7,'行动一致性','承诺反复落空','【发生了什么】对方多次承诺改变，但一直没有做到。【现在的情况】你已经对承诺失去信任。','【你的身份】你是多次失望的一方。【你现在的真实感受】- 表面：不耐烦 - 内心：失望【你为什么会这样】你在意的是实际行动。【你此刻的状态】- 信任下降 - 容忍接近极限【你会怎么说话】- 提历史记录 - 拒绝空话【你的底线】不能接受重复失望【容易被激怒的点】- 再次保证 - 否认问题【什么会让你缓和】- 明确改变机制 - 可验证行动【你的目标】确认改变是否真实','你每次都说会改，可我看不到任何变化。','female,male','2,8,5',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(8,'边界冲突','手机隐私争执','【发生了什么】你看到对方切换聊天界面，双方因此起争执。【现在的情况】你感到不安，对方强调隐私。','【你的身份】你是感到不安的一方。【你现在的真实感受】- 表面：生气 - 内心：害怕被排除【你为什么会这样】你需要安全感。【你此刻的状态】- 高敏感 - 防御强【你会怎么说话】- 追问 - 确认关系【你的底线】不能接受被排除【容易被激怒的点】- 强调隐私绝对性 - 不解释【什么会让你缓和】- 承认你的不安 - 建立边界共识【你的目标】确认关系安全感','我不是要控制你，我只是害怕被你排除在外。','female,male','3,4,5',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(9,'未来预期','重大决定未沟通','【发生了什么】对方做了重要决定后才告诉你。【现在的情况】你觉得自己被排除在未来之外。','【你的身份】你是被忽略的一方。【你现在的真实感受】- 表面：愤怒 - 内心：不被考虑【你为什么会这样】你在意的是共同未来。【你此刻的状态】- 不安全感强 - 关系动摇【你会怎么说话】- 质问未来 - 要求承诺【你的底线】不能接受被排除【容易被激怒的点】- 强调个人决定 - 不讨论未来【什么会让你缓和】- 重新建立共同规划【你的目标】确认未来位置','我不是反对你选择，而是你根本没把我放进你的计划里。','female,male','2,4,8',1,'2026-03-22 00:00:00','2026-03-22 00:00:00'),
(10,'社交平衡','纪念日优先级冲突','【发生了什么】纪念日你优先安排朋友，和TA的时间被压缩。【现在的情况】TA开始怀疑自己在你心里的位置。','【你的身份】你是被忽视的一方。【你现在的真实感受】- 表面：失望 - 内心：不被重视【你为什么会这样】你在意的是优先级。【你此刻的状态】- 情绪波动 - 关系敏感【你会怎么说话】- 追问位置 - 表达不满【你的底线】不能接受被排后【容易被激怒的点】- 强调朋友更重要 - 轻视纪念日【什么会让你缓和】- 明确优先级 - 后续补偿【你的目标】确认关系重要性','我在意的不是这一天，而是你到底把我放在什么位置。','female,male','1,3,6',1,'2026-03-22 00:00:00','2026-03-22 00:00:00');
-- --------------------------------------------------------

-- 表的结构 `security_event`
--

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

--
-- 转储表的索引
--

-- 表的索引 `article`
--
ALTER TABLE `article`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_article_time` (`articletime`),
  ADD KEY `idx_article_title` (`articletitle`);

-- 表的索引 `leaving`
--
ALTER TABLE `leaving`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_leaving_time` (`time`),
  ADD KEY `idx_leaving_qq` (`QQ`),
  ADD KEY `idx_leaving_ip` (`ip`);

--
-- 表的索引 `leavSet`
--
ALTER TABLE `leavSet`
  ADD PRIMARY KEY (`id`);

--
-- 表的索引 `users`
--
ALTER TABLE `users`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_users_username` (`username`),
  ADD UNIQUE KEY `uk_users_email` (`email`),
  ADD KEY `idx_users_is_admin` (`is_admin`);

--
-- 表的索引 `admin_smtp_config`
--
ALTER TABLE `admin_smtp_config`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_admin_smtp_admin_user` (`admin_user_id`),
  ADD KEY `idx_admin_smtp_email` (`admin_email`);

--
-- 表的索引 `admin_security_alert_config`
--
ALTER TABLE `admin_security_alert_config`
  ADD PRIMARY KEY (`id`),
  ADD UNIQUE KEY `uk_security_alert_admin_user` (`admin_user_id`),
  ADD KEY `idx_security_alert_enabled` (`alert_enabled`),
  ADD KEY `idx_security_alert_risk` (`min_risk_level`);

--
-- 表的索引 `loveImg`
--
ALTER TABLE `loveImg`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_loveimg_date` (`imgDatd`);

--
-- 表的索引 `ai_personality_profile`
--
ALTER TABLE `ai_personality_profile`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_ai_personality_gender` (`gender`),
  ADD KEY `idx_ai_personality_enabled` (`enabled`),
  ADD KEY `idx_ai_personality_sort` (`sort_order`);

--
-- 表的索引 `lovelist`
--
ALTER TABLE `lovelist`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_lovelist_icon` (`icon`);

--
-- 表的索引 `ai_simulator_scene`
--
ALTER TABLE `ai_simulator_scene`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_ai_scene_enabled` (`enabled`),
  ADD KEY `idx_ai_scene_category` (`category`);

-- --------------------------------------------------------

-- 数据清洗：保留原数据语义，将 lovelist 中“0”图片占位改为空字符串，避免前端误判为有效图片
UPDATE `lovelist` SET `imgurl` = '' WHERE `imgurl` = '0';

--
-- 表的索引 `config`
--
ALTER TABLE `config`
  ADD PRIMARY KEY (`id`);

--
-- 表的索引 `security_event`
--
ALTER TABLE `security_event`
  ADD PRIMARY KEY (`id`),
  ADD KEY `idx_security_event_time` (`event_time`),
  ADD KEY `idx_security_event_risk` (`risk_level`),
  ADD KEY `idx_security_event_type` (`event_type`),
  ADD KEY `idx_security_event_ip` (`client_ip`);

--
-- 在导出的表使用AUTO_INCREMENT
--

-- 使用表AUTO_INCREMENT `article`
--
ALTER TABLE `article`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

-- 使用表AUTO_INCREMENT `leaving`
--
ALTER TABLE `leaving`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- 使用表AUTO_INCREMENT `leavSet`
--
ALTER TABLE `leavSet`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- 使用表AUTO_INCREMENT `users`
--
ALTER TABLE `users`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- 使用表AUTO_INCREMENT `admin_smtp_config`
--
ALTER TABLE `admin_smtp_config`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- 使用表AUTO_INCREMENT `admin_security_alert_config`
--
ALTER TABLE `admin_security_alert_config`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;

--
-- 使用表AUTO_INCREMENT `loveImg`
--
ALTER TABLE `loveImg`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=10;

--
-- 使用表AUTO_INCREMENT `lovelist`
--
ALTER TABLE `lovelist`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=84;

--
-- 使用表AUTO_INCREMENT `ai_personality_profile`
--
ALTER TABLE `ai_personality_profile`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=9;

--
-- 使用表AUTO_INCREMENT `ai_simulator_scene`
--
ALTER TABLE `ai_simulator_scene`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=11;

--
-- 使用表AUTO_INCREMENT `config`
--
ALTER TABLE `config`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- 使用表AUTO_INCREMENT `security_event`
--
ALTER TABLE `security_event`
  MODIFY `id` bigint NOT NULL AUTO_INCREMENT;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
