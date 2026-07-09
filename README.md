# 📚 图书管理系统 — Java 客户端/服务端架构

一个完整的 **C/S 架构** 图书管理系统，基于 Java Swing + Socket + JDBC (MySQL)。

---

## 🏗 系统架构

```
┌─────────────────────────┐        ┌─────────────────────────┐
│      📖 客户端 (Client)  │  TCP   │    🖥 服务端 (Server)    │
│                         │ ◄────► │                         │
│  UI/MainFrame.java      │ Object │  LibraryServer.java     │
│  UI/AddFrame.java       │ Stream │  ClientHandler.java     │
│  UI/ChangeFrame.java    │        │  BookService.java       │
│  UI/SearchFrame.java    │        │                         │
│  UI/DeleteFrame.java    │        │        │                │
│  client/LibraryClient   │        │        ▼                │
└─────────────────────────┘        │  ┌──────────┐           │
                                   │  │ dbConnect │           │
                                   │  │ DataConnect│          │
                                   │  └─────┬────┘           │
                                   │        ▼                │
                                   │   ┌─────────┐           │
                                   │   │  MySQL   │           │
                                   │   │ library  │           │
                                   │   └─────────┘           │
                                   └─────────────────────────┘
```

## 📁 项目结构

```
TestJava/
├── README.md                       # 项目开发文档
├── TestConnection.java             # 客户端-服务端连通性测试
├── TestDBDirect.java               # 数据库直连测试
├── booklist.txt                    # 图书数据文本导出（每次写操作自动更新）
├── start-server.bat                # Windows 服务端一键编译+启动脚本
├── start-client.bat                # Windows 客户端一键编译+启动脚本
│
├── sql/
│   └── init_database.sql           # 数据库初始化脚本（建库 + 建表 + 10条示例数据）
│
├── src/
│   ├── common/                     # 客户端与服务端共享模块
│   │   ├── Book.java               # 图书实体 (Serializable)
│   │   ├── Command.java            # 通信命令枚举（9种命令）
│   │   ├── Request.java            # 请求对象 (Serializable)
│   │   └── Response.java           # 响应对象 (Serializable)
│   │
│   ├── server/                     # 服务端模块
│   │   ├── LibraryServer.java      # 服务端主程序（线程池 + ServerSocket）
│   │   ├── ClientHandler.java      # 客户端连接处理器（每个连接一个线程）
│   │   └── BookService.java        # 图书业务逻辑 + 数据库CRUD + 文件导出
│   │
│   ├── client/                     # 客户端通信模块
│   │   └── LibraryClient.java      # Socket客户端（封装全部网络通信）
│   │
│   ├── UI/                         # 客户端图形界面模块 (Swing)
│   │   ├── MainFrame.java          # 主界面（连接面板 + 图书表格 + 操作按钮 + 状态栏）
│   │   ├── AddFrame.java           # 添加图书对话框
│   │   ├── ChangeFrame.java        # 修改图书对话框（双击表格行也可打开）
│   │   ├── SearchFrame.java        # 查找图书对话框（支持书名/作者/ID三种模式）
│   │   └── DeleteFrame.java        # 删除图书对话框（搜索后选择删除）
│   │
│   ├── dbConnect/
│   │   └── DataConnect.java        # 数据库连接工具类（JDBC）
│   │
│   └── lib/
│       └── mysql-connector-j-8.0.33.jar   # MySQL JDBC 驱动
│
└── .idea/                          # IntelliJ IDEA 项目配置
```

## 🚀 快速开始

### 环境要求

| 组件 | 版本要求 |
|------|---------|
| JDK | 8 或更高（项目配置为 openjdk-25） |
| MySQL | 5.x 或 8.x |
| MySQL Connector | 8.0.33（已内置于 `src/lib/`） |

### 第一步：初始化数据库

```bash
# 登录 MySQL
mysql -u root -p

# 执行初始化脚本
source sql/init_database.sql;
```

数据库配置默认值（可在 `src/dbConnect/DataConnect.java` 修改）：

| 配置项 | 默认值 |
|--------|--------|
| 主机 | localhost |
| 端口 | 3306 |
| 数据库 | library |
| 用户名 | root |
| 密码 | 123456 |
| 字符集 | utf8mb4 |

### 第二步：启动服务端

**方式一：使用批处理脚本（Windows）**
```bash
start-server.bat
```

**方式二：手动编译运行**
```bash
# 编译
javac -cp "src/lib/mysql-connector-j-8.0.33.jar" -d out/production/TestJava src/server/*.java src/dbConnect/*.java src/common/*.java

# 运行（默认端口 8888）
java -cp "out/production/TestJava;src/lib/mysql-connector-j-8.0.33.jar" server.LibraryServer

# 或指定端口
java -cp "out/production/TestJava;src/lib/mysql-connector-j-8.0.33.jar" server.LibraryServer 9999
```

服务端启动成功界面：
```
╔══════════════════════════════════════════════╗
║       📚 图书管理系统 — 服务端已启动         ║
║       监听端口: 8888                         ║
║       等待客户端连接...                      ║
╚══════════════════════════════════════════════╝
```

### 第三步：启动客户端

**方式一：使用批处理脚本（Windows）**
```bash
start-client.bat
```

**方式二：手动编译运行**
```bash
# 编译
javac -d out/production/TestJava src/UI/*.java src/client/*.java src/common/*.java

# 运行
java -cp "out/production/TestJava" UI.MainFrame
```

客户端启动后：
1. 确认服务端地址和端口（默认 localhost:8888）
2. 点击 **「🔗 连接服务器」**
3. 连接成功后自动加载图书列表

## 🎯 功能说明

### 客户端功能

| 功能 | 说明 |
|------|------|
| ➕ 添加图书 | 录入书名、作者、价格、ISBN、出版社、库存数量 |
| 🗑 删除图书 | 打开删除窗口，按书名或ID搜索后选中删除（带确认提示） |
| ✏ 修改信息 | 选中表格行后点击修改（或双击行），弹出修改对话框 |
| 🔍 查找图书 | 支持按书名模糊查询、按作者模糊查询、按ID精确查询 |
| 🔄 刷新列表 | 重新从服务端加载全部数据 |
| 🔗 连接/断开 | 连接或断开与服务端的Socket连接 |

### 服务端特性

- **线程池架构**：使用 `CachedThreadPool`，每个客户端连接分配独立线程处理
- **原子计数器**：`AtomicInteger` 为每个客户端分配唯一ID，线程安全
- **双重持久化**：数据同时写入 MySQL 数据库和本地 `booklist.txt` 文本文件（CSV格式，UTF-8编码）
- **优雅关闭**：`volatile` 标志位支持安全停机

### 通信协议

采用 Java 原生序列化对象通过 TCP Socket 传输：

```
客户端                              服务端
  │                                   │
  │  ── Request(command, data) ──►   │
  │                                   │  processRequest()
  │  ◄── Response(success, msg) ──   │
  │                                   │
```

**支持的命令 (Command枚举)**:

| 命令 | 说明 |
|------|------|
| `ADD` | 新增图书 |
| `DELETE` | 按ID删除图书 |
| `DELETE_BY_NAME` | 按书名精确匹配删除 |
| `UPDATE` | 修改图书信息 |
| `SEARCH_ALL` | 查询全部图书 |
| `SEARCH_BY_ID` | 按ID精确查询 |
| `SEARCH_BY_NAME` | 按书名模糊查询 (LIKE %keyword%) |
| `SEARCH_BY_AUTHOR` | 按作者模糊查询 (LIKE %keyword%) |
| `EXIT` | 通知服务端关闭客户端连接 |

### 数据库表结构

```sql
CREATE TABLE book (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    bookname   VARCHAR(200) NOT NULL,
    author     VARCHAR(100) NOT NULL,
    price      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    isbn       VARCHAR(20) DEFAULT '',
    publisher  VARCHAR(100) DEFAULT '',
    quantity   INT NOT NULL DEFAULT 1
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```

## 🧪 测试

项目包含两个独立测试类，位于根目录：

| 测试文件 | 说明 |
|---------|------|
| `TestConnection.java` | 测试客户端-服务端完整通信链路（连接 → 查询 → 打印结果） |
| `TestDBDirect.java` | 测试数据库直连（验证 MySQL 连接和 `DataConnect` 配置） |

运行方式：
```bash
# 数据库直连测试
javac -cp "src/lib/mysql-connector-j-8.0.33.jar" TestDBDirect.java src/dbConnect/*.java
java -cp ".;src/lib/mysql-connector-j-8.0.33.jar;src" TestDBDirect

# 客户端-服务端通信测试（需先启动服务端）
javac -d out/production/TestJava TestConnection.java src/client/*.java src/common/*.java
java -cp "out/production/TestJava" TestConnection
```

## ⚠ 常见问题

**Q: 客户端连接失败？**
- 确认服务端已启动
- 检查端口是否被防火墙阻止
- 确认地址和端口号正确

**Q: 服务端启动报数据库连接失败？**
- 确认 MySQL 服务已启动
- 检查 `DataConnect.java` 中的用户名密码是否正确
- 确认 `library` 数据库已创建（执行 `sql/init_database.sql`）

**Q: 中文乱码？**
- 数据库连接URL已设置 `useUnicode=true&characterEncoding=UTF-8`
- 数据库字符集为 `utf8mb4`
- 批处理脚本已设置 `chcp 65001`（UTF-8 代码页）

**Q: 加载图书列表失败？**
- 检查客户端 UI 弹出的错误提示，按提示排查 MySQL 服务、数据库是否存在、用户名密码是否正确
- 运行 `TestDBDirect` 验证数据库连接

## 📄 许可证

本项目仅用于学习交流。
