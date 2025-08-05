/*
 Navicat Premium Data Transfer

 Source Server         : UG666的数据库
 Source Server Type    : MySQL
 Source Server Version : 80031
 Source Host           : localhost:3306
 Source Schema         : network_disk

 Target Server Type    : MySQL
 Target Server Version : 80031
 File Encoding         : 65001

 Date: 15/06/2023 11:28:24
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for chat_friend
-- ----------------------------
DROP TABLE IF EXISTS `chat_friend`;
CREATE TABLE `chat_friend`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '聊天记录id',
  `sender_id` int(0) NULL DEFAULT NULL COMMENT '发送者id',
  `receiver_id` int(0) NULL DEFAULT NULL COMMENT '接收者id',
  `content` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '聊天内容',
  `create_time` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '聊天时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_chatFriend_user`(`sender_id`) USING BTREE,
  INDEX `fk_charFriend_toUser`(`receiver_id`) USING BTREE,
  CONSTRAINT `fk_charFriend_toUser` FOREIGN KEY (`receiver_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_chatFriend_user` FOREIGN KEY (`sender_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 11 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_friend
-- ----------------------------
INSERT INTO `chat_friend` VALUES (1, 2, 1, '你nm', '2023-06-08 20:12:50');
INSERT INTO `chat_friend` VALUES (2, 1, 2, '刘志辉', '2023-06-08 20:55:26');
INSERT INTO `chat_friend` VALUES (3, 2, 1, '你好', '2023-06-08 21:21:29');
INSERT INTO `chat_friend` VALUES (4, 2, 1, '你好呀\n', '2023-06-08 21:21:29');
INSERT INTO `chat_friend` VALUES (5, 2, 1, '你是好人', '2023-06-08 21:24:51');
INSERT INTO `chat_friend` VALUES (6, 2, 1, '你是大大的好人\n', '2023-06-08 21:25:00');
INSERT INTO `chat_friend` VALUES (7, 1, 2, '我谢谢你', '2023-06-08 21:27:39');
INSERT INTO `chat_friend` VALUES (8, 2, 1, '刘志辉sb', '2023-06-08 23:09:47');
INSERT INTO `chat_friend` VALUES (9, 2, 1, '刘志辉很短', '2023-06-12 20:14:54');
INSERT INTO `chat_friend` VALUES (11, 2, 1, '刘某人', '2023-06-12 20:36:46');

-- ----------------------------
-- Table structure for chat_record
-- ----------------------------
DROP TABLE IF EXISTS `chat_record`;
CREATE TABLE `chat_record`  (
  `record_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '记录id',
  `room_id` int(0) NULL DEFAULT NULL COMMENT '聊天室id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id',
  `chat_time` datetime(0) NULL DEFAULT NULL COMMENT '聊天时间',
  `chat_content` text CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL COMMENT '聊天内容',
  PRIMARY KEY (`record_id`) USING BTREE,
  INDEX `fk_chatRecord_user`(`user_id`) USING BTREE,
  INDEX `fk_chatrecord_room`(`room_id`) USING BTREE,
  CONSTRAINT `fk_chatrecord_room` FOREIGN KEY (`room_id`) REFERENCES `chat_room` (`room_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_chatRecord_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_record
-- ----------------------------
INSERT INTO `chat_record` VALUES (1, 1, 2, '2023-06-08 16:33:54', '你好');

-- ----------------------------
-- Table structure for chat_room
-- ----------------------------
DROP TABLE IF EXISTS `chat_room`;
CREATE TABLE `chat_room`  (
  `room_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '聊天室id',
  `room_name` varchar(50) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '聊天室名字',
  `create_time` datetime(0) NULL DEFAULT NULL COMMENT '创建时间',
  `creator_id` int(0) NULL DEFAULT NULL COMMENT '聊天室创建者',
  PRIMARY KEY (`room_id`) USING BTREE,
  INDEX `fk_chatRoom_user`(`creator_id`) USING BTREE,
  CONSTRAINT `fk_chatRoom_user` FOREIGN KEY (`creator_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_room
-- ----------------------------
INSERT INTO `chat_room` VALUES (1, '删库1号聊天室', '2023-06-08 16:33:39', 2);

-- ----------------------------
-- Table structure for chat_user
-- ----------------------------
DROP TABLE IF EXISTS `chat_user`;
CREATE TABLE `chat_user`  (
  `chat_room_user_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '聊天室人员们id',
  `room_id` int(0) NULL DEFAULT NULL COMMENT '聊天室id',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '在聊天室的人的id',
  PRIMARY KEY (`chat_room_user_id`) USING BTREE,
  INDEX `fk_chatUser_room`(`room_id`) USING BTREE,
  INDEX `fk_chatUser_user`(`user_id`) USING BTREE,
  CONSTRAINT `fk_chatUser_room` FOREIGN KEY (`room_id`) REFERENCES `chat_room` (`room_id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_chatUser_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of chat_user
-- ----------------------------
INSERT INTO `chat_user` VALUES (1, 1, 2);
INSERT INTO `chat_user` VALUES (2, 1, 1);

-- ----------------------------
-- Table structure for file
-- ----------------------------
DROP TABLE IF EXISTS `file`;
CREATE TABLE `file`  (
  `file_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '文件id，自增',
  `identifier` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT 'md5唯一标识',
  `file_suffix` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '后缀名',
  `file_name` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件原始名称',
  `file_size` bigint(0) NULL DEFAULT NULL COMMENT '文件大小(KB)',
  `file_url` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件对外访问地址',
  `file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件路径',
  `is_dir` tinyint(1) NULL DEFAULT NULL COMMENT '是否为目录（0：不是，1：是）',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间，自动获取',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间，自动更新',
  `upload_time` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件上传时间',
  `is_delete` tinyint(1) NULL DEFAULT 0 COMMENT '是否已删除（0是未删除，1是已删除, 2是彻底删除）',
  `delete_time` varchar(30) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件删除时间',
  `delete_file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '删除后文件的路径',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '用户id,外键关联文件所属用户',
  PRIMARY KEY (`file_id`) USING BTREE,
  INDEX `fk_file_user`(`user_id`) USING BTREE,
  CONSTRAINT `fk_file_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 182 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of file
-- ----------------------------
INSERT INTO `file` VALUES (1, NULL, NULL, '刘志辉', NULL, NULL, '/', 1, '2023-06-02 15:50:24', '2023-06-07 22:09:55', NULL, 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (2, 'c4298c4cabe99d186464b84c388b949a', 'jpg', 'zxc', 1921, '/file/download/20230602/c4298c4cabe99d186464b84c388b949a.jpg', '/', 0, '2023-06-02 15:50:34', '2023-06-01 22:09:55', '2023-06-02 15:50:35', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (5, 'd35931f6b21ec40726ffec78cd2a393f', 'jpg', 'lzl', 176, '/file/download/20230602/d35931f6b21ec40726ffec78cd2a393f.jpg', '/刘志辉', 0, '2023-06-02 15:52:14', '2023-06-07 22:09:55', '2023-06-02 15:52:15', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (171, 'f5c5b5a5adea24a0ec3cfafa3c1283ed', 'png', '第六届新媒体值班表', 14, '/file/download/20230603/f5c5b5a5adea24a0ec3cfafa3c1283ed.png', '/刘志辉', 0, '2023-06-03 10:23:20', '2023-06-07 22:09:55', '2023-06-03 10:23:20', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (172, NULL, NULL, '罗子龙', NULL, NULL, '/刘志辉', 1, '2023-06-03 11:22:01', '2023-06-07 22:09:55', NULL, 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (173, '3c31dcbff0d0f1fb248b89c23160d286', 'jpg', '志愿者dd', 5061, '/file/download/20230603/3c31dcbff0d0f1fb248b89c23160d286.jpg', '/刘志辉/罗子龙', 0, '2023-06-03 11:27:56', '2023-06-07 22:09:55', '2023-06-03 11:27:56', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (174, 'fbf20617f69d6ed791d8f83c4f195fcb', 'docx', '游广java开发工程师简历', 465, '/file/download/20230603/fbf20617f69d6ed791d8f83c4f195fcb.docx', '/', 0, '2023-06-03 22:41:58', '2023-06-07 22:09:55', '2023-06-03 22:41:57', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (175, 'a67d7a68775c39b1ec3dc966c78542c3', 'pdf', '面试', 1083, '/file/download/20230605/a67d7a68775c39b1ec3dc966c78542c3.pdf', '/', 0, '2023-06-05 16:42:46', '2023-06-07 22:09:55', '2023-06-05 16:42:46', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (176, 'a35d83737b149d7655f3ebb0f48035ee', 'xlsx', '大二下学期实训周分组', 11, '/file/download/20230605/a35d83737b149d7655f3ebb0f48035ee.xlsx', '/', 0, '2023-06-05 17:00:20', '2023-06-03 22:09:55', '2023-06-05 17:00:20', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (177, '41753df9226c34efdeee3ca80f805c94', 'ppt', '恒安卫士校企招聘ppt', 14120, '/file/download/20230605/41753df9226c34efdeee3ca80f805c94.ppt', '/', 0, '2023-06-05 17:29:16', '2023-06-07 22:09:55', '2023-06-05 17:29:16', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (178, 'c91bd24dda7e902090a0e90c7600b1a5', 'pptx', 'qwe', 33, '/file/download/20230605/c91bd24dda7e902090a0e90c7600b1a5.pptx', '/', 0, '2023-06-05 19:20:08', '2023-06-07 22:09:55', '2023-06-05 19:20:08', 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (179, NULL, NULL, '有排序了耶', NULL, NULL, '/', 1, '2023-06-08 18:36:25', '2023-06-08 18:36:25', NULL, 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (180, NULL, NULL, '很牛', NULL, NULL, '/有排序了耶', 1, '2023-06-08 18:36:44', '2023-06-08 18:36:44', NULL, 0, NULL, NULL, 2);
INSERT INTO `file` VALUES (182, NULL, NULL, 'asd', NULL, NULL, '/', 1, '2023-06-08 23:17:12', '2023-06-08 23:17:12', NULL, 0, NULL, NULL, 5);

-- ----------------------------
-- Table structure for file_type
-- ----------------------------
DROP TABLE IF EXISTS `file_type`;
CREATE TABLE `file_type`  (
  `file_type_id` int(0) NOT NULL AUTO_INCREMENT,
  `file_extend_name` varchar(25) CHARACTER SET utf8mb3 COLLATE utf8mb3_general_ci NULL DEFAULT NULL COMMENT '文件扩展名',
  `file_type` int(0) NULL DEFAULT NULL COMMENT '文件类型id',
  PRIMARY KEY (`file_type_id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 71 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of file_type
-- ----------------------------
INSERT INTO `file_type` VALUES (1, 'bmp', 1);
INSERT INTO `file_type` VALUES (2, 'jpg', 1);
INSERT INTO `file_type` VALUES (3, 'png', 1);
INSERT INTO `file_type` VALUES (4, 'tif', 1);
INSERT INTO `file_type` VALUES (5, 'gif', 1);
INSERT INTO `file_type` VALUES (6, 'jpeg', 1);
INSERT INTO `file_type` VALUES (7, 'doc', 2);
INSERT INTO `file_type` VALUES (8, 'docx', 2);
INSERT INTO `file_type` VALUES (9, 'docm', 2);
INSERT INTO `file_type` VALUES (10, 'dot', 2);
INSERT INTO `file_type` VALUES (11, 'dotx', 2);
INSERT INTO `file_type` VALUES (12, 'dotm', 2);
INSERT INTO `file_type` VALUES (13, 'odt', 2);
INSERT INTO `file_type` VALUES (14, 'fodt', 2);
INSERT INTO `file_type` VALUES (15, 'ott', 2);
INSERT INTO `file_type` VALUES (16, 'rtf', 2);
INSERT INTO `file_type` VALUES (17, 'txt', 2);
INSERT INTO `file_type` VALUES (18, 'html', 2);
INSERT INTO `file_type` VALUES (19, 'htm', 2);
INSERT INTO `file_type` VALUES (20, 'mht', 2);
INSERT INTO `file_type` VALUES (21, 'xml', 2);
INSERT INTO `file_type` VALUES (22, 'pdf', 2);
INSERT INTO `file_type` VALUES (23, 'djvu', 2);
INSERT INTO `file_type` VALUES (24, 'fb2', 2);
INSERT INTO `file_type` VALUES (25, 'epub', 2);
INSERT INTO `file_type` VALUES (26, 'xps', 2);
INSERT INTO `file_type` VALUES (27, 'xls', 2);
INSERT INTO `file_type` VALUES (28, 'xlsx', 2);
INSERT INTO `file_type` VALUES (29, 'xlsm', 2);
INSERT INTO `file_type` VALUES (30, 'xlt', 2);
INSERT INTO `file_type` VALUES (31, 'xltx', 2);
INSERT INTO `file_type` VALUES (32, 'xltm', 2);
INSERT INTO `file_type` VALUES (33, 'ods', 2);
INSERT INTO `file_type` VALUES (34, 'fods', 2);
INSERT INTO `file_type` VALUES (35, 'ots', 2);
INSERT INTO `file_type` VALUES (36, 'csv', 2);
INSERT INTO `file_type` VALUES (37, 'pps', 2);
INSERT INTO `file_type` VALUES (38, 'ppsx', 2);
INSERT INTO `file_type` VALUES (39, 'ppsm', 2);
INSERT INTO `file_type` VALUES (40, 'ppt', 2);
INSERT INTO `file_type` VALUES (41, 'pptx', 2);
INSERT INTO `file_type` VALUES (42, 'pptm', 2);
INSERT INTO `file_type` VALUES (43, 'pot', 2);
INSERT INTO `file_type` VALUES (44, 'potx', 2);
INSERT INTO `file_type` VALUES (45, 'potm', 2);
INSERT INTO `file_type` VALUES (46, 'odp', 2);
INSERT INTO `file_type` VALUES (47, 'fodp', 2);
INSERT INTO `file_type` VALUES (48, 'otp', 2);
INSERT INTO `file_type` VALUES (49, 'hlp', 2);
INSERT INTO `file_type` VALUES (50, 'wps', 2);
INSERT INTO `file_type` VALUES (51, 'java', 2);
INSERT INTO `file_type` VALUES (52, 'js', 2);
INSERT INTO `file_type` VALUES (53, 'css', 2);
INSERT INTO `file_type` VALUES (54, 'json', 2);
INSERT INTO `file_type` VALUES (55, 'avi', 3);
INSERT INTO `file_type` VALUES (56, 'mp4', 3);
INSERT INTO `file_type` VALUES (57, 'mpg', 3);
INSERT INTO `file_type` VALUES (58, 'mov', 3);
INSERT INTO `file_type` VALUES (59, 'swf', 3);
INSERT INTO `file_type` VALUES (60, 'wav', 4);
INSERT INTO `file_type` VALUES (61, 'aif', 4);
INSERT INTO `file_type` VALUES (62, 'au', 4);
INSERT INTO `file_type` VALUES (63, 'mp3', 4);
INSERT INTO `file_type` VALUES (64, 'ram', 4);
INSERT INTO `file_type` VALUES (65, 'wma', 4);
INSERT INTO `file_type` VALUES (66, 'mmf', 4);
INSERT INTO `file_type` VALUES (67, 'amr', 4);
INSERT INTO `file_type` VALUES (68, 'aac', 4);
INSERT INTO `file_type` VALUES (69, 'flac', 4);
INSERT INTO `file_type` VALUES (70, 'md', 2);
INSERT INTO `file_type` VALUES (71, 'markdown', 2);

-- ----------------------------
-- Table structure for friend
-- ----------------------------
DROP TABLE IF EXISTS `friend`;
CREATE TABLE `friend`  (
  `id` int(0) NOT NULL AUTO_INCREMENT,
  `user_id` int(0) NULL DEFAULT NULL COMMENT '主用户id',
  `to_user_id` int(0) NULL DEFAULT NULL COMMENT '聊天人id',
  `status` tinyint(1) NULL DEFAULT NULL COMMENT '0表示未确认，1表示已确认，2表示已拒绝',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `fk_friend_user`(`user_id`) USING BTREE,
  INDEX `fk_friend_toUser`(`to_user_id`) USING BTREE,
  CONSTRAINT `fk_friend_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT,
  CONSTRAINT `fk_friend_toUser` FOREIGN KEY (`to_user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb3 COLLATE = utf8mb3_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of friend
-- ----------------------------
INSERT INTO `friend` VALUES (1, 1, 2, 1);
INSERT INTO `friend` VALUES (2, 2, 1, 1);
INSERT INTO `friend` VALUES (3, 2, 3, 1);
INSERT INTO `friend` VALUES (4, 3, 2, 1);
INSERT INTO `friend` VALUES (5, 4, 2, 1);
INSERT INTO `friend` VALUES (7, 2, 4, 1);
INSERT INTO `friend` VALUES (8, 2, 5, 0);

-- ----------------------------
-- Table structure for share
-- ----------------------------
DROP TABLE IF EXISTS `share`;
CREATE TABLE `share`  (
  `share_id` int(0) NOT NULL AUTO_INCREMENT COMMENT '共享文件id',
  `status` tinyint(1) NULL DEFAULT NULL COMMENT '共享状态(0：共享中1：已撤销)',
  `share_code` varchar(10) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '共享验证码',
  `share_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '共享开始时间',
  `end_time` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '共享结束时间',
  `share_batch_num` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '共享批次号',
  `user_id` int(0) NULL DEFAULT NULL COMMENT '共享文件的用户id',
  PRIMARY KEY (`share_id`) USING BTREE,
  INDEX `fk_share_user`(`user_id`) USING BTREE,
  CONSTRAINT `fk_share_user` FOREIGN KEY (`user_id`) REFERENCES `user` (`id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of share
-- ----------------------------
INSERT INTO `share` VALUES (7, 0, '924737', '2023-06-02 21:40:20', '2024-12-26 02:15:41', '08e2d5b031864410addaff4ad38fe93e', 2);
INSERT INTO `share` VALUES (8, 0, '041386', '2023-06-14 20:52:14', '2024-12-26 02:15:41', 'cb7132f268bd48c98f0321d50a631b13', 2);

-- ----------------------------
-- Table structure for share_file
-- ----------------------------
DROP TABLE IF EXISTS `share_file`;
CREATE TABLE `share_file`  (
  `share_file_id` int(0) NOT NULL AUTO_INCREMENT,
  `share_batch_num` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '批次号',
  `share_file_path` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '文件共享路径',
  `file_id` int(0) NULL DEFAULT NULL COMMENT '文件id',
  PRIMARY KEY (`share_file_id`) USING BTREE,
  INDEX `fk_share_file`(`file_id`) USING BTREE,
  CONSTRAINT `fk_share_file` FOREIGN KEY (`file_id`) REFERENCES `file` (`file_id`) ON DELETE RESTRICT ON UPDATE RESTRICT
) ENGINE = InnoDB AUTO_INCREMENT = 23 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of share_file
-- ----------------------------
INSERT INTO `share_file` VALUES (21, '08e2d5b031864410addaff4ad38fe93e', '/刘志辉', 5);
INSERT INTO `share_file` VALUES (22, '08e2d5b031864410addaff4ad38fe93e', '/', 1);
INSERT INTO `share_file` VALUES (23, '08e2d5b031864410addaff4ad38fe93e', '/', 2);
INSERT INTO `share_file` VALUES (24, 'cb7132f268bd48c98f0321d50a631b13', '/刘志辉', 5);
INSERT INTO `share_file` VALUES (25, 'cb7132f268bd48c98f0321d50a631b13', '/刘志辉', 171);
INSERT INTO `share_file` VALUES (26, 'cb7132f268bd48c98f0321d50a631b13', '/刘志辉', 172);
INSERT INTO `share_file` VALUES (27, 'cb7132f268bd48c98f0321d50a631b13', '/刘志辉/罗子龙', 173);
INSERT INTO `share_file` VALUES (28, 'cb7132f268bd48c98f0321d50a631b13', '/', 1);
INSERT INTO `share_file` VALUES (29, 'cb7132f268bd48c98f0321d50a631b13', '/', 2);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` int(0) NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `nickname` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '昵称',
  `email` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '电子邮箱',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '密码',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL COMMENT '用户头像地址',
  `create_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) COMMENT '创建时间',
  `update_time` datetime(0) NULL DEFAULT CURRENT_TIMESTAMP(0) ON UPDATE CURRENT_TIMESTAMP(0) COMMENT '更新时间',
  `volume` mediumtext CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '总可用空间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 7 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'UG666', 'ug2003@qq.com', '123', '/user/previewAvatar/avatar.jpg', '2023-05-29 20:43:48', '2023-06-08 21:02:21', '1073741824');
INSERT INTO `user` VALUES (2, 'UG六中六', '2083206548@qq.com', 'qwe', '/user/previewAvatar/1f6340c25f464a0b9aae53dbb0c9be09.jpg', '2023-05-31 16:58:55', '2023-06-03 15:15:43', '1073741824');
INSERT INTO `user` VALUES (3, 'qwe', 'qwe@qq.com', 'qwe', '/user/previewAvatar/avatar.jpg', '2023-06-07 17:56:52', '2023-06-08 21:02:20', NULL);
INSERT INTO `user` VALUES (4, 'qweqq', '1916185279@qq.com', 'qwe', '/user/previewAvatar/avatar.jpg', '2023-06-08 09:13:51', '2023-06-12 08:45:18', NULL);
INSERT INTO `user` VALUES (5, '2955969825@qq.com', '2955969825@qq.com', '123', '/user/previewAvatar/avatar.jpg', '2023-06-08 23:15:03', '2023-06-08 23:15:03', '2147483648');
INSERT INTO `user` VALUES (6, '1841453301@qq.com', '1841453301@qq.com', '1841453301', '/user/previewAvatar/avatar.jpg', '2023-06-09 18:20:13', '2023-06-09 18:20:13', '2097152');
INSERT INTO `user` VALUES (7, '1605146819@qq.com', '1605146819@qq.com', '1605146819zdd', '/user/previewAvatar/avatar.jpg', '2023-06-11 22:12:20', '2023-06-11 22:12:20', '2097152');

SET FOREIGN_KEY_CHECKS = 1;
