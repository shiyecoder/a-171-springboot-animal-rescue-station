-- ============================================
-- 流浪动物救助驿站管理系统 数据库脚本
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS animal_rescue DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE animal_rescue;

-- ============================================
-- 1. 系统用户表
-- ============================================
DROP TABLE IF EXISTS sys_user;
CREATE TABLE sys_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    nickname VARCHAR(50) COMMENT '昵称',
    avatar VARCHAR(255) COMMENT '头像路径',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-男 2-女',
    phone VARCHAR(20) COMMENT '手机号',
    email VARCHAR(100) COMMENT '邮箱',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ============================================
-- 2. 角色表
-- ============================================
DROP TABLE IF EXISTS sys_role;
CREATE TABLE sys_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '角色ID',
    role_name VARCHAR(50) NOT NULL COMMENT '角色名称',
    role_key VARCHAR(50) NOT NULL UNIQUE COMMENT '角色标识',
    description VARCHAR(200) COMMENT '角色描述',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ============================================
-- 3. 菜单表
-- ============================================
DROP TABLE IF EXISTS sys_menu;
CREATE TABLE sys_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '菜单ID',
    parent_id BIGINT DEFAULT 0 COMMENT '父菜单ID',
    menu_name VARCHAR(50) NOT NULL COMMENT '菜单名称',
    path VARCHAR(200) COMMENT '路由路径',
    component VARCHAR(200) COMMENT '组件路径',
    icon VARCHAR(100) COMMENT '图标',
    sort_order INT DEFAULT 0 COMMENT '排序',
    menu_type TINYINT DEFAULT 1 COMMENT '菜单类型: 1-目录 2-菜单 3-按钮',
    visible TINYINT DEFAULT 1 COMMENT '是否可见: 0-隐藏 1-显示',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='菜单表';

-- ============================================
-- 4. 用户-角色关联表
-- ============================================
DROP TABLE IF EXISTS sys_user_role;
CREATE TABLE sys_user_role (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-角色关联表';

-- ============================================
-- 5. 角色-菜单关联表
-- ============================================
DROP TABLE IF EXISTS sys_role_menu;
CREATE TABLE sys_role_menu (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    role_id BIGINT NOT NULL COMMENT '角色ID',
    menu_id BIGINT NOT NULL COMMENT '菜单ID',
    UNIQUE KEY uk_role_menu (role_id, menu_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色-菜单关联表';

-- ============================================
-- 6. 动物分类表
-- ============================================
DROP TABLE IF EXISTS animal_category;
CREATE TABLE animal_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    sort_order INT DEFAULT 0 COMMENT '排序',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动物分类表';

-- ============================================
-- 7. 动物信息表
-- ============================================
DROP TABLE IF EXISTS animal_info;
CREATE TABLE animal_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '动物ID',
    name VARCHAR(50) NOT NULL COMMENT '动物名称',
    category_id BIGINT COMMENT '分类ID',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0-未知 1-公 2-母',
    age VARCHAR(20) COMMENT '年龄',
    weight DECIMAL(5,2) COMMENT '体重(kg)',
    health_status VARCHAR(200) COMMENT '健康状况',
    character_desc VARCHAR(500) COMMENT '性格描述',
    rescue_story TEXT COMMENT '救助故事',
    image VARCHAR(255) COMMENT '照片路径（封面）',
    video VARCHAR(255) COMMENT '视频路径',
    rescue_time DATETIME COMMENT '救助时间',
    status TINYINT DEFAULT 1 COMMENT '状态: 1-待救助 2-救助中 3-待领养 4-已领养',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='动物信息表';

-- ============================================
-- 8. 救助记录表
-- ============================================
DROP TABLE IF EXISTS rescue_record;
CREATE TABLE rescue_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    animal_id BIGINT COMMENT '动物ID',
    rescuer VARCHAR(50) COMMENT '救助人',
    rescue_time DATETIME COMMENT '救助时间',
    rescue_location VARCHAR(200) COMMENT '救助地点',
    animal_condition VARCHAR(500) COMMENT '动物情况描述',
    treatment VARCHAR(500) COMMENT '处理方式',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='救助记录表';

-- ============================================
-- 9. 领养申请表
-- ============================================
DROP TABLE IF EXISTS adoption_apply;
CREATE TABLE adoption_apply (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '申请ID',
    user_id BIGINT NOT NULL COMMENT '申请人ID',
    animal_id BIGINT NOT NULL COMMENT '动物ID',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(200) COMMENT '居住地址',
    experience VARCHAR(500) COMMENT '养宠经验',
    living_condition VARCHAR(500) COMMENT '居住条件',
    reason VARCHAR(500) COMMENT '领养原因',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-通过 2-驳回',
    audit_opinion VARCHAR(500) COMMENT '审核意见',
    audit_time DATETIME COMMENT '审核时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='领养申请表';

-- ============================================
-- 10. 领养记录表
-- ============================================
DROP TABLE IF EXISTS adoption_record;
CREATE TABLE adoption_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    apply_id BIGINT COMMENT '申请ID',
    user_id BIGINT NOT NULL COMMENT '领养人ID',
    animal_id BIGINT NOT NULL COMMENT '动物ID',
    adoption_time DATETIME COMMENT '领养时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='领养记录表';

-- ============================================
-- 11. 求助帖表
-- ============================================
DROP TABLE IF EXISTS help_post;
CREATE TABLE help_post (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '帖子ID',
    user_id BIGINT NOT NULL COMMENT '发布者ID',
    title VARCHAR(100) NOT NULL COMMENT '标题',
    content TEXT COMMENT '内容',
    location VARCHAR(200) COMMENT '发现地点',
    image VARCHAR(255) COMMENT '图片路径',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-已关闭 1-进行中',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='求助帖表';

-- ============================================
-- 12. 捐赠记录表
-- ============================================
DROP TABLE IF EXISTS donation_record;
CREATE TABLE donation_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    user_id BIGINT COMMENT '捐赠人ID',
    donor_name VARCHAR(50) COMMENT '捐赠人姓名',
    amount DECIMAL(10,2) NOT NULL COMMENT '捐赠金额',
    description VARCHAR(500) COMMENT '捐赠说明',
    donation_time DATETIME COMMENT '捐赠时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='捐赠记录表';

-- ============================================
-- 13. 志愿者申请表
-- ============================================
DROP TABLE IF EXISTS volunteer_apply;
CREATE TABLE volunteer_apply (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '申请ID',
    user_id BIGINT NOT NULL COMMENT '申请人ID',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    specialty VARCHAR(200) COMMENT '特长',
    service_time VARCHAR(200) COMMENT '可服务时间',
    reason VARCHAR(500) COMMENT '申请原因',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-待审核 1-通过 2-驳回',
    audit_opinion VARCHAR(500) COMMENT '审核意见',
    audit_time DATETIME COMMENT '审核时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿者申请表';

-- ============================================
-- 14. 公告通知表
-- ============================================
DROP TABLE IF EXISTS notice;
CREATE TABLE notice (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '公告ID',
    title VARCHAR(100) NOT NULL COMMENT '公告标题',
    content TEXT COMMENT '公告内容',
    status TINYINT DEFAULT 1 COMMENT '状态: 0-下架 1-发布',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告通知表';

-- ============================================
-- 15. 用户反馈表
-- ============================================
DROP TABLE IF EXISTS feedback;
CREATE TABLE feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '反馈ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    title VARCHAR(100) COMMENT '反馈标题',
    content TEXT COMMENT '反馈内容',
    reply TEXT COMMENT '管理员回复',
    reply_time DATETIME COMMENT '回复时间',
    status TINYINT DEFAULT 0 COMMENT '状态: 0-未回复 1-已回复',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- ============================================
-- 初始化数据
-- ============================================

-- 初始化角色数据
INSERT INTO sys_role (id, role_name, role_key, description, create_time) VALUES
(1, '管理员', 'admin', '系统最高权限管理员', '2025-06-15 09:00:00'),
(2, '志愿者', 'volunteer', '注册审核通过后可参与救助', '2025-06-15 09:00:00'),
(3, '普通用户', 'user', '注册即可使用的普通用户', '2025-06-15 09:00:00');

-- 初始化用户数据 (密码都是123456，经MD5加密)
INSERT INTO sys_user (id, username, password, nickname, gender, phone, email, status, create_time) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 1, '13800000001', 'admin@rescue.com', 1, '2025-06-15 09:00:00'),
(2, 'volunteer1', 'e10adc3949ba59abbe56e057f20f883e', '张志愿', 1, '13800000002', 'vol1@rescue.com', 1, '2025-07-20 10:30:00'),
(3, 'volunteer2', 'e10adc3949ba59abbe56e057f20f883e', '李爱心', 2, '13800000003', 'vol2@rescue.com', 1, '2025-08-05 14:20:00'),
(4, 'user1', 'e10adc3949ba59abbe56e057f20f883e', '王小明', 1, '13800000004', 'user1@rescue.com', 1, '2025-08-22 16:45:00'),
(5, 'user2', 'e10adc3949ba59abbe56e057f20f883e', '刘芳芳', 2, '13800000005', 'user2@rescue.com', 1, '2025-09-10 11:15:00'),
(6, 'user3', 'e10adc3949ba59abbe56e057f20f883e', '陈大伟', 1, '13800000006', 'user3@rescue.com', 1, '2025-09-28 09:30:00'),
(7, 'user4', 'e10adc3949ba59abbe56e057f20f883e', '赵丽丽', 2, '13800000007', 'user4@rescue.com', 1, '2025-10-15 13:40:00'),
(8, 'user5', 'e10adc3949ba59abbe56e057f20f883e', '孙健康', 1, '13800000008', 'user5@rescue.com', 1, '2025-11-02 08:20:00'),
(9, 'volunteer3', 'e10adc3949ba59abbe56e057f20f883e', '周善良', 2, '13800000009', 'vol3@rescue.com', 1, '2025-11-18 15:55:00'),
(10, 'user6', 'e10adc3949ba59abbe56e057f20f883e', '吴温暖', 2, '13800000010', 'user6@rescue.com', 1, '2025-12-05 10:10:00');

-- 初始化用户角色关联
INSERT INTO sys_user_role (user_id, role_id) VALUES
(1, 1), (2, 2), (3, 2), (4, 3), (5, 3), (6, 3), (7, 3), (8, 3), (9, 2), (10, 3);

-- 初始化菜单数据
INSERT INTO sys_menu (id, parent_id, menu_name, path, component, icon, sort_order, menu_type, visible, create_time) VALUES
-- 一级菜单
(1, 0, '首页', '/dashboard', 'admin/Dashboard', 'Odometer', 1, 2, 1, '2025-06-15 09:00:00'),
(2, 0, '系统管理', '/system', '', 'Setting', 2, 1, 1, '2025-06-15 09:00:00'),
(3, 0, '动物管理', '/animal', '', 'Cat', 3, 1, 1, '2025-06-15 09:00:00'),
(4, 0, '救助管理', '/rescue', '', 'FirstAidKit', 4, 1, 1, '2025-06-15 09:00:00'),
(5, 0, '领养管理', '/adoption', '', 'House', 5, 1, 1, '2025-06-15 09:00:00'),
(6, 0, '捐赠管理', '/donation', '', 'Present', 6, 1, 1, '2025-06-15 09:00:00'),
(7, 0, '志愿者管理', '/volunteer', '', 'UserFilled', 7, 1, 1, '2025-06-15 09:00:00'),
(8, 0, '社区管理', '/community', '', 'ChatDotRound', 8, 1, 1, '2025-06-15 09:00:00'),
(9, 0, '公告管理', '/notice', '', 'Bell', 9, 1, 1, '2025-06-15 09:00:00'),
-- 系统管理子菜单
(10, 2, '用户管理', '/system/user', 'admin/system/User', 'User', 1, 2, 1, '2025-06-15 09:00:00'),
(11, 2, '角色管理', '/system/role', 'admin/system/Role', 'Stamp', 2, 2, 1, '2025-06-15 09:00:00'),
(12, 2, '菜单管理', '/system/menu', 'admin/system/Menu', 'Menu', 3, 2, 0, '2025-06-15 09:00:00'),
(13, 2, '个人设置', '/system/profile', 'admin/system/Profile', 'UserFilled', 4, 2, 1, '2025-06-15 09:00:00'),
-- 动物管理子菜单
(14, 3, '动物分类', '/animal/category', 'admin/animal/Category', 'Files', 1, 2, 1, '2025-06-15 09:00:00'),
(15, 3, '动物信息', '/animal/info', 'admin/animal/Info', 'Document', 2, 2, 1, '2025-06-15 09:00:00'),
-- 救助管理子菜单
(16, 4, '救助记录', '/rescue/record', 'admin/rescue/Record', 'Notebook', 1, 2, 1, '2025-06-15 09:00:00'),
-- 领养管理子菜单
(17, 5, '领养申请', '/adoption/apply', 'admin/adoption/Apply', 'EditPen', 1, 2, 1, '2025-06-15 09:00:00'),
(18, 5, '领养记录', '/adoption/record', 'admin/adoption/Record', 'List', 2, 2, 1, '2025-06-15 09:00:00'),
-- 捐赠管理子菜单
(19, 6, '捐赠记录', '/donation/record', 'admin/donation/Record', 'Coin', 1, 2, 1, '2025-06-15 09:00:00'),
-- 志愿者管理子菜单
(20, 7, '志愿者申请', '/volunteer/apply', 'admin/volunteer/Apply', 'Checked', 1, 2, 1, '2025-06-15 09:00:00'),
-- 社区管理子菜单
(21, 8, '求助帖管理', '/community/help', 'admin/community/Help', 'ChatLineSquare', 1, 2, 1, '2025-06-15 09:00:00'),
(22, 8, '用户反馈', '/community/feedback', 'admin/community/Feedback', 'Comment', 2, 2, 1, '2025-06-15 09:00:00'),
-- 公告管理子菜单
(23, 9, '公告列表', '/notice/list', 'admin/notice/List', 'Notification', 1, 2, 1, '2025-06-15 09:00:00');

-- 管理员拥有所有菜单权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(1,1),(1,2),(1,3),(1,4),(1,5),(1,6),(1,7),(1,8),(1,9),
(1,10),(1,11),(1,12),(1,13),(1,14),(1,15),(1,16),(1,17),(1,18),(1,19),(1,20),(1,21),(1,22),(1,23);

-- 志愿者权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(2,1),(2,3),(2,4),(2,5),(2,8),(2,13),(2,14),(2,15),(2,16),(2,17),(2,18),(2,21),(2,22);

-- 普通用户权限
INSERT INTO sys_role_menu (role_id, menu_id) VALUES
(3,1),(3,13);

-- 初始化动物分类
INSERT INTO animal_category (id, name, description, sort_order, create_time) VALUES
(1, '猫', '各类猫咪', 1, '2025-06-20 10:00:00'),
(2, '狗', '各类犬只', 2, '2025-06-20 10:00:00'),
(3, '兔子', '各类兔子', 3, '2025-07-15 14:00:00'),
(4, '仓鼠', '各类小型啮齿动物', 4, '2025-08-10 09:00:00'),
(5, '其他', '其他类型动物', 5, '2025-08-10 09:00:00');

-- 初始化动物信息
INSERT INTO animal_info (id, name, category_id, gender, age, weight, health_status, character_desc, rescue_story, rescue_time, status, create_time) VALUES
(1, '小橘', 1, 1, '2岁', 4.50, '健康', '性格温顺，喜欢被抚摸', '在公园角落发现，饥饿瘦弱，经过悉心照料已恢复健康', '2025-07-10 08:30:00', 3, '2025-07-10 09:00:00'),
(2, '大黄', 2, 1, '3岁', 15.00, '健康', '活泼好动，亲近人类', '流浪在小区附近，被志愿者救助回站', '2025-07-25 14:20:00', 3, '2025-07-25 15:00:00'),
(3, '花花', 1, 2, '1岁', 3.20, '需要观察', '胆小但温柔', '在废弃建筑中发现，有轻微皮肤问题，正在治疗中', '2025-08-05 11:00:00', 2, '2025-08-05 12:00:00'),
(4, '旺财', 2, 1, '4岁', 20.00, '健康', '忠诚护主，乖巧听话', '原主人搬迁遗弃，被邻居送到救助站', '2025-08-18 16:30:00', 4, '2025-08-18 17:00:00'),
(5, '咪咪', 1, 2, '6个月', 2.10, '健康', '好奇心强，爱玩耍', '在路边纸箱中发现的小奶猫', '2025-09-02 07:45:00', 3, '2025-09-02 08:00:00'),
(6, '黑豆', 2, 1, '2岁', 12.50, '健康', '稳重温和，适合家养', '从流浪犬收容所转来', '2025-09-15 10:15:00', 3, '2025-09-15 11:00:00'),
(7, '雪球', 1, 2, '1岁半', 3.80, '健康', '高冷但不抗拒抚摸', '在小区垃圾桶附近发现', '2025-10-01 09:00:00', 3, '2025-10-01 10:00:00'),
(8, 'Lucky', 2, 1, '5岁', 18.00, '需要治疗', '性格沉稳，有些忧郁', '被发现时后腿受伤，目前正在康复治疗', '2025-10-20 13:30:00', 2, '2025-10-20 14:00:00'),
(9, '小白', 3, 2, '8个月', 1.50, '健康', '活泼可爱，喜欢跳跃', '在学校附近被发现', '2025-11-05 15:20:00', 3, '2025-11-05 16:00:00'),
(10, '团子', 4, 1, '4个月', 0.05, '健康', '好动活泼', '被遗弃在宠物店门口', '2025-11-18 08:45:00', 3, '2025-11-18 09:00:00'),
(11, '橘子', 1, 1, '3岁', 5.00, '健康', '慵懒贪吃，十分粘人', '在餐馆后巷被发现', '2025-12-01 11:30:00', 3, '2025-12-01 12:00:00'),
(12, '毛毛', 2, 2, '1岁', 8.50, '健康', '温柔亲人，适合有小孩的家庭', '在高速公路服务区被救助', '2025-12-15 09:20:00', 3, '2025-12-15 10:00:00'),
(13, '三花', 1, 2, '2岁', 3.50, '健康', '独立自主，偶尔撒娇', '在居民楼楼道发现', '2026-01-08 14:00:00', 3, '2026-01-08 15:00:00'),
(14, '豆豆', 2, 1, '7个月', 6.00, '健康', '聪明活泼，学习能力强', '被人遗弃在公园长椅旁', '2026-01-22 10:30:00', 1, '2026-01-22 11:00:00'),
(15, '灰灰', 1, 1, '4岁', 4.80, '需要观察', '安静内敛', '从一处拆迁现场被救出', '2026-02-10 16:15:00', 2, '2026-02-10 17:00:00');

-- 初始化救助记录
INSERT INTO rescue_record (id, animal_id, rescuer, rescue_time, rescue_location, animal_condition, treatment, create_time) VALUES
(1, 1, '张志愿', '2025-07-10 08:30:00', '中心公园东侧角落', '饥饿瘦弱，无明显外伤', '送至救助站，提供食物和基础体检', '2025-07-10 09:00:00'),
(2, 2, '李爱心', '2025-07-25 14:20:00', '阳光小区3号楼附近', '身体状况尚可，缺水', '送至救助站洗浴，进行全面体检', '2025-07-25 15:00:00'),
(3, 3, '张志愿', '2025-08-05 11:00:00', '城西废弃仓库', '有皮肤问题，偏瘦', '送至宠物医院治疗皮肤病，后转入救助站', '2025-08-05 12:00:00'),
(4, 4, '周善良', '2025-08-18 16:30:00', '幸福路12号', '身体健康，精神良好', '直接收入救助站，等待领养', '2025-08-18 17:00:00'),
(5, 5, '李爱心', '2025-09-02 07:45:00', '建设大道路边', '幼猫，需要特殊照料', '瓶喂奶粉，保温护理', '2025-09-02 08:00:00'),
(6, 6, '张志愿', '2025-09-15 10:15:00', '市流浪犬收容所', '健康状况良好', '转入救助站，准备领养', '2025-09-15 11:00:00'),
(7, 7, '李爱心', '2025-10-01 09:00:00', '花园小区垃圾桶旁', '毛发凌乱但健康', '清洁美容后入站', '2025-10-01 10:00:00'),
(8, 8, '周善良', '2025-10-20 13:30:00', '环城公路边', '后腿疑似骨折', '紧急送医，进行骨折固定手术', '2025-10-20 14:00:00'),
(9, 9, '张志愿', '2025-11-05 15:20:00', '实验小学后门', '健康活泼', '收入救助站', '2025-11-05 16:00:00'),
(10, 10, '李爱心', '2025-11-18 08:45:00', '乐宠宠物店门口', '状态良好', '收入救助站小型动物区', '2025-11-18 09:00:00'),
(11, 11, '周善良', '2025-12-01 11:30:00', '美食街后巷', '偏胖，其余健康', '控制饮食，入站观察', '2025-12-01 12:00:00'),
(12, 12, '张志愿', '2025-12-15 09:20:00', '京港澳高速服务区', '轻微脱水', '补液后恢复良好', '2025-12-15 10:00:00');

-- 初始化领养申请
INSERT INTO adoption_apply (id, user_id, animal_id, real_name, phone, address, experience, living_condition, reason, status, audit_opinion, audit_time, create_time) VALUES
(1, 4, 1, '王小明', '13800000004', '阳光花园小区12栋3单元', '养过1只猫3年', '三室一厅，有阳台', '非常喜欢猫咪，有充足的时间和经济能力照顾', 1, '审核通过，申请人条件良好', '2025-10-05 10:00:00', '2025-10-01 09:30:00'),
(2, 5, 2, '刘芳芳', '13800000005', '翠湖名苑5号楼', '无养宠经验', '两室一厅', '想养一只狗陪伴生活', 2, '建议先了解养犬注意事项后重新申请', '2025-10-12 14:30:00', '2025-10-08 11:20:00'),
(3, 6, 4, '陈大伟', '13800000006', '书香门第8栋', '养过2只狗', '四室两厅，有院子', '家里有院子，适合大型犬活动', 1, '审核通过，居住条件优秀', '2025-09-05 09:00:00', '2025-09-01 15:40:00'),
(4, 7, 5, '赵丽丽', '13800000007', '和平路28号', '养过猫', '两室一厅', '喜欢小动物', 0, NULL, NULL, '2026-01-15 16:00:00'),
(5, 5, 6, '刘芳芳', '13800000005', '翠湖名苑5号楼', '无养宠经验', '两室一厅', '已经学习了养犬知识，再次申请', 0, NULL, NULL, '2026-02-01 10:30:00'),
(6, 8, 7, '孙健康', '13800000008', '龙腾小区3期', '养过仓鼠', '三室一厅', '想领养一只猫咪', 1, '审核通过', '2026-01-20 11:00:00', '2026-01-18 09:00:00');

-- 初始化领养记录（审核通过后自动生成）
INSERT INTO adoption_record (id, apply_id, user_id, animal_id, adoption_time, create_time) VALUES
(1, 1, 4, 1, '2025-10-05 10:00:00', '2025-10-05 10:00:00'),
(2, 3, 6, 4, '2025-09-05 09:00:00', '2025-09-05 09:00:00'),
(3, 6, 8, 7, '2026-01-20 11:00:00', '2026-01-20 11:00:00');

-- 初始化求助帖
INSERT INTO help_post (id, user_id, title, content, location, status, create_time) VALUES
(1, 4, '公园发现受伤小猫', '在中心公园南门附近发现一只受伤的小猫咪，看起来后腿有伤，无法正常行走，请好心人帮忙救助！', '中心公园南门', 1, '2025-08-15 18:30:00'),
(2, 5, '小区流浪狗需要帮助', '我们小区最近来了一只流浪狗，很亲人但是很瘦，天冷了希望有人能收养它。', '翠湖名苑小区', 0, '2025-09-20 20:15:00'),
(3, 7, '路边发现一窝小奶猫', '在建设路与和平路交叉口的花坛边发现一窝小奶猫，大约4-5只，看起来刚出生不久。', '建设路与和平路交叉口', 1, '2025-10-28 07:45:00'),
(4, 6, '废弃工地有多只流浪猫', '城东废弃工地里有一群流浪猫，至少有七八只，需要救助团队介入。', '城东废弃建筑工地', 1, '2025-11-12 16:20:00'),
(5, 10, '马路中间有受伤的狗', '在新华路看到一只狗被车撞了，急需救助！位置在新华路与民主路交叉口。', '新华路与民主路交叉口', 0, '2025-12-03 12:10:00'),
(6, 8, '学校附近发现被遗弃的兔子', '在实验中学门口发现一只白色兔子，装在一个纸箱里，应该是被人遗弃的。', '实验中学正门', 1, '2026-01-05 14:30:00'),
(7, 4, '天桥下发现流浪猫群', '人民路天桥下聚集了一群流浪猫，冬天很冷，希望志愿者能去看看。', '人民路天桥', 1, '2026-02-08 09:00:00');

-- 初始化捐赠记录
INSERT INTO donation_record (id, user_id, donor_name, amount, description, donation_time, create_time) VALUES
(1, 4, '王小明', 200.00, '希望能帮助到更多流浪动物', '2025-08-01 10:00:00', '2025-08-01 10:00:00'),
(2, 5, '刘芳芳', 500.00, '用于购买猫粮狗粮', '2025-08-20 14:30:00', '2025-08-20 14:30:00'),
(3, 6, '陈大伟', 1000.00, '支持流浪动物救助事业', '2025-09-10 09:15:00', '2025-09-10 09:15:00'),
(4, 7, '赵丽丽', 300.00, '购买驱虫药和疫苗', '2025-09-25 16:40:00', '2025-09-25 16:40:00'),
(5, 8, '孙健康', 150.00, '为流浪动物献爱心', '2025-10-12 11:20:00', '2025-10-12 11:20:00'),
(6, 10, '吴温暖', 800.00, '冬季取暖基金', '2025-11-08 13:50:00', '2025-11-08 13:50:00'),
(7, 4, '王小明', 300.00, '第二次捐赠，持续支持', '2025-12-01 10:30:00', '2025-12-01 10:30:00'),
(8, NULL, '爱心企业(匿名)', 5000.00, '企业公益捐赠', '2025-12-20 09:00:00', '2025-12-20 09:00:00'),
(9, 5, '刘芳芳', 200.00, '新年捐赠', '2026-01-02 08:00:00', '2026-01-02 08:00:00'),
(10, 6, '陈大伟', 600.00, '春节关爱流浪动物', '2026-01-28 10:00:00', '2026-01-28 10:00:00'),
(11, NULL, '匿名好心人', 100.00, '小小爱心', '2026-02-14 15:30:00', '2026-02-14 15:30:00'),
(12, 7, '赵丽丽', 250.00, '希望每只动物都有家', '2026-03-01 09:45:00', '2026-03-01 09:45:00');

-- 初始化志愿者申请
INSERT INTO volunteer_apply (id, user_id, real_name, phone, specialty, service_time, reason, status, audit_opinion, audit_time, create_time) VALUES
(1, 2, '张志愿', '13800000002', '动物护理、急救知识', '周末全天', '热爱动物，希望用自己的专业知识帮助流浪动物', 1, '审核通过，欢迎加入', '2025-07-22 09:00:00', '2025-07-20 10:30:00'),
(2, 3, '李爱心', '13800000003', '摄影、社交媒体运营', '工作日晚上、周末', '擅长摄影，可以帮助拍摄流浪动物照片用于宣传', 1, '审核通过，摄影技能很需要', '2025-08-07 10:00:00', '2025-08-05 14:20:00'),
(3, 9, '周善良', '13800000009', '兽医助理经验', '周末', '有兽医助理工作经验，能帮助照顾受伤动物', 1, '审核通过，专业技能优秀', '2025-11-20 09:00:00', '2025-11-18 15:55:00'),
(4, 4, '王小明', '13800000004', '开车接送', '周六', '有车，可以帮忙接送需要救助的动物', 0, NULL, NULL, '2026-02-20 14:00:00'),
(5, 10, '吴温暖', '13800000010', '文案写作', '工作日晚上', '擅长写文章，可以帮忙写救助故事', 2, '暂时名额已满，可后续再申请', '2026-03-05 10:00:00', '2026-03-01 11:30:00');

-- 初始化公告
INSERT INTO notice (id, title, content, status, create_time) VALUES
(1, '流浪动物救助驿站正式成立', '经过数月的筹备，我们的流浪动物救助驿站正式成立了！我们致力于为流浪动物提供一个温暖的临时家园，帮助它们找到永远的家。欢迎社会各界人士关注和支持我们的工作。', 1, '2025-06-15 09:00:00'),
(2, '夏季领养活动开始', '炎炎夏日，我们推出"为爱领养"活动，目前站内有多只健康可爱的猫猫狗狗等待领养。领养免费，我们会对领养人进行基本的条件审核，确保动物能获得良好的生活环境。', 1, '2025-07-01 10:00:00'),
(3, '志愿者招募通知', '救助驿站现招募志愿者，如果你热爱动物，有爱心有耐心，欢迎加入我们的志愿者团队！无论是日常照料、医疗协助还是宣传推广，都需要你的参与。', 1, '2025-08-15 09:30:00'),
(4, '国庆节假期安排', '国庆假期期间（10月1日至10月7日），救助驿站正常运营，领养申请审核可能略有延迟，请大家理解。节日期间仍有志愿者值班照料动物。', 0, '2025-09-28 14:00:00'),
(5, '冬季流浪动物关爱倡议', '冬天到了，流浪在外的小动物们面临更加恶劣的环境。我们号召大家：不驱赶流浪动物、在安全的地方放置食物和水、发现受伤动物及时联系我们。让我们一起温暖这个冬天。', 1, '2025-11-15 10:00:00'),
(6, '年度工作总结报告', '2025年，我们共救助流浪动物120余只，成功帮助80余只动物找到新家。感谢所有志愿者和爱心人士的支持！2026年我们将继续努力，期待更多人的加入。', 1, '2026-01-10 09:00:00'),
(7, '春季绝育活动通知', '为控制流浪动物数量，我们将于2026年3月开展免费绝育活动，对站内及周边社区的流浪猫犬进行免费绝育手术。详情请关注后续通知。', 1, '2026-02-25 10:30:00');

-- 初始化用户反馈
INSERT INTO feedback (id, user_id, title, content, reply, reply_time, status, create_time) VALUES
(1, 4, '领养流程建议', '建议简化领养流程，目前填写的信息有点多，有些信息感觉不是必须的。', '感谢您的建议！我们会考虑优化领养申请表格，在保证审核质量的同时简化流程。', '2025-09-05 10:00:00', 1, '2025-09-01 14:30:00'),
(2, 5, '网站访问速度', '有时候网站打开比较慢，特别是图片加载的时候。', '已收到反馈，我们正在优化服务器配置和图片压缩策略，会尽快改善。', '2025-10-10 09:30:00', 1, '2025-10-05 11:20:00'),
(3, 7, '希望增加寄养功能', '建议增加临时寄养功能，有些人暂时不能长期领养，但可以提供临时寄养。', NULL, NULL, 0, '2025-11-20 16:45:00'),
(4, 6, '志愿者活动安排', '希望能提前公布志愿者活动安排，方便我们提前协调时间。', '好建议！后续我们会提前一周在公告栏发布活动安排。', '2026-01-15 14:00:00', 1, '2026-01-12 10:00:00'),
(5, 10, '捐赠透明度', '希望能看到更详细的捐赠资金使用情况。', NULL, NULL, 0, '2026-02-18 09:30:00'),
(6, 8, '感谢信', '感谢救助驿站的工作人员和志愿者们，你们辛苦了！领养的雪球在家很健康很开心！', '谢谢您的认可和支持！很高兴雪球在新家过得好，欢迎常来看看其他小动物。', '2026-03-08 11:00:00', 1, '2026-03-05 15:20:00');
