# AGENTS

## 适用范围

适用于 `scripts\`。

## 规则

- 一个脚本只做一件事；已经承担两件无关工作的脚本不再扩张，先拆分。
- 目标路径通过参数传入，默认使用仓库根目录。
- 失败时以非零码退出并打印可操作的提示。
- 同一次改动内更新 `README.md` 中的脚本表。

## 文档

- [scripts README](README.md)
- [规则同步技能](../.agents/skills/project-rule-sync/SKILL.md)
