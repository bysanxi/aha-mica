# Aha Mica 项目规则索引

本文件是 Codex、Cursor 等编码工具在本仓库的共同入口。提出方案、修改或评审代码前，按目标路径和任务内容阅读适用的规则。

## 按任务加读

- 新增、移动或重命名 Maven 模块、Java 包、Spring Starter 或 CDC 服务，或修改引用这些名称的 POM、配置、脚本和接入示例时，先读[项目命名规则](rules/general/aha-mica-naming.md)。

## 文档分层

- 根 `AGENTS.md` 维护规则的适用范围和阅读入口，长期规则正文放在 `rules/`。
- 根 [README](README.md) 说明项目用途、构建、CDC 启动和业务接入方式。
- 面向使用者的 Markdown 文档默认使用英文。简体中文版放在同一目录，使用 `.zh-CN.md` 后缀。两个版本互相提供语言切换链接，文档导航指向同语言的页面。
- 跨模块设计与方案放在 `docs/design/`，部署与运维文档放在 `docs/deployment/`。
