# AGENTS

## 适用范围

适用于整个仓库。

## 常设规则

- 修改规则、参考、技能或模板前先读 `.agents/rules/rule.md`；每个主题只有一个规则文件。
- 项目自有需求写在 `.agents/rules/project/sinecraft-companions/rule.md`。
- 英文优先。只有 README 成对文件带语言切换栏；`.agents` 下的文件不链接中文对应文件。
- 所有目录与文件名使用 ASCII 英文，不含空格、重音字符或中日韩字符。
- 每个主题只保留一份 `rule.md`、`reference.md`、`template.md`，每个任务只保留一份 `SKILL.md`。
- 任何代码改动之前，请求先登记到 `.agents/queue/task.md` 任务板，未决问题写入 `CONFIRM.md`。
- 任何结构变更后重新生成 `.agents/rules/project/path/rule.md` 与 `file/rule.md`。

## 目录布局

```
.agents/    规则、参考、技能、模板、笔记、任务板、议会
docs/       项目文档与图
gradle/     各加载器共享的 Gradle 脚本
libs/       旧的 companion-core 模块，待迁移
mods/       模组项目：entity-ai 与 golems，以及 autoi18n、autoupgrade、conflict-resolution 三个子模块
scripts/    辅助脚本
.github/    技能与指令指针文件
```

## 命令

```powershell
pwsh scripts/check-comments.ps1
pwsh scripts/check-workflow.ps1
node scripts/check-council.mjs
pwsh scripts/link-skills.ps1   # 仅在工具需要真实目录时执行
pwsh scripts/template-sync.ps1 -Template <Project_Temple 的路径> -Target .
.\gradlew.bat :mods:golems:fabric-26.4:build
```

## 文档

- [README](README.md)
- [任务板](.agents/queue/task.md)
- [确认清单](CONFIRM.md)
- [规则索引](.agents/rules/rule.md)
- [技能索引](.agents/skills/skill.md)