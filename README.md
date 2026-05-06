# Blog CC — 项目运行使用手册

> 面向零基础新手，从环境搭建到功能使用的全流程指南。

---

## 目录

- [1. 项目简介](#1-项目简介)
- [2. 环境准备](#2-环境准备)
  - [2.1 安装 Java 17](#21-安装-java-17)
  - [2.2 安装 Maven](#22-安装-maven)
  - [2.3 安装 MySQL 5.7](#23-安装-mysql-57)
  - [2.4 验证环境](#24-验证环境)
- [3. 项目初始化](#3-项目初始化)
  - [3.1 项目结构一览](#31-项目结构一览)
  - [3.2 创建数据库](#32-创建数据库)
  - [3.3 修改配置文件](#33-修改配置文件)
- [4. 启动项目](#4-启动项目)
  - [4.1 命令行启动](#41-命令行启动)
  - [4.2 在 IntelliJ IDEA 中启动](#42-在-intellij-idea-中启动)
- [5. 功能使用指南](#5-功能使用指南)
  - [5.1 首页浏览](#51-首页浏览)
  - [5.2 注册账号](#52-注册账号)
  - [5.3 登录系统](#53-登录系统)
  - [5.4 撰写文章](#54-撰写文章)
  - [5.5 管理后台概览](#55-管理后台概览)
  - [5.6 用户管理（管理员专属）](#56-用户管理管理员专属)
  - [5.7 角色管理（超级管理员专属）](#57-角色管理超级管理员专属)
  - [5.8 文章管理](#58-文章管理)
  - [5.9 浏览与查看文章](#59-浏览与查看文章)
- [6. 权限体系说明](#6-权限体系说明)
- [7. 常见问题排查](#7-常见问题排查)
- [8. 技术栈清单](#8-技术栈清单)

---

## 1. 项目简介

Blog CC 是一个基于 **Spring Boot 3 + Thymeleaf + Tailwind CSS** 构建的个人博客系统。它采用 Java Web 传统模式（服务端渲染），适合学习 Spring Boot 全栈开发。

**核心功能：**

- 用户注册与登录（Session 会话管理）
- 文章发布、编辑、删除（支持 HTML 富文本）
- 文章列表浏览（支持分页）
- 角色与权限管理（超级管理员 / 管理员 / 普通用户）
- 管理后台（侧边栏导航、数据表格、模态框操作）
- 深色模式 / 浅色模式切换（跟随系统或手动切换）
- 右下角 FAB 快捷操作栏（个人中心、浏览文章、写文章、主题切换）
- 移动端自适应（手机、平板、桌面均可正常使用）

---

## 2. 环境准备

### 2.1 安装 Java 17

本项目要求 **JDK 17** 或更高版本。推荐使用 Eclipse Temurin（开源免费）。

**Windows 安装步骤：**

1. 打开浏览器，访问 https://adoptium.net/download/
2. 选择 **Temurin 17 (LTS)**，操作系统选 **Windows**，架构选 **x64**
3. 下载 `.msi` 安装包，双击运行
4. 安装过程中**勾选 "Set JAVA_HOME variable"** 和 **"Add to PATH"**
5. 一路点击 Next 完成安装

**macOS 安装步骤：**

```bash
# 如果你安装了 Homebrew
brew install openjdk@17

# 配置环境变量（添加到 ~/.zshrc）
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
source ~/.zshrc
```

**Linux (Ubuntu/Debian) 安装步骤：**

```bash
sudo apt update
sudo apt install openjdk-17-jdk
```

---

### 2.2 安装 Maven

**Windows：**

1. 访问 https://maven.apache.org/download.cgi
2. 下载 **Binary zip archive**（如 `apache-maven-3.9.x-bin.zip`）
3. 解压到 `C:\Program Files\apache-maven`
4. 将 `C:\Program Files\apache-maven\bin` 添加到系统环境变量 PATH
   - 右键 "此电脑" → 属性 → 高级系统设置 → 环境变量
   - 在 "系统变量" 中找到 `Path`，双击，新增一条 `C:\Program Files\apache-maven\bin`
   - 点击确定保存

**macOS：**

```bash
brew install maven
```

**Linux：**

```bash
sudo apt install maven
```

---

### 2.3 安装 MySQL

> 本项目使用 MySQL 8.0+ 驱动（兼容 MySQL 5.7+）。

**Windows：**

1. 访问 https://dev.mysql.com/downloads/installer/
2. 下载 `mysql-installer-community-8.0.x.msi`
3. 双击运行，选择 **Developer Default** 安装类型
4. 在配置步骤中设置 **root 密码**（请记住这个密码，比如设为 `password`）
5. 其余步骤保持默认，完成安装

**macOS：**

```bash
brew install mysql
brew services start mysql
```

**Linux：**

```bash
sudo apt install mysql-server
sudo systemctl start mysql
```

---

### 2.4 验证环境

打开**命令行终端**（Windows 按 `Win+R`，输入 `cmd` 回车），依次执行以下命令：

```bash
# 检查 Java 版本（应显示 17.x）
java -version

# 检查 Maven 版本（应显示 3.8+）
mvn -version

# 检查 MySQL（应显示 5.7+ 或 8.0+）
mysql --version
```

三项命令均有正常输出，则环境准备完毕。

---

## 3. 项目初始化

### 3.1 项目结构一览

```
blog_cc/
├── pom.xml                                      # Maven 依赖配置（项目的"配方单"）
├── src/
│   └── main/
│       ├── java/com/blog/
│       │   ├── BlogApplication.java             # 程序入口，运行这个文件即可启动
│       │   ├── common/Result.java               # 统一 API 返回格式
│       │   ├── config/                          # 配置类（分页、密码加密、拦截器）
│       │   ├── interceptor/AuthInterceptor.java # 登录拦截器
│       │   ├── dto/                             # 表单数据对象
│       │   ├── entity/                          # 数据库表对应的实体类
│       │   ├── mapper/                          # 数据库操作接口
│       │   ├── service/                         # 业务逻辑层
│       │   │   └── impl/                        # 业务逻辑实现
│       │   └── controller/                      # 控制器（处理页面请求）
│       └── resources/
│           ├── application.yml                  # 主配置文件（数据库连接等）
│           ├── db/schema.sql                    # 数据库建表脚本
│           └── templates/                       # 前端页面模板（HTML）
│               ├── index.html                   # 首页
│               ├── login.html                   # 登录页
│               ├── register.html                # 注册页
│               ├── posts.html                   # 文章列表页
│               ├── post-detail.html             # 文章详情页
│               ├── profile.html                 # 个人中心
│               ├── editor.html                  # 文章编辑器
│               ├── fab.html                     # FAB 栏 + 深色模式组件
│               └── admin/                       # 管理后台页面
│                   ├── layout.html              # 后台框架布局
│                   ├── dashboard.html           # 控制台首页
│                   ├── users.html               # 用户管理
│                   ├── roles.html               # 角色管理
│                   ├── posts.html               # 文章管理
│                   └── post-editor.html         # 文章编辑器
```

---

### 3.2 创建数据库

**第一步：连接 MySQL**

```bash
# 输入安装时设置的 root 密码
mysql -u root -p
```

**第二步：执行建表脚本**

复制 `src/main/resources/db/schema.sql` 的全部内容，粘贴到 MySQL 命令行中执行。或者使用以下命令直接导入：

```bash
mysql -u root -p < src/main/resources/db/schema.sql
```

> **说明：** 该脚本会自动创建 `blog_cc` 数据库，建立 `role`（角色）、`user`（用户）、`post`（文章）三张表，并预置以下数据：
> - 三个默认角色：Super Admin、Admin、User
> - 一个超级管理员账号：用户名 `admin`，密码 `admin123456`（由 DataInitializer 在应用首次启动时自动创建）

---

### 3.3 修改配置文件

打开 `src/main/resources/application.yml`，修改数据库连接信息：

```yaml
spring:
  datasource:
    # 将 localhost:3306 改为你的 MySQL 地址和端口
    url: jdbc:mysql://localhost:3306/blog_cc?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai
    # 将 root 改为你的 MySQL 用户名
    username: root
    # 将 password 改为你的 MySQL 密码
    password: password
```

> 只需要改 `username` 和 `password` 两行。如果你在安装 MySQL 时设置了其他密码，请在此填入。

**配置项说明：**

| 配置项 | 含义 | 默认值 |
|--------|------|--------|
| `server.port` | 网站访问端口 | `8080` |
| `spring.datasource.url` | 数据库连接地址 | `localhost:3306/blog_cc` |
| `spring.datasource.username` | 数据库用户名 | `root` |
| `spring.datasource.password` | 数据库密码 | `password` |
| `spring.thymeleaf.cache` | 模板缓存（开发时建议关闭） | `false` |

---

## 4. 启动项目

### 4.1 命令行启动

打开终端，进入项目根目录（`blog_cc` 文件夹所在位置），执行：

```bash
# 首次运行会下载依赖，约需 1-3 分钟，之后启动只需几秒
mvn spring-boot:run
```

等待控制台出现以下类似日志，表示启动成功：

```
Started BlogApplication in 3.456 seconds (process running for 4.123)
```

然后打开浏览器，访问 **http://localhost:8080**，即可看到博客首页。

> **停止项目：** 在终端按 `Ctrl + C` 即可。

---

### 4.2 在 IntelliJ IDEA 中启动

如果你使用 IntelliJ IDEA（推荐），按以下步骤操作：

1. **打开项目：** `File` → `Open` → 选择 `blog_cc` 文件夹 → `OK`
2. **等待索引：** IDEA 会自动下载 Maven 依赖并建立索引（右下角进度条），等待完成
3. **定位启动类：** 在左侧项目树中找到 `src/main/java/com/blog/BlogApplication.java`
4. **运行：** 右键 `BlogApplication` → `Run 'BlogApplication'`
5. 控制台出现绿色 `Started` 字样后，访问 http://localhost:8080

---

## 5. 功能使用指南

### 5.1 首页浏览

打开 http://localhost:8080，你将看到：

- **顶部导航栏：** 左侧是网站 Logo，右侧是「登录」和「立即开始」按钮（登录后显示「管理后台」和「退出登录」）
- **Hero 区域：** 大标题「灵感交汇之地」和简介文字
- **最新文章：** 以三列卡片网格展示已发布的文章（初始为空，需要先发布文章）
- **右下角 FAB 栏：** 提供个人中心、浏览文章、主题切换、写文章快捷入口

### 5.2 注册账号

1. 点击右上角 **"Get Started"** 或访问 http://localhost:8080/register
2. 填写表单：
   - **用户名：** 登录用户名（必填，至少 3 个字符）
   - **密码：** 登录密码（必填，至少 6 个字符）
   - **昵称：** 显示昵称（选填）
   - **邮箱：** 电子邮箱（选填）
3. 点击 **「创建账号」** 提交
4. 注册成功后自动跳转到登录页

> 新注册用户默认获得 **普通用户** 角色，只能管理自己的文章。

### 5.3 登录系统

1. 访问 http://localhost:8080/login
2. 输入用户名和密码
3. 点击 **「登录」** 按钮

**预设管理员账号：**

| 用户名 | 密码 | 角色 | 权限 |
|--------|------|------|------|
| `admin` | `admin123456` | 超级管理员 | 全部功能 |

- 管理员登录后自动跳转到管理后台 `/admin`
- 普通用户登录后跳转到首页

### 5.4 撰写文章

1. 登录后，点击右下角 FAB 栏的 **绿色加号按钮**，或点击导航栏中的写文章入口，或访问 http://localhost:8080/new
2. 进入文章编辑器：

   - **大标题输入框：** 输入文章标题
   - **摘要输入框：** 可选的简短摘要，会显示在文章卡片上
   - **内容编辑区：** 支持「编辑」和「预览」两个标签切换
     - **编辑标签：** 在此编写文章正文，支持 HTML 标签
     - **预览标签：** 点击可实时预览渲染效果

3. **右侧边栏：**
   - **状态：** 选择「已发布」或「草稿」
   - **格式提示：** HTML 标签速查表

4. 点击 **「发布」** 按钮提交

**HTML 写作示例：**

```html
<h2>欢迎来到我的博客</h2>

<p>这是我的第一篇文章。在这里分享我的想法和经验。</p>

<blockquote>写作是思想的延伸——弗兰西斯·培根</blockquote>

<h3>代码示例</h3>

<pre><code>public class Hello {
    public static void main(String[] args) {
        System.out.println("Hello, Blog CC!");
    }
}</code></pre>

<p>希望你喜欢这篇文章！</p>
```

### 5.5 管理后台概览

管理员登录后访问 http://localhost:8080/admin：

- **左侧边栏：** 仪表盘 / 用户管理 / 角色管理 / 文章管理 四个导航项
- **移动端：** 左上角汉堡菜单按钮点击展开/收起边栏
- **Dashboard 首页：** 展示用户总数、文章总数、最近发布的文章列表
- **底部用户区：** 显示当前登录用户头像（首字母）和昵称，点击「退出登录」退出

### 5.6 用户管理（管理员专属）

访问 http://localhost:8080/admin/users：

**查看用户列表：**
- 表格展示所有用户的 ID、用户名、昵称、邮箱、角色、状态
- 支持分页浏览，底部有上一页/下一页翻页按钮
- 移动端自动隐藏邮箱和角色列

**添加用户：**
1. 点击右上角 **「添加用户」** 按钮
2. 弹出模态框，填写用户信息
3. 选择角色和状态（启用 / 禁用）
4. 点击 **「保存」**

**编辑用户：**
1. 在用户列表中找到目标用户，点击 **「编辑」**
2. 修改信息（密码留空则保持原密码不变）
3. 点击 **「保存」**

**删除用户：**
- 点击 **「删除」**，弹出确认对话框后确认
- 注意：只有超级管理员可以删除用户，且不能删除自己

### 5.7 角色管理（超级管理员专属）

访问 http://localhost:8080/admin/roles：

- 查看系统中所有角色及其编号
- 添加新角色（需指定 Role Code，如 `ROLE_EDITOR`）
- 编辑已有角色信息
- 三个内置角色（ID 1-3）不可删除，自定义角色可以删除
- 只有超级管理员（admin）可以操作角色管理

### 5.8 文章管理

访问 http://localhost:8080/admin/posts：

- **管理员：** 可以看到所有用户的文章
- **普通用户：** 只能看到自己写的文章
- 每篇文章显示：标题、发布状态（已发布/草稿）、浏览量、发布日期
- 点击 **「编辑」** 进入编辑器修改文章
- 点击 **「删除」** 删除文章（带确认弹窗）
- 点击 **「新建文章」** 创建新文章

### 5.9 浏览与查看文章

**文章列表页：** http://localhost:8080/posts

- 以列表形式展示所有已发布文章
- 每篇文章显示标题、摘要、日期、浏览数
- 支持分页（每页 8 篇）
- 点击任意文章进入详情页

**文章详情页：** http://localhost:8080/posts/{id}

- 精美的排版样式（模拟 Medium 阅读体验）
- 文章标题大字号、加粗
- 摘要以左侧绿色边框 + 斜体展示
- 正文区域支持完整的 HTML 内容渲染：
  - 标题层级（h1-h4）
  - 代码块（深色背景 + 等宽字体）
  - 行内代码（灰色背景 + 红色文字）
  - 引用块（绿色左边框 + 斜体）
  - 图片自适应宽度
  - 列表样式
- 移动端：代码块全宽显示，字体适当缩小
- 底部有返回文章列表的链接

### 5.10 深色模式与 FAB 快捷栏

**深色模式切换：**
- 系统默认跟随浏览器/系统的配色偏好（prefers-color-scheme）
- 点击右下角 FAB 栏的 **月亮/太阳图标** 可手动切换
- 深色模式偏好会保存在浏览器中，下次访问自动生效

**FAB 快捷操作栏：**
- 固定在右下角的悬浮按钮组
- 从上到下依次为：个人中心 → 浏览文章 → 主题切换 → 写文章
- 绿色加号按钮（写文章）为最常用操作，置于最底部便于点击

---

## 6. 权限体系说明

| 操作 | 访客 | 普通用户 | 管理员 | 超级管理员 |
|------|:----:|:----:|:----:|:----:|
| 浏览首页 | ✅ | ✅ | ✅ | ✅ |
| 查看文章列表 | ✅ | ✅ | ✅ | ✅ |
| 查看文章详情 | ✅ | ✅ | ✅ | ✅ |
| 注册账号 | ✅ | — | — | — |
| 登录 | ✅ | ✅ | ✅ | ✅ |
| 写文章 | — | ✅ | ✅ | ✅ |
| 管理自己的文章 | — | ✅ | ✅ | ✅ |
| 管理所有文章 | — | — | ✅ | ✅ |
| 管理用户 | — | — | ✅ | ✅ |
| 管理角色 | — | — | — | ✅ |
| 删除内置角色 | — | — | — | ❌ |

**实现原理：**

- `AuthInterceptor`（登录拦截器）：拦截 `/admin/**` 路径下所有请求，检查 Session 中是否存在 `loginUser`，不存在则重定向到登录页
- `AuthInterceptor.isAdmin()`：根据 `role_id <= 2` 判断是否为管理员
- `AuthInterceptor.isSuperAdmin()`：根据 `role_id == 1` 判断是否为超级管理员
- 各 Controller 方法内部调用上述静态方法做权限校验

---

## 7. 常见问题排查

### Q1: 启动报错 "Communications link failure"

```
com.mysql.cj.jdbc.exceptions.CommunicationsException: Communications link failure
```

**原因：** MySQL 服务未启动，或连接信息配置错误。

**解决步骤：**

1. 确认 MySQL 服务正在运行：
   - **Windows：** 按 `Win+R`，输入 `services.msc`，找到 `MySQL80`（或 `MySQL57`），确保状态为 "正在运行"
   - **macOS：** `brew services list | grep mysql`
   - **Linux：** `sudo systemctl status mysql`

2. 确认 `application.yml` 中的 `username` 和 `password` 正确

3. 确认数据库 `blog_cc` 已创建（执行过 `schema.sql`）

---

### Q2: 启动报错 "Access denied for user"

```
java.sql.SQLException: Access denied for user 'root'@'localhost' (using password: YES)
```

**原因：** 数据库密码错误。

**解决：** 检查 `application.yml` 中 `spring.datasource.password` 是否与 MySQL root 密码一致。

---

### Q3: 页面显示异常 / 样式错乱

**原因：** 浏览器缓存了旧版本的 CSS 文件。

**解决：**
1. 使用 `Ctrl+Shift+R`（macOS: `Cmd+Shift+R`）强制刷新页面
2. 或在浏览器开发者工具中禁用缓存后刷新

---

### Q4: 端口 8080 被占用

```
Port 8080 was already in use.
```

**解决：** 修改 `application.yml` 中的 `server.port` 为其他端口，如 `8081`： 

```yaml
server:
  port: 8081
```

启动后访问 http://localhost:8081

---

### Q5: Maven 下载依赖很慢

**原因：** 默认 Maven 中央仓库在国内访问较慢。

**解决：** 配置阿里云 Maven 镜像。找到 Maven 安装目录下的 `conf/settings.xml`，在 `<mirrors>` 标签内添加：

```xml
<mirror>
    <id>aliyun</id>
    <mirrorOf>central</mirrorOf>
    <name>Aliyun Maven</name>
    <url>https://maven.aliyun.com/repository/public</url>
</mirror>
```

---

### Q6: 忘记 admin 密码怎么办

admin 账号由 `DataInitializer` 在应用首次启动时自动创建。如需重置：

1. 使用 MySQL 客户端连接数据库
2. 删除现有 admin 账号：

```sql
USE blog_cc;
DELETE FROM user WHERE username = 'admin';
```

3. 重启应用，`DataInitializer` 会自动重新创建 admin 账号（用户名：`admin`，密码：`admin123456`）

---

### Q7: 如何查看项目运行日志

日志默认输出在控制台中。主要关注以下关键字：

- `Started BlogApplication` — 启动成功
- `ERROR` — 出现错误，查看后续堆栈信息定位问题
- `DEBUG com.blog` — 项目代码的调试日志（SQL 语句等）

可以在 `application.yml` 中调整日志级别：

```yaml
logging:
  level:
    com.blog: debug      # 项目代码：debug 级别（输出 SQL）
    org.springframework: warn  # Spring 框架：只输出警告和错误
```

---

## 8. 技术栈清单

| 层次 | 技术 | 版本 | 用途 |
|------|------|------|------|
| 语言 | Java | 17 | 后端开发语言 |
| 框架 | Spring Boot | 3.4.5 | 应用框架 |
| ORM | MyBatis Plus | 3.5.9 | 数据库操作 |
| 安全 | spring-security-crypto | 6.x | BCrypt 密码加密 |
| 模板引擎 | Thymeleaf | 3.x | 服务端页面渲染 |
| CSS | Tailwind CSS | 3.4.x (本地编译) | 页面样式 |
| 数据库 | MySQL | 5.7+ / 8.0+ | 数据持久化 |
| 连接池 | HikariCP | 5.x | 数据库连接池（Spring Boot 内置） |
| 构建工具 | Maven | 3.8+ | 项目构建与依赖管理 |

---

## 附录：快速命令备忘

```bash
# 启动项目
mvn spring-boot:run

# 仅编译检查（不启动）
mvn compile

# 打包为 JAR 文件
mvn package -DskipTests

# 运行打包后的 JAR
java -jar target/blog-cc-1.0.0.jar

# 进入 MySQL 命令行
mysql -u root -p

# 查看 MySQL 服务状态（Windows 8.0）
sc query MySQL80
# 或 5.7 版本
sc query MySQL57

# 查看 MySQL 服务状态（Linux）
sudo systemctl status mysql
```

---

> 如有其他问题，请检查控制台错误日志，或在项目中搜索相关关键字定位问题。
