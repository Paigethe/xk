-- MySQL dump 10.13  Distrib 8.0.45, for Linux (aarch64)
--
-- Host: localhost    Database: literature_db
-- ------------------------------------------------------
-- Server version	8.0.45

/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!50503 SET NAMES utf8mb4 */;
/*!40103 SET @OLD_TIME_ZONE=@@TIME_ZONE */;
/*!40103 SET TIME_ZONE='+00:00' */;
/*!40014 SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0 */;
/*!40014 SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0 */;
/*!40101 SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='NO_AUTO_VALUE_ON_ZERO' */;
/*!40111 SET @OLD_SQL_NOTES=@@SQL_NOTES, SQL_NOTES=0 */;

--
-- Table structure for table `comment`
--

DROP TABLE IF EXISTS `comment`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `comment` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'è¯„è®ºID',
  `literature_id` bigint NOT NULL COMMENT 'ä½œå“ID',
  `user_id` bigint NOT NULL COMMENT 'è¯„è®ºç”¨æˆ·ID',
  `parent_id` bigint DEFAULT NULL COMMENT 'çˆ¶è¯„è®ºIDï¼ˆå›žå¤ï¼‰',
  `content` text COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'è¯„è®ºå†…å®¹',
  `like_count` int NOT NULL DEFAULT '0' COMMENT 'ç‚¹èµžæ¬¡æ•°',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-å·²åˆ é™¤ï¼Œ1-æ­£å¸¸',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_literature` (`literature_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_parent` (`parent_id`)
) ENGINE=InnoDB AUTO_INCREMENT=27 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='è¯„è®ºè¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `comment`
--

LOCK TABLES `comment` WRITE;
/*!40000 ALTER TABLE `comment` DISABLE KEYS */;
INSERT INTO `comment` VALUES (25,33,10,NULL,'好作品',0,1,'2026-01-30 17:42:21','2026-01-30 17:42:21'),(26,33,10,NULL,'不错不错\n',0,1,'2026-01-30 19:02:23','2026-01-30 19:02:23');
/*!40000 ALTER TABLE `comment` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `knowledge`
--

DROP TABLE IF EXISTS `knowledge`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `knowledge` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'çŸ¥è¯†ID',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ ‡é¢˜',
  `category` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'åˆ†ç±»ï¼šå†™ä½œæŠ€å·§ã€æ–‡å­¦å¸¸è¯†ã€åå®¶è§£æžç­‰',
  `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å†…å®¹',
  `difficulty` varchar(20) COLLATE utf8mb4_unicode_ci DEFAULT 'BEGINNER' COMMENT 'éš¾åº¦ï¼šBEGINNER-åˆçº§ï¼ŒINTERMEDIATE-ä¸­çº§ï¼ŒADVANCED-é«˜çº§',
  `view_count` int NOT NULL DEFAULT '0' COMMENT 'æµè§ˆæ¬¡æ•°',
  `creator_id` bigint NOT NULL COMMENT 'åˆ›å»ºè€…ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category`),
  KEY `idx_difficulty` (`difficulty`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='æ–‡å­¦çŸ¥è¯†åº“è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `knowledge`
--

LOCK TABLES `knowledge` WRITE;
/*!40000 ALTER TABLE `knowledge` DISABLE KEYS */;
/*!40000 ALTER TABLE `knowledge` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `like_record`
--

DROP TABLE IF EXISTS `like_record`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `like_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `target_id` bigint NOT NULL COMMENT 'ç›®æ ‡IDï¼ˆä½œå“æˆ–è¯„è®ºï¼‰',
  `target_type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ç›®æ ‡ç±»åž‹ï¼šLITERATURE-ä½œå“ï¼ŒCOMMENT-è¯„è®º',
  `user_id` bigint NOT NULL COMMENT 'ç”¨æˆ·ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_target_user` (`target_id`,`target_type`,`user_id`),
  KEY `idx_user` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ç‚¹èµžè®°å½•è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `like_record`
--

LOCK TABLES `like_record` WRITE;
/*!40000 ALTER TABLE `like_record` DISABLE KEYS */;
/*!40000 ALTER TABLE `like_record` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `literature`
--

DROP TABLE IF EXISTS `literature`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `literature` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ä½œå“ID',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ä½œå“æ ‡é¢˜',
  `author` varchar(100) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ä½œè€…',
  `type` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ç±»åž‹ï¼šCLASSIC-ç»å…¸ï¼ŒORIGINAL-åŽŸåˆ›',
  `category` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'åˆ†ç±»ï¼šå°è¯´ã€è¯—æ­Œã€æ•£æ–‡ç­‰',
  `cover_image` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'å°é¢å›¾ç‰‡URL',
  `description` text COLLATE utf8mb4_unicode_ci COMMENT 'ä½œå“ç®€ä»‹',
  `content` longtext COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ä½œå“å†…å®¹',
  `tags` varchar(500) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'æ ‡ç­¾ï¼Œé€—å·åˆ†éš”',
  `creator_id` bigint NOT NULL COMMENT 'åˆ›å»ºè€…ID',
  `view_count` int NOT NULL DEFAULT '0' COMMENT 'æµè§ˆæ¬¡æ•°',
  `like_count` int NOT NULL DEFAULT '0' COMMENT 'ç‚¹èµžæ¬¡æ•°',
  `comment_count` int NOT NULL DEFAULT '0' COMMENT 'è¯„è®ºæ¬¡æ•°',
  `is_published` tinyint NOT NULL DEFAULT '1' COMMENT 'æ˜¯å¦å‘å¸ƒï¼š0-è‰ç¨¿ï¼Œ1-å·²å‘å¸ƒ',
  `is_serial` tinyint NOT NULL DEFAULT '0' COMMENT 'æ˜¯å¦è¿žè½½ï¼š0-å¦ï¼Œ1-æ˜¯',
  `serial_index` int DEFAULT NULL COMMENT 'è¿žè½½ç« èŠ‚åºå·',
  `parent_id` bigint DEFAULT NULL COMMENT 'çˆ¶ä½œå“IDï¼ˆè¿žè½½ä½œå“å…³è”ï¼‰',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  KEY `idx_type` (`type`),
  KEY `idx_category` (`category`),
  KEY `idx_creator` (`creator_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=38 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='æ–‡å­¦ä½œå“è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `literature`
--

LOCK TABLES `literature` WRITE;
/*!40000 ALTER TABLE `literature` DISABLE KEYS */;
INSERT INTO `literature` VALUES (23,'静夜思','李白','经典','诗歌','/covers/jingyesi.svg','唐代诗人李白的代表作之一，描绘了秋夜寂静思乡的情景。','# 静夜思\n\n床前明月光，  \n疑是地上霜。  \n举头望明月，  \n低头思故乡。\n\n---\n\n## 赏析\n\n这首诗写的是在寂静的月夜思念家乡的感受。诗的前两句写诗人在作客他乡的特定环境中一刹那间所产生的错觉；后两句写诗人触景生情，由望月引发思乡之情。\n\n全诗语言清新朴素而意境深远，成为流传千古的佳作。','思乡,古诗,唐诗',12,1522,89,23,1,0,NULL,NULL,'2026-01-30 16:05:05','2026-01-30 17:30:16'),(24,'将进酒','李白','经典','诗歌','/covers/qiangjinjiu.svg','李白沿用乐府古题创作的七言歌行，豪迈奔放，充满激情。','# 将进酒\n\n君不见，黄河之水天上来，奔流到海不复回。  \n君不见，高堂明镜悲白发，朝如青丝暮成雪。  \n人生得意须尽欢，莫使金樽空对月。  \n天生我材必有用，千金散尽还复来。  \n烹羊宰牛且为乐，会须一饮三百杯。  \n岑夫子，丹丘生，将进酒，杯莫停。  \n与君歌一曲，请君为我倾耳听。  \n钟鼓馔玉不足贵，但愿长醉不复醒。  \n古来圣贤皆寂寞，惟有饮者留其名。  \n陈王昔时宴平乐，斗酒十千恣欢谑。  \n主人何为言少钱，径须沽取对君酌。  \n五花马，千金裘，  \n呼儿将出换美酒，与尔同销万古愁。\n\n---\n\n## 赏析\n\n《将进酒》是唐代诗人李白沿用乐府古题创作的七言歌行，作于天宝年间。此诗思想内容非常深沉，艺术表现非常成熟，在同题作品中影响最大。','豪放,古诗,唐诗',12,2341,156,42,1,0,NULL,NULL,'2026-01-30 16:05:05','2026-01-30 17:30:16'),(25,'水调歌头','苏轼','经典','诗歌','/covers/shuidiaogeyou.svg','苏轼的代表作，表达对亲人的思念和对人生的感悟。','# 水调歌头·明月几时有\n\n明月几时有？把酒问青天。  \n不知天上宫阙，今夕是何年。  \n我欲乘风归去，又恐琼楼玉宇，高处不胜寒。  \n起舞弄清影，何似在人间。  \n转朱阁，低绮户，照无眠。  \n不应有恨，何事长向别时圆？  \n人有悲欢离合，月有阴晴圆缺，此事古难全。  \n但愿人长久，千里共婵娟。\n\n---\n\n## 赏析\n\n这首词是苏轼在丙辰中秋佳节，欢饮达旦，大醉之后所作。词人运用形象描绘手法，勾勒出一种皓月当空、美人千里、孤高旷远的境界氛围，表达了对胞弟苏辙的无限思念。','宋词,思念,苏轼',12,1890,134,38,1,0,NULL,NULL,'2026-01-30 16:05:05','2026-01-30 17:30:16'),(26,'红楼梦','曹雪芹','经典','小说','/covers/hongloumeng.svg','中国古典四大名著之首，描绘了贾府兴衰和宝黛爱情悲剧。','# 红楼梦\n\n## 第一回 甄士隐梦幻识通灵 贾雨村风尘怀闺秀\n\n此开卷第一回也。作者自云：因曾历过一番梦幻之后，故将真事隐去，而借\"通灵\"之说，撰此《石头记》一书也。故曰\"甄士隐\"云云。但书中所记何事何人？自又云：\"今风尘碌碌，一事无成，忽念及当日所有之女子，一一细考较去，觉其行止见识，皆出于我之上。何我堂堂须眉，诚不若彼裙钗哉？实愧则有余，悔又无益之大无可如何之日也！\"\n\n---\n\n## 内容简介\n\n《红楼梦》以贾、王、史、薛四大家族的兴衰为背景，以贾宝玉、林黛玉、薛宝钗的爱情悲剧为主线，描绘了清代封建社会的世态炎凉。\n\n---\n\n## 人物介绍\n\n- **贾宝玉**：贾政之子，贾府继承人，性格叛逆，厌恶封建礼教\n- **林黛玉**：贾宝玉表妹，多愁善感，才华横溢\n- **薛宝钗**：贾宝玉表姐，端庄贤淑，符合封建淑女标准','四大名著,古典,爱情',13,5678,423,156,1,0,NULL,NULL,'2026-01-30 16:05:05','2026-01-30 17:30:16'),(27,'西游记','吴承恩','经典','小说','/covers/xiyouji.svg','中国古典四大名著之一，讲述了唐僧师徒西天取经的故事。','# 西游记\n\n## 第一回 灵根育孕源流出 心性修持大道生\n\n诗曰：混沌未分天地乱，茫茫渺渺无人见。自从盘古破鸿蒙，开辟从兹清浊辨。覆载群生仰至仁，发明万物皆成善。欲知造化会元功，须看《西游释厄传》。\n\n---\n\n## 内容简介\n\n《西游记》是中国古代第一部浪漫主义章回体长篇神魔小说，主要描写了孙悟空、猪八戒、沙僧三人保护唐僧西行取经，沿途历经九九八十一难，一路降妖伏魔，化险为夷，最后到达西天、取得真经的故事。\n\n---\n\n## 主要人物\n\n- **孙悟空**：齐天大圣，神通广大，一路保护唐僧\n- **唐僧**：玄奘法师，慈悲为怀，意志坚定\n- **猪八戒**：天蓬元帅，贪吃好色，但忠诚可靠\n- **沙僧**：卷帘大将，老实忠厚，任劳任怨','四大名著,神话,冒险',13,4527,312,98,1,0,NULL,NULL,'2026-01-30 16:05:05','2026-01-30 17:30:16'),(28,'时光里的秘密','文心远','原创','小说','/covers/shiguangmimi.svg','一个关于成长、友情和梦想的现代都市故事。','# 时光里的秘密\n\n## 第一章 离别\n\n初秋的早晨，空气中带着些许凉意。李明站在机场的候机大厅里，看着窗外逐渐远去的城市轮廓，心中五味杂陈。\n\n\"明哥，保重。\"好友张强拍了拍他的肩膀。\n\n李明转过身，看着相处四年的大学好友，眼眶有些湿润：\"你们也是，记得常联系。\"\n\n四年大学时光，就像一场梦。如今梦醒了，大家都要各奔东西。\n\n---\n\n## 第二章 新的开始\n\n北京，这座古老而现代的城市，对李明来说既陌生又充满期待。\n\n找到租住的小区后，李明开始了在这座城市的新生活。找工作、面试、入职，一切都在按部就班地进行着。\n\n直到那个雨天，他在公司的电梯里遇到了她——林小雨。\n\n---\n\n## 内容简介\n\n这是一个关于成长的故事。大学毕业生李明只身来到北京打拼，在经历了职场的挫折、友情的考验、爱情的懵懂后，逐渐成长为一名成熟的职场人。\n\n小说展现了当代年轻人的奋斗历程，以及在快节奏都市生活中对自我的寻找。','都市,成长,青春',10,892,67,19,1,0,NULL,NULL,'2026-01-30 16:05:52','2026-01-30 17:30:16'),(29,'星空下的约定','墨香书生','原创','小说','/covers/xingkong.svg','一段跨越十年的爱情故事，关于承诺与守候。','# 星空下的约定\n\n## 楔子\n\n十年前的那个夏天，星空璀璨。\n\n\"我们约定，十年后的今天，还在这里见面。\"\n\n男孩和女孩拉钩约定，眼中闪烁着对未来的憧憬。\n\n十年后的今天，男孩已经成长为一名成功的建筑师，而女孩却音讯全无。\n\n---\n\n## 第一章 重逢\n\n林风站在当初约定的老地方——小镇的那座小山坡上。星星依旧璀璨，只是那个说好要见的人，却没有出现。\n\n\"你来了。\"\n\n一个熟悉的声音从身后传来。林风猛地回头，看到了日思夜想的身影。\n\n---\n\n## 内容简介\n\n《星空下的约定》讲述了一个关于守候与重逢的爱情故事。林风和苏雅是高中同学，两人在毕业前夕约定十年后相见。十年间，林风一直在寻找苏雅的踪迹，而苏雅却因为家庭变故换了身份。\n\n当两人在约定地点重逢时，才发现彼此都从未忘记那份初心。','爱情,浪漫,守候',10,1234,98,34,1,0,NULL,NULL,'2026-01-30 16:05:52','2026-01-30 17:30:16'),(30,'程序员的进击之路','码农小哥','原创','散文','/covers/chengxuyuan.svg','一个程序员从入门到精通的成长历程。','# 程序员的进击之路\n\n## 初识代码\n\n还记得第一次写出\"Hello World\"时的兴奋吗？那一刻，你仿佛掌握了打开新世界的钥匙。\n\n大学第一堂编程课，老师在黑板上写下那段经典代码。看着屏幕上跳出\"Hello World\"，我心中涌起一股莫名的感动。\n\n---\n\n## 职场历练\n\n真正的挑战，是从进入职场开始的。\n\n第一个项目、第一个Bug、第一次熬夜加班...这些经历构成了程序员成长道路上的重要里程碑。\n\n记得第一次独立完成项目时的成就感，也记得因为一个低级错误导致线上故障时的懊恼。\n\n---\n\n## 持续学习\n\n技术在不断进步，程序员也需要持续学习。\n\n从前端到后端，从单机到分布式，从传统架构到微服务，每一次技术变革都是一次挑战，也是一次机遇。\n\n---\n\n## 写在最后\n\n程序员这条路，充满挑战，但也充满乐趣。每一行代码，都是通往未来的阶梯。\n\n保持好奇心，保持学习的热情，让我们一起在技术的道路上不断前行。','程序员,技术,成长',10,567,45,12,1,0,NULL,NULL,'2026-01-30 16:05:52','2026-01-30 17:30:16'),(31,'江南烟雨','雨巷诗人','原创','诗歌','/covers/jiangnan.svg','描写江南水乡风情的现代诗歌。','# 江南烟雨\n\n## 一\n\n青石板路延伸到巷尾，  \n细雨如丝，  \n编织着江南的梦。\n\n乌篷船在河面摇曳，  \n船夫的号子，  \n惊起一滩鸥鹭。\n\n## 二\n\n油纸伞下的姑娘，  \n眉眼含笑，  \n穿过烟雨蒙蒙的长巷。\n\n白墙黛瓦的屋檐下，  \n风铃轻响，  \n诉说着千年的故事。\n\n## 三\n\n茶香袅袅，  \n琴声悠扬，  \n这是江南的味道。\n\n水墨丹青，  \n诗情画意，  \n这是江南的灵魂。\n\n---\n\n*写于苏州古镇，2024年春*','江南,诗歌,现代诗',12,423,38,9,1,0,NULL,NULL,'2026-01-30 16:05:52','2026-01-30 17:30:16'),(32,'追光者','晨曦','原创','诗歌','/covers/zhuiguangzhe.svg','一首关于追逐梦想的现代诗。','# 追光者\n\n黑夜给了我黑色的眼睛，  \n我却用它寻找光明。\n\n——顾城\n\n## 追光\n\n你是那束光，  \n穿透黑暗，  \n照亮我前行的路。\n\n我是追光者，  \n怀揣梦想，  \n奔向远方的你。\n\n---\n\n## 坚守\n\n路途漫漫，  \n荆棘丛生，  \n但我从未停歇。\n\n因为我知道，  \n那束光，  \n终将照亮整个世界。\n\n---\n\n## 蜕变\n\n追光的路上，  \n我从一个孩子，  \n长成了一名战士。\n\n伤痕累累，  \n却光芒万丈。\n\n---\n\n*献给所有追梦的人*','励志,梦想,现代诗',12,346,29,7,1,0,NULL,NULL,'2026-01-30 16:05:52','2026-01-30 17:30:16'),(33,'仙途','剑心','原创','玄幻','/covers/xiantu.svg','一个凡人逆天改命，踏仙途的故事。','# 仙途\n\n## 第一章 凡人少年\n\n青云山下，青溪村。\n\n少年林风躺在山坡上，看着天空中飘过的云彩，眼中闪烁着对山外世界的向往。\n\n\"风哥，风哥！\"一个小胖子气喘吁吁地跑上山坡，\"村里来了个修仙者！\"\n\n林风猛地坐起，眼中精光一闪。修仙者，那是传说中的存在，能够御剑飞行，长生不老！\n\n---\n\n## 第二章 机缘巧合\n\n在村口，林风见到了那位修仙者——一个身穿青衫的中年男子。\n\n这男子目光扫过人群，突然停在林风身上，眼中闪过一丝惊讶。\n\n\"你，可愿随我回宗门？\"修仙者指着林风说道。\n\n就这样，林风踏上了修仙之路。\n\n---\n\n## 简介\n\n凡人少年林风，意外被修仙宗门看中，踏入修仙界。\n\n资质平平的他，凭借坚韧不拔的意志和一次次机缘巧合，在修仙路上步步前行。\n\n从炼气到筑基，从金丹到元婴，看一个凡人如何逆天改命，踏上仙途！','修仙,玄幻,连载',10,3465,235,89,1,1,1,NULL,'2026-01-30 16:08:02','2026-01-30 17:30:16'),(34,'仙途 第二章 筑基之路','剑心','原创','玄幻','/covers/xiantu.svg','林风进入宗门后的历练。','# 仙途 第二章 筑基之路\n\n## 第三章 初入宗门\n\n青云宗，修仙界十大宗门之一。\n\n林风站在宗门广场上，看着周围宏伟的建筑，心中震撼不已。这就是修仙宗门，和他想象中的完全不同。\n\n\"从今天起，你们就是外门弟子。\"负责新人的长老说道。\n\n---\n\n## 第四章 艰难修炼\n\n炼气一层，炼气二层...\n\n林风的修炼速度并不快，甚至可以说很慢。同期的弟子大多已经炼气五层，而他还在炼气三层徘徊。\n\n\"我不信命！\"林风咬着牙，继续打坐修炼。\n\n---\n\n## 第五章 筑基丹\n\n宗门大比即将举行，前十名可以获得筑基丹。\n\n林风知道，这是他唯一的机会。于是，他开始了疯狂的修炼模式。\n\n天刚亮就起来练剑，深夜才打坐休息。\n\n终于，在大比前夕，他突破了炼气五层！','修仙,玄幻,连载',10,2135,124,45,1,1,2,1,'2026-01-30 16:08:02','2026-01-30 17:30:16'),(35,'仙途 第三章 金丹大道','剑心','原创','玄幻','/covers/xiantu.svg','林风筑基成功后的新征程。','# 仙途 第三章 金丹大道\n\n## 第十章 筑基成功\n\n天雷滚滚，劫云密布。\n\n林风盘坐在阵法中，感受着天地灵气的狂暴涌入。终于，一道金光冲天而起！\n\n\"成功了！我筑基了！\"\n\n---\n\n## 第十一章 秘境历练\n\n筑基之后的林风，获得了进入秘境历练的资格。\n\n秘境中危机四伏，但也充满了机缘。在秘境深处，他发现了一座上古洞府。\n\n洞府中，一具枯骨旁放着一枚玉简。\n\n\"金丹决！\"\n\n这是一部完整的结丹功法！\n\n---\n\n## 第十二章 结丹之劫\n\n三年后，林风迎来了结丹天劫。\n\n天劫比筑基雷劫强大十倍！林风以凡人之躯，硬抗天劫，最终成功凝结金丹！\n\n从此，他踏入了真正的强者行列！','修仙,玄幻,连载',10,1877,99,32,1,1,3,1,'2026-01-30 16:08:02','2026-01-30 17:30:16'),(36,'都市重生1998','时光旅人','原创','都市','/covers/chongsheng.svg','重生回到1998年，弥补前世遗憾。','# 都市重生1998\n\n## 第一章 重生\n\n陈锋睁开眼，发现自己躺在旧时的房间里。\n\n墙上挂着的日历显示：1998年6月15日。\n\n\"我...重生了？\"\n\n陈锋不敢置信地看着自己的双手——年轻、有力，没有四十岁的沧桑。\n\n---\n\n## 第二章 改变命运\n\n1998年，一个充满机遇的年代。\n\n互联网浪潮即将来临，房地产蓄势待发，股票市场风云变幻。\n\n作为重生者，陈锋知道这一切都意味着什么。\n\n\"这一世，我要让家人过上好日子！\"\n\n---\n\n## 第三章 第一桶金\n\n陈锋利用前世的记忆，在股市中赚到了第一桶金。\n\n十万元，这是他的启动资金。\n\n接下来，他要抓住更大的机遇——互联网！\n\n---\n\n## 简介\n\n前世碌碌无为的陈锋，重生回到1998年。\n\n凭借前世的记忆，他在股市、房地产、互联网等领域大显身手，建立起庞大的商业帝国。\n\n同时，他也弥补了前世的遗憾，守护了心爱的人。','重生,都市,商战',13,4568,345,123,1,1,1,NULL,'2026-01-30 16:08:02','2026-01-30 17:30:16'),(37,'都市重生1998 第二章 互联网浪潮','时光旅人','原创','都市','/covers/chongsheng.svg','陈锋进军互联网行业。','# 都市重生1998 第二章 互联网浪潮\n\n## 第十章 创建公司\n\n1999年，陈锋创建了\"锋芒科技\"。\n\n公司主营网站建设和软件开发，在那个互联网刚刚起步的年代，这是非常有前景的业务。\n\n\"老板，我们的第一单生意成了！\"\n\n员工小张兴奋地跑来报告。\n\n---\n\n## 第十一章 腾讯的启示\n\n陈锋知道，1999年，腾讯正在寻找投资。\n\n他主动联系了马化腾，以一百万的价格获得了腾讯10%的股份。\n\n这一笔投资，在未来将带来万倍回报！\n\n---\n\n## 第十二章 阿里巴巴\n\n2000年，陈锋再次出手，投资了刚成立不久的阿里巴巴。\n\n\"陈总，为什么要投资这些小公司？\"投资人疑惑地问。\n\n陈锋微微一笑：\"因为它们代表着未来。\"\n\n---\n\n历史证明，陈锋的眼光是正确的。','重生,都市,商战',13,3245,234,87,1,1,2,4,'2026-01-30 16:08:02','2026-01-30 17:30:16');
/*!40000 ALTER TABLE `literature` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `message`
--

DROP TABLE IF EXISTS `message`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `message` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'æ¶ˆæ¯ID',
  `sender_id` bigint DEFAULT NULL COMMENT 'å‘é€è€…IDï¼ˆç³»ç»Ÿæ¶ˆæ¯ä¸ºNULLï¼‰',
  `receiver_id` bigint NOT NULL COMMENT 'æŽ¥æ”¶è€…ID',
  `type` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ¶ˆæ¯ç±»åž‹ï¼šSYSTEM-ç³»ç»Ÿï¼ŒCOMMENT-è¯„è®ºï¼ŒLIKE-ç‚¹èµžï¼ŒFOLLOW-å…³æ³¨',
  `title` varchar(200) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'æ¶ˆæ¯æ ‡é¢˜',
  `content` text COLLATE utf8mb4_unicode_ci COMMENT 'æ¶ˆæ¯å†…å®¹',
  `target_id` bigint DEFAULT NULL COMMENT 'å…³è”ç›®æ ‡ID',
  `is_read` tinyint NOT NULL DEFAULT '0' COMMENT 'æ˜¯å¦å·²è¯»ï¼š0-æœªè¯»ï¼Œ1-å·²è¯»',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (`id`),
  KEY `idx_receiver_read` (`receiver_id`,`is_read`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='æ¶ˆæ¯è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `message`
--

LOCK TABLES `message` WRITE;
/*!40000 ALTER TABLE `message` DISABLE KEYS */;
/*!40000 ALTER TABLE `message` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `read_history`
--

DROP TABLE IF EXISTS `read_history`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `read_history` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT 'ç”¨æˆ·ID',
  `literature_id` bigint NOT NULL COMMENT 'ä½œå“ID',
  `read_progress` int DEFAULT '0' COMMENT 'é˜…è¯»è¿›åº¦ï¼ˆç™¾åˆ†æ¯”ï¼‰',
  `last_read_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æœ€åŽé˜…è¯»æ—¶é—´',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_literature` (`user_id`,`literature_id`),
  KEY `idx_user` (`user_id`),
  KEY `idx_last_read` (`last_read_time`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='é˜…è¯»è®°å½•è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `read_history`
--

LOCK TABLES `read_history` WRITE;
/*!40000 ALTER TABLE `read_history` DISABLE KEYS */;
/*!40000 ALTER TABLE `read_history` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user`
--

DROP TABLE IF EXISTS `user`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ç”¨æˆ·ID',
  `username` varchar(50) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'ç”¨æˆ·å',
  `password` varchar(255) COLLATE utf8mb4_unicode_ci NOT NULL COMMENT 'å¯†ç ',
  `nickname` varchar(50) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'æ˜µç§°',
  `email` varchar(100) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'é‚®ç®±',
  `avatar` varchar(255) COLLATE utf8mb4_unicode_ci DEFAULT NULL COMMENT 'å¤´åƒURL',
  `role` varchar(20) COLLATE utf8mb4_unicode_ci NOT NULL DEFAULT 'USER' COMMENT 'è§’è‰²ï¼šUSER-æ™®é€šç”¨æˆ·ï¼ŒADMIN-ç®¡ç†å‘˜',
  `status` tinyint NOT NULL DEFAULT '1' COMMENT 'çŠ¶æ€ï¼š0-ç¦ç”¨ï¼Œ1-æ­£å¸¸',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  `update_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'æ›´æ–°æ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_email` (`email`)
) ENGINE=InnoDB AUTO_INCREMENT=15 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ç”¨æˆ·è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user`
--

LOCK TABLES `user` WRITE;
/*!40000 ALTER TABLE `user` DISABLE KEYS */;
INSERT INTO `user` VALUES (9,'admin','$2b$10$oXT6YhlXN2kw8.ImP6ZMxeRmrhQRo9ATo6yNFT62cZG8VZikpr6pO','你好','','/api/avatars/admin.svg','ADMIN',1,'2026-01-29 22:36:52','2026-01-29 23:08:39'),(10,'writer1','$2b$10$T11pLG3pexZIniWOdw8qI.6N66POvyjspJn.FwO1evVS1o4CpBqpS','作家小王','','/api/avatars/lily.svg','USER',1,'2026-01-29 22:36:52','2026-01-29 23:08:39'),(11,'reader1','$2b$10$T11pLG3pexZIniWOdw8qI.6N66POvyjspJn.FwO1evVS1o4CpBqpS','è¯»è€…å°æŽ','reader1@test.com','/api/avatars/oliver.svg','USER',1,'2026-01-29 22:36:52','2026-01-29 23:08:39'),(12,'poet1','$2b$10$T11pLG3pexZIniWOdw8qI.6N66POvyjspJn.FwO1evVS1o4CpBqpS','è¯—äººå¼ ä¸‰','poet1@test.com','/api/avatars/sophia.svg','USER',1,'2026-01-29 22:36:52','2026-01-29 23:08:39'),(13,'novelist','$2b$10$T11pLG3pexZIniWOdw8qI.6N66POvyjspJn.FwO1evVS1o4CpBqpS','å°è¯´å®¶','novelist@test.com','/api/avatars/lucas.svg','USER',1,'2026-01-29 22:36:52','2026-01-29 23:08:39'),(14,'essayist','$2b$10$T11pLG3pexZIniWOdw8qI.6N66POvyjspJn.FwO1evVS1o4CpBqpS','æ•£æ–‡å®¶','essayist@test.com','/api/avatars/emma.svg','USER',1,'2026-01-29 22:36:52','2026-01-29 23:08:39');
/*!40000 ALTER TABLE `user` ENABLE KEYS */;
UNLOCK TABLES;

--
-- Table structure for table `user_follow`
--

DROP TABLE IF EXISTS `user_follow`;
/*!40101 SET @saved_cs_client     = @@character_set_client */;
/*!50503 SET character_set_client = utf8mb4 */;
CREATE TABLE `user_follow` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `follower_id` bigint NOT NULL COMMENT 'å…³æ³¨è€…ID',
  `followee_id` bigint NOT NULL COMMENT 'è¢«å…³æ³¨è€…ID',
  `create_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT 'åˆ›å»ºæ—¶é—´',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_follower_followee` (`follower_id`,`followee_id`),
  KEY `idx_followee` (`followee_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='ç”¨æˆ·å…³æ³¨è¡¨';
/*!40101 SET character_set_client = @saved_cs_client */;

--
-- Dumping data for table `user_follow`
--

LOCK TABLES `user_follow` WRITE;
/*!40000 ALTER TABLE `user_follow` DISABLE KEYS */;
/*!40000 ALTER TABLE `user_follow` ENABLE KEYS */;
UNLOCK TABLES;
/*!40103 SET TIME_ZONE=@OLD_TIME_ZONE */;

/*!40101 SET SQL_MODE=@OLD_SQL_MODE */;
/*!40014 SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS */;
/*!40014 SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS */;
/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
/*!40111 SET SQL_NOTES=@OLD_SQL_NOTES */;

-- Dump completed on 2026-01-30 19:27:52
