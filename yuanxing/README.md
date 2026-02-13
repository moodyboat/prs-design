# 企业集团穿透式监管智能分析平台

这是一个基于 Vue 3 + Element Plus + ECharts 的企业集团穿透式监管智能分析平台前端原型。

## 技术栈

- **Vue 3**: 渐进式 JavaScript 框架
- **Element Plus**: Vue 3 组件库
- **ECharts**: 数据可视化图表库
- **Vue Router**: 路由管理
- **Vite**: 新一代前端构建工具

## 功能模块

### 1. 数据管理
- 数据源管理
- 指标管理
- 数据质量
- 组织穿透

### 2. 规则管理
- 规则配置
- 脚本管理
- 规则集市

### 3. 预警信号中心
- 信号管理
- 预警看板

### 4. 穿透式监管
- 监管总览
- 财务风险分析
- 关联交易分析
- 资金流向分析
- 智能报告

### 5. 自助分析
- 指标超市
- 自定义画布
- 关系图谱

### 6. 消息中心
- 待办事项

### 7. 集成管理
- 应用接入
- 大模型配置

### 8. 系统管理
- 用户管理
- 角色管理
- 审计日志

## 安装和运行

### 安装依赖

```bash
npm install
```

### 启动开发服务器

```bash
npm run dev
```

浏览器会自动打开 `http://localhost:3000`

### 构建生产版本

```bash
npm run build
```

### 预览生产构建

```bash
npm run preview
```

## 默认账号

- **管理员**: admin / 123456
- **分析师**: analyst / 123456

## 项目结构

```
穿透式监管平台前端原型/
├── public/
├── src/
│   ├── api/                    # API 接口
│   ├── assets/                 # 静态资源
│   │   └── styles/             # 全局样式
│   ├── components/             # 公共组件
│   ├── router/                 # 路由配置
│   ├── store/                  # 状态管理
│   ├── utils/                  # 工具函数
│   │   └── mockData.js         # Mock 数据
│   ├── views/                  # 页面组件
│   │   ├── data/               # 数据管理模块
│   │   ├── rules/              # 规则管理模块
│   │   ├── alerts/             # 预警中心模块
│   │   ├── regulatory/         # 穿透式监管模块
│   │   ├── analysis/           # 自助分析模块
│   │   ├── messages/           # 消息中心模块
│   │   ├── integration/        # 集成管理模块
│   │   ├── system/             # 系统管理模块
│   │   ├── Login.vue           # 登录页
│   │   ├── Layout.vue          # 主布局
│   │   └── Dashboard.vue       # 首页仪表板
│   ├── App.vue                 # 根组件
│   └── main.js                 # 入口文件
├── index.html                  # HTML 模板
├── vite.config.js              # Vite 配置
└── package.json                # 项目配置

```

## 主要特性

1. **完整的模块化设计**: 各功能模块独立，便于维护和扩展
2. **响应式布局**: 适配不同屏幕尺寸
3. **数据可视化**: 使用 ECharts 实现丰富的图表展示
4. **Mock 数据**: 内置 Mock 数据，可直接运行查看效果
5. **权限管理**: 模拟用户角色和权限控制
6. **交互友好**: 使用 Element Plus 组件库，提供良好的用户体验

## 开发说明

- 所有数据均为 Mock 数据，实际使用时需要替换为真实 API
- 项目使用 Vue 3 Composition API 编写
- 路由采用懒加载方式，优化首屏加载
- 图表组件会在组件挂载后初始化，注意处理容器高度

## 浏览器支持

- Chrome (推荐)
- Firefox
- Safari
- Edge

## License

MIT
