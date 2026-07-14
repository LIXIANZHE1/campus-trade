# 校园二手交易平台

一个基于 Spring Boot 3 开发的校园二手交易后端 API 系统，支持用户注册登录、商品发布浏览、订单状态流转。

## 技术栈

| 技术 | 版本 | 用途 |
|------|------|------|
| Java | 17 | 开发语言 |
| Spring Boot | 3.2.0 | 应用框架 |
| MyBatis-Plus | 3.5.5 | ORM 框架 |
| MySQL | 8.0 | 关系数据库 |
| JWT | 0.12.3 | 用户认证 |
| Lombok | 1.18.30 | 代码简化 |
| Knife4j | 4.3.0 | API 文档 |

## 功能模块

### 用户模块
- 注册 / 登录（BCrypt 密码加密）
- JWT 无状态认证
- 拦截器 + ThreadLocal 传递用户上下文

### 商品模块
- 发布商品（需登录）
- 下架商品（仅限发布者）
- 浏览在售商品列表
- 关键词搜索 + 分类筛选 + 分页

### 订单模块（状态机）
- 买家下单 → PENDING
- 卖家确认 → CONFIRMED
- 买家收货 → COMPLETED
- 任意一方取消 → CANCELLED（自动恢复商品为在售）
- 事务保证下单原子性（创建订单 + 更新商品状态）

## 数据库设计

```
user (用户表)
  id, username, password(BCrypt), phone, role

product (商品表)
  id, title, description, price, category, status(0=在售/1=已售/2=下架), seller_id

trade_order (订单表)
  id, product_id, buyer_id, seller_id, status(PENDING/CONFIRMED/COMPLETED/CANCELLED)
```

## API 接口

### 用户
| 方法 | 路径 | 说明 | 需登录 |
|------|------|------|--------|
| POST | /api/user/register | 注册 | ❌ |
| POST | /api/user/login | 登录 | ❌ |
| GET | /api/user/me | 个人信息 | ✅ |

### 商品
| 方法 | 路径 | 说明 | 需登录 |
|------|------|------|--------|
| GET | /api/product/list | 在售商品列表 | ❌ |
| GET | /api/product/search | 搜索商品 | ❌ |
| GET | /api/product/{id} | 商品详情 | ❌ |
| POST | /api/product/publish | 发布商品 | ✅ |
| PUT | /api/product/{id}/off-shelf | 下架商品 | ✅ |
| GET | /api/product/my | 我的商品 | ✅ |

### 订单
| 方法 | 路径 | 说明 | 需登录 |
|------|------|------|--------|
| POST | /api/order/place/{productId} | 下单 | ✅ |
| PUT | /api/order/{id}/confirm | 卖家确认 | ✅ |
| PUT | /api/order/{id}/complete | 确认收货 | ✅ |
| PUT | /api/order/{id}/cancel | 取消订单 | ✅ |
| GET | /api/order/my | 我买到的 | ✅ |
| GET | /api/order/my-sales | 我卖出的 | ✅ |

## 快速启动

### 环境要求
- JDK 17+
- MySQL 8.0+
- Maven 3.6+

### 步骤
```bash
# 1. 克隆项目
git clone https://github.com/你的用户名/campus-trade.git
cd campus-trade

# 2. 创建数据库（MySQL 命令行）
mysql -u root -p -e "CREATE DATABASE campus_trade DEFAULT CHARACTER SET utf8mb4;"

# 3. 修改 application.yml 中的数据库密码

# 4. 启动
mvn spring-boot:run

# 5. 访问
# 后端接口：http://localhost:8080
# 前端页面：http://localhost:8080/index.html
```

### 建表 SQL
```sql
USE campus_trade;

CREATE TABLE user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(200) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) DEFAULT 'USER',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE product (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    category VARCHAR(50),
    status TINYINT DEFAULT 0,
    seller_id BIGINT NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (seller_id) REFERENCES user(id)
);

CREATE TABLE trade_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    product_id BIGINT NOT NULL,
    buyer_id BIGINT NOT NULL,
    seller_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (product_id) REFERENCES product(id),
    FOREIGN KEY (buyer_id) REFERENCES user(id),
    FOREIGN KEY (seller_id) REFERENCES user(id)
);
```

## 项目结构
```
src/main/java/com/library/
├── CampusTradeApplication.java    # 启动类
├── entity/          # 实体类
│   ├── User.java
│   ├── Product.java
│   └── Order.java
├── dto/             # 数据传输对象
│   ├── AuthRequest.java
│   └── ProductRequest.java
├── mapper/          # 数据访问层
│   ├── UserMapper.java
│   ├── ProductMapper.java
│   └── OrderMapper.java
├── service/         # 业务逻辑层
│   ├── UserService.java / impl
│   ├── ProductService.java / impl
│   └── OrderService.java / impl
├── controller/      # 控制器层
│   ├── UserController.java
│   ├── ProductController.java
│   └── OrderController.java
├── interceptor/     # JWT 拦截器
├── config/          # 配置类
└── util/            # 工具类
```
