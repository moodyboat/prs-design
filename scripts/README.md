# 开发工具脚本

本目录包含项目开发和测试过程中使用的辅助脚本。

## 📋 脚本列表

### 测试脚本

| 脚本 | 用途 | 使用方法 |
|------|------|---------|
| `test-dimension-calculation.sh` | 维度计算功能测试 | `./test-dimension-calculation.sh` |
| `test-style-config.sh` | 样式配置系统测试 | `./test-style-config.sh` |
| `test-in-browser.js` | 浏览器端样式测试 | 在浏览器控制台运行 |
| `test-style-config-browser.js` | 样式配置浏览器测试 | 在浏览器控制台运行 |

### 工具脚本

| 脚本 | 用途 | 使用方法 |
|------|------|---------|
| `apply-colors.js` | 应用配色方案 | `node apply-colors.js` |
| `auto-loop.sh` | 自动化循环测试 | `./auto-loop.sh` |

### 配置文件

| 文件 | 用途 |
|------|------|
| `.loop_prompt.md` | 循环提示词模板 |

## 🔧 使用说明

### 运行测试脚本

```bash
# 进入脚本目录
cd scripts

# 赋予执行权限
chmod +x *.sh

# 运行测试
./test-dimension-calculation.sh
./test-style-config.sh
```

### 浏览器测试

```javascript
// 在浏览器控制台中复制粘贴脚本内容
// 1. 打开浏览器开发者工具 (F12)
// 2. 切换到 Console 标签
// 3. 复制 test-in-browser.js 或 test-style-config-browser.js 的内容
// 4. 粘贴到控制台并运行
```

## 📝 注意事项

- 这些脚本主要用于开发和测试，不影响生产环境
- 部分脚本需要先启动项目服务才能运行
- 浏览器测试脚本需要在前端页面打开时运行

---

**最后更新**: 2026-03-09
