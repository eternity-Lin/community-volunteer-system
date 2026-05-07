CREATE DATABASE IF NOT EXISTS community_volunteer DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE community_volunteer;

-- 用户表（管理员和志愿者统一存储）
CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    real_name VARCHAR(50) COMMENT '真实姓名',
    phone VARCHAR(20) COMMENT '联系电话',
    address VARCHAR(200) COMMENT '住址',
    skills VARCHAR(500) COMMENT '技能特长',
    introduction VARCHAR(1000) COMMENT '个人简介',
    role TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0-志愿者，1-管理员',
    total_hours INT NOT NULL DEFAULT 0 COMMENT '累计服务时长（小时）',
    status TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用，1-正常',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- 志愿活动表
CREATE TABLE activity (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    title VARCHAR(200) NOT NULL COMMENT '活动名称',
    location VARCHAR(200) NOT NULL COMMENT '活动地点',
    start_time DATETIME NOT NULL COMMENT '开始时间',
    end_time DATETIME NOT NULL COMMENT '结束时间',
    recruit_num INT NOT NULL DEFAULT 0 COMMENT '招募人数',
    joined_num INT NOT NULL DEFAULT 0 COMMENT '已报名人数',
    content TEXT COMMENT '活动详情',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-未开始，1-进行中，2-已结束，3-已下架',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='志愿活动表';

-- 活动报名记录表
CREATE TABLE activity_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-已报名，1-已签到，2-已取消',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
    UNIQUE KEY uk_user_activity (user_id, activity_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='活动报名记录表';

-- 服务记录表（时长审核）
CREATE TABLE service_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    activity_id BIGINT NOT NULL COMMENT '活动ID',
    service_hours INT NOT NULL DEFAULT 0 COMMENT '服务时长（小时）',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核，1-已通过，2-已驳回',
    remark VARCHAR(500) COMMENT '备注说明',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='服务记录表';

-- 初始化数据

-- 管理员账号 admin / 123456
INSERT INTO user (id, username, password, real_name, phone, role, status) VALUES
(1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', '13800138000', 1, 1);

-- 志愿者账号 volunteer01 / 123456, volunteer02 / 123456
INSERT INTO user (id, username, password, real_name, phone, address, skills, introduction, role, total_hours, status) VALUES
(2, 'volunteer01', 'e10adc3949ba59abbe56e057f20f883e', '张三', '13900139001', '阳光小区1号楼101', '急救护理、心理疏导', '热心公益，有3年志愿服务经验', 0, 12, 1),
(3, 'volunteer02', 'e10adc3949ba59abbe56e057f20f883e', '李四', '13900139002', '幸福花园3号楼502', '摄影、文案写作', '喜欢记录美好瞬间，擅长文字工作', 0, 8, 1);

-- 志愿活动数据
INSERT INTO activity (id, title, location, start_time, end_time, recruit_num, joined_num, content, status) VALUES
(1, '社区环保清洁行动', '阳光小区中心广场', '2026-05-10 09:00:00', '2026-05-10 12:00:00', 20, 5, '清理小区公共区域垃圾，美化居住环境。提供清洁工具和手套。', 0),
(2, '关爱老人志愿服务', '社区养老服务中心', '2026-05-12 14:00:00', '2026-05-12 17:00:00', 10, 3, '陪伴老人聊天、读报，协助老人进行简单的康复活动。', 0),
(3, '儿童节文艺汇演协助', '社区文化活动中心', '2026-05-30 08:00:00', '2026-05-30 18:00:00', 15, 8, '协助布置场地、维持秩序、摄影记录等。', 0),
(4, '社区安全巡逻', '阳光小区及周边', '2026-05-15 19:00:00', '2026-05-15 21:00:00', 8, 8, '协助社区进行晚间安全巡逻，排查安全隐患。', 0),
(5, '爱心义卖活动', '社区商业街', '2026-04-20 09:00:00', '2026-04-20 16:00:00', 12, 10, '组织义卖活动，筹集善款帮助困难家庭。', 2);

-- 活动报名记录
INSERT INTO activity_record (id, user_id, activity_id, status) VALUES
(1, 2, 1, 0),
(2, 2, 2, 0),
(3, 3, 1, 0),
(4, 3, 3, 0),
(5, 2, 5, 1);

-- 服务记录（时长审核）
INSERT INTO service_record (id, user_id, activity_id, service_hours, status, remark) VALUES
(1, 2, 5, 7, 1, '义卖活动全程参与'),
(2, 3, 5, 7, 1, '义卖活动全程参与'),
(3, 2, 1, 3, 0, '环保清洁活动参与');
