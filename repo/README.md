# AI 翻译助手 | AI Translator

一个基于大语言模型的多语言翻译 Web 应用，支持多种语言互译，可自定义 LLM 配置和提示词。

## ✨ 功能特性

- 🌐 **多语言支持**: 支持中文、英语、日语、韩语、法语、德语、西班牙语等7种语言互译
- 🤖 **灵活的 LLM 配置**: 支持 OpenAI、Claude 等兼容 OpenAI API 格式的大模型
- 📝 **自定义提示词**: 提供多种预设模板（专业翻译、口语化、技术文档、文学翻译等）
- 💾 **本地存储**: 配置和翻译历史自动保存在浏览器 LocalStorage
- 🎨 **精美 UI**: 支持深色/浅色主题，现代化渐变设计
- 📱 **响应式设计**: 完美适配 PC、平板和移动端
- 🐳 **一键部署**: 使用 Docker Compose 快速启动
- ⚡ **实时翻译**: 快速响应，显示 Token 使用量

## 🛠️ 技术栈

| 层级 | 技术 |
|------|------|
| **前端** | Vue 3 + Composition API |
| **样式** | Tailwind CSS 3 |
| **后端** | SpringBoot 3 + Java 17 |
| **HTTP 客户端** | Spring WebFlux (WebClient) |
| **容器化** | Docker + Docker Compose |
| **Web 服务器** | Nginx + Embedded Tomcat |

## 🚀 快速开始

### 前置要求

- Docker 20.10+
- Docker Compose 2.0+

### 一键启动

```bash
# 在项目根目录执行
# 启动服务
docker-compose up -d

# 等待服务启动（约1-2分钟）
docker-compose ps

# 访问应用
# 前端: http://localhost:3000
# 后端 API: http://localhost:8080/api/health
```

### 停止服务

```bash
docker-compose down
```

### 查看日志

```bash
# 查看所有服务日志
docker-compose logs -f

# 只查看后端日志
docker-compose logs -f backend

# 只查看前端日志
docker-compose logs -f frontend
```

## 📖 使用指南

### 1. 配置大模型

首次使用需要配置大模型 API：

1. 打开 Web 应用（http://localhost:3000）
2. 在"大模型配置"面板中填写：
   - **API Endpoint**: 例如 `https://api.openai.com/v1/chat/completions`
   - **API Key**: 您的 API 密钥（如 `sk-xxx...`）
   - **模型名称**: 例如 `gpt-4`、`gpt-3.5-turbo`
   - **Temperature**: 0-2 之间，控制输出随机性
   - **最大 Token 数**: 例如 2000
3. 点击"测试连接"验证配置
4. 点击"保存配置"

配置会自动保存在浏览器本地，下次访问时无需重新配置。

#### 🧪 测试验证配置

如需快速测试应用，可以使用以下配置：

```
API Endpoint: https://api.ywzxkj.com/v1/chat/completions
API Key: sk-IdMtusB1laSIKy6RGqtzh8QRmW7EMlbXFif19rqpTTBjzWPF
模型名称: gpt-3.5-turbo (或根据实际支持的模型调整)
Temperature: 0.7
最大 Token 数: 2000
```

> [!NOTE]
> 以上为测试配置，请勿在生产环境使用。建议使用自己的 API 密钥以确保服务稳定性和安全性。

### 2. 开始翻译

1. 在左侧输入框选择源语言并输入文本
2. 在右侧选择目标语言
3. 点击中间的"翻译"按钮
4. 查看翻译结果，可以点击"复制结果"

### 3. 自定义提示词

在"提示词设置"面板中：

- 选择预设模板（专业翻译、口语化、技术文档、文学翻译）
- 或自定义编辑提示词
- 使用变量：`{source_lang}`, `{target_lang}`, `{text}`
- 点击"保存提示词"

### 4. 切换主题

点击右上角的太阳/月亮图标切换深色/浅色模式。

## 🧑‍💻 本地开发

### 后端开发

```bash
cd backend

# 安装依赖并运行
./mvnw spring-boot:run

# 或使用 Maven
mvn spring-boot:run

# 访问: http://localhost:8080
```

### 前端开发

```bash
cd frontend

# 安装依赖
npm install

# 启动开发服务器
npm run dev

# 访问: http://localhost:5173
```

### 构建生产版本

```bash
# 后端
cd backend
./mvnw clean package

# 前端
cd frontend
npm run build
```

## 🔧 配置说明

### 端口映射

| 服务 | 容器内端口 | 映射到主机端口 | 说明 |
|------|----------|--------------|------|
| Frontend | 3000 | 3000 | Web 应用访问端口 |
| Backend | 8080 | 8080 | API 服务端口 |

### 环境变量

可以通过 `.env` 文件配置环境变量（参考 `.env.example`）：

```bash
# 复制示例文件
cp .env.example .env

# 编辑配置（可选，也可以在 Web UI 中配置）
nano .env
```

## 📂 项目结构

```
/
├── backend/                 # SpringBoot 后端
│   ├── src/
│   │   └── main/
│   │       ├── java/       # Java 源代码
│   │       └── resources/  # 配置文件
│   ├── pom.xml
│   └── Dockerfile
├── frontend/               # Vue 前端
│   ├── src/
│   │   ├── components/    # Vue 组件
│   │   ├── composables/   # Composition API
│   │   ├── services/      # API 服务
│   │   └── utils/         # 工具函数
│   ├── package.json
│   ├── nginx.conf
│   └── Dockerfile
├── docker-compose.yml     # Docker Compose 配置
└── README.md
```

## 🤝 支持的大模型

理论上支持所有兼容 OpenAI Chat Completions API 格式的大模型：

- ✅ OpenAI (GPT-4, GPT-3.5-turbo)
- ✅ Anthropic Claude (通过兼容层)
- ✅ Azure OpenAI
- ✅ 本地模型（如 Ollama + OpenAI 兼容接口）
- ✅ 其他第三方 API 提供商

## ❓ 常见问题

### Q: 翻译失败，提示 "API 错误"？

A: 请检查：
1. API Key 是否正确
2. API Endpoint 是否正确
3. 网络连接是否正常
4. API 余额是否充足
5. 使用"测试连接"功能验证配置

### Q: 如何更改端口？

A: 修改 `docker-compose.yml` 中的端口映射：

```yaml
services:
  frontend:
    ports:
      - "3000:80"  # 将前端映射到 3000 端口
```

### Q: 配置会丢失吗？

A: 配置保存在浏览器的 LocalStorage 中，除非清除浏览器数据，否则会一直保留。

### Q: 支持批量翻译吗？

A: 当前版本暂不支持批量翻译，可在未来版本中添加。

## 📄 许可证

MIT License

## 🙏 致谢

感谢所有开源项目的贡献者！

---

**Enjoy translating! 🎉**
