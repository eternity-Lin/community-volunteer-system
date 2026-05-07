# 社区志愿者服务管理系统

## 技术栈

- 后端：Java 17、SpringBoot 3.0.5、MyBatis-Plus、MySQL 8.0、Maven、Lombok
- 前端：Vue3 + Element Plus、Axios、Vite
- 数据库：MySQL 8.0

## 项目结构

```
community-volunteer-system/
├── volunteer-server/          # 后端项目
│   ├── src/main/java/         # Java源码
│   ├── src/main/resources/    # 配置文件
│   └── pom.xml                # Maven配置
├── volunteer-web/             # 前端项目
│   ├── src/                   # 源码
│   ├── package.json           # 依赖配置
│   └── vite.config.js         # Vite配置
├── database.sql               # 数据库脚本
└── README.md                  # 说明文档
```

## 快速启动

### 1. 数据库准备

1. 安装 MySQL 8.0
2. 执行 `database.sql` 脚本创建数据库和初始化数据

```bash
mysql -u root -p < database.sql
```

### 2. 启动后端

1. 确保已安装 Java 17 和 Maven
2. 进入 `volunteer-server` 目录
3. 修改 `src/main/resources/application.yml` 中的数据库连接信息
4. 运行：

```bash
mvn spring-boot:run
```

后端默认运行在 http://localhost:8080

### 3. 启动前端

1. 确保已安装 Node.js（建议 18+）
2. 进入 `volunteer-web` 目录
3. 运行：

```bash
npm install
npm run dev
```

前端默认运行在 http://localhost:3000

## 测试账号

- 管理员：admin / 123456
- 志愿者：volunteer01 / 123456
- 志愿者：volunteer02 / 123456

## 核心功能

### 管理员
- 系统概览统计
- 志愿者管理（查看、编辑、启用/禁用）
- 活动管理（发布、编辑、下架、删除）
- 报名记录查看
- 服务时长审核

### 志愿者
- 注册/登录
- 查看志愿活动
- 在线报名/取消报名
- 查看个人报名记录
- 查看服务记录和累计时长
- 个人信息管理
- 修改密码

## 数据逻辑

- 活动满员自动禁止报名
- 已结束/已下架活动无法报名
- 服务时长需管理员审核通过后计入累计时长
- 双角色权限严格分离
