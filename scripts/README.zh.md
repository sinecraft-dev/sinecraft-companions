# 脚本

[English](README.md) | 中文

用于仓库维护的辅助脚本。只有手动步骤重复到容易出错时，才值得写脚本。

## 内容

| 脚本 | 用途 |
| ---- | ---- |
| `check-commit-identity.mjs` | 提交作者与提交者必须为人类账户，不接受代理、机器人或自动化身份 |
| `check-comments.ps1` | 校验注释标记格式、禁用标记与注释行长度 |
| check-workflow.ps1 | 校验任务板与确认清单 |
| check-council.mjs | 校验议会决议记录及其计票结果 |
| mcp-symbols.mjs | 建立项目符号索引并以 MCP 工具提供查询 |
| link-skills.ps1 | 将技能指针文件替换为真实的目录联接或符号链接，可还原 |
| template-sync.ps1 | 从 Project_Temple 向本项目报告并应用模板更新 |

## 约定

- 一个脚本只做一件事；路径通过参数传入，默认使用仓库根目录。
- 输出改了什么；失败时以非零码退出。
- 保证确定性；除非任务本身需要，否则不访问网络。
