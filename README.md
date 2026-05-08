# Everything 文件搜索引擎 🔍

一个高性能的文件索引和搜索系统，类似 Everything 工具，提供 Web 界面和 REST API。

![Everything](https://img.shields.io/badge/Everything-File%20Search-brightgreen)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green)
![React](https://img.shields.io/badge/React-18.2-blue)
![TypeScript](https://img.shields.io/badge/TypeScript-5.0-blue)

## ✨ 功能特性

### 核心功能
- 🚀 **毫秒级搜索**: 使用内存索引，支持百万级文件毫秒响应
- 🔄 **实时监听**: 自动监听文件系统变化，实时更新索引
- 🌐 **Web界面**: 现代化响应式界面，即开即用
- 📡 **REST API**: 完整的 API 接口，方便集成和扩展
- 🎯 **多种搜索**: 支持名称、扩展名、路径、大小等搜索方式
- ⌨️ **键盘导航**: 支持完整的键盘快捷键操作

### 性能特性
- **并发索引**: 16核心线程并发处理
- **读写分离**: ReadWriteLock 优化并发读性能
- **多级索引**: 路径、名称、扩展名、大小四级索引
- **内存优化**: 高效数据结构，内存占用低

## 🚀 快速开始

### 环境要求
- Java 17+
- Node.js 18+
- Maven 3.9+

### 1. 启动后端服务

```bash
# 进入后端目录
cd src/main/java/com/filesystem/everything

# 编译项目（需要Maven）
mvn clean install

# 运行Spring Boot应用
mvn spring-boot:run

# 或者打包后运行
mvn package
java -jar target/everything-1.0.0.jar
```

后端服务将在 `http://localhost:8080` 启动。

### 2. 启动前端开发服务器

```bash
# 进入前端目录
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev
```

前端应用将在 `http://localhost:3000` 启动。

### 3. 访问应用

打开浏览器访问 `http://localhost:3000`

## 📖 使用指南

### Web界面使用

#### 基础搜索
在搜索框输入关键词即可实时搜索：
- 输入文件名搜索
- 输入扩展名搜索（如 `.txt`, `.java`）
- 输入路径关键词搜索

#### 筛选和排序
使用顶部筛选栏：
- 按名称、大小、修改时间、路径排序
- 点击排序按钮切换升序/降序

#### 文件操作
- **勾选文件**: 点击文件左侧复选框
- **复制路径**: 悬停文件行，点击复制图标
- **打开位置**: 悬停文件行，点击外部链接图标

#### 键盘快捷键
- `Enter`: 执行搜索
- `Escape`: 清空搜索
- `↑/↓`: 浏览结果
- `Ctrl+A`: 全选

### API 接口

#### 基础搜索
```bash
GET /api/search?q=filename&page=0&pageSize=100
```

#### 按扩展名搜索
```bash
GET /api/search/extension/java
```

#### 按路径搜索
```bash
GET /api/search/path?path=C:/test&limit=100
```

#### 按大小搜索
```bash
GET /api/search/size?minSize=1024&maxSize=1048576&limit=100
```

#### 高级搜索
```bash
POST /api/search/advanced
Content-Type: application/json

{
  "name": "document",
  "extension": "txt",
  "path": "C:/test",
  "minSize": 1024,
  "maxSize": 10485760,
  "isDirectory": false,
  "page": 0,
  "pageSize": 100
}
```

#### 获取索引状态
```bash
GET /api/status
```

#### 重建索引
```bash
POST /api/index/rebuild
```

## 🏗️ 项目结构

```
filesystem/
├── src/main/java/com/filesystem/everything/  # Spring Boot后端
│   ├── config/
│   │   └── AsyncConfig.java                 # 异步线程池配置
│   ├── core/
│   │   ├── FileIndex.java                   # 核心索引结构
│   │   └── FileIndexer.java                 # 文件索引器
│   ├── controller/
│   │   └── FileSearchController.java        # REST API控制器
│   ├── model/
│   │   ├── FileEntry.java                  # 文件条目模型
│   │   ├── SearchResult.java              # 搜索结果模型
│   │   └── IndexStatus.java               # 索引状态模型
│   └── service/
│       ├── FileSearchService.java         # 搜索服务
│       └── FileIndexerService.java        # 索引管理服务
├── frontend/                               # React前端
│   ├── src/
│   │   ├── components/                    # UI组件
│   │   │   ├── SearchBox/                # 搜索框组件
│   │   │   ├── ResultList/              # 结果列表组件
│   │   │   ├── FilterBar/               # 筛选栏组件
│   │   │   └── StatusBar/               # 状态栏组件
│   │   ├── hooks/                        # 自定义Hooks
│   │   │   ├── useSearch.ts             # 搜索Hook
│   │   │   └── useDebounce.ts           # 防抖Hook
│   │   ├── services/
│   │   │   └── api.ts                   # API服务
│   │   ├── stores/
│   │   │   └── searchStore.ts           # 状态管理
│   │   ├── types/
│   │   │   └── index.ts                 # 类型定义
│   │   ├── App.tsx                      # 主应用
│   │   └── main.tsx                     # 入口文件
│   ├── package.json                      # 前端依赖
│   └── vite.config.ts                    # Vite配置
├── .trae/documents/                       # 项目文档
│   ├── PRD.md                            # 产品需求文档
│   └── TECH_ARCHITECTURE.md             # 技术架构文档
└── README.md                              # 项目说明
```

## 🔧 配置说明

### 后端配置

编辑 `src/main/resources/application.yml`:

```yaml
server:
  port: 8080

index:
  root-paths:
    - "C:/"      # Windows
    - "D:/"
    # - "/home"  # Linux
  max-depth: 50

async:
  core-pool-size: 16    # 核心线程数
  max-pool-size: 64     # 最大线程数
  queue-capacity: 10000 # 队列容量
```

### 前端配置

编辑 `frontend/vite.config.ts`:

```typescript
export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // 后端地址
        changeOrigin: true,
      },
    },
  },
})
```

## 📊 性能指标

- **搜索响应**: < 50ms（10万文件规模）
- **界面渲染**: < 100ms
- **内存占用**: < 500MB（100万文件索引）
- **并发支持**: 100+ 并发搜索请求

## 🛠️ 技术栈

### 后端
- Java 17
- Spring Boot 3.2.0
- Maven 3.9+
- Java NIO WatchService

### 前端
- React 18.2
- TypeScript 5.0
- Vite 5.0
- Tailwind CSS 3.4
- Zustand 4.5
- React Query 5.0
- Axios 1.6
- Lucide React

## 📝 开发指南

### 运行测试
```bash
# 后端测试
mvn test

# 前端类型检查
npm run build
```

### 构建生产版本
```bash
# 前端构建
cd frontend
npm run build

# 后端打包
cd ..
mvn clean package
```

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

## 📄 许可证

MIT License

## 🙏 致谢

- [Everything](https://www.voidtools.com/) - 灵感来源
- [Spring Boot](https://spring.io/projects/spring-boot) - 后端框架
- [React](https://reactjs.org/) - 前端框架
- [Vite](https://vitejs.dev/) - 构建工具

---

**Made with ❤️ for file searching**
