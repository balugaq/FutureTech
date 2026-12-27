# AGENTS.md — FutureTech 开发指南

## 项目是什么

FutureTech 是一个 Minecraft Paper 服务端的 **Slimefun 附属插件**（作者 bxx2004，源起 Gitee），
提供科幻主题的物品、材料、机器与自定义机器人（FT_SIRIROBOT），并自带一个自定义世界 `ft_world`（含矿石生成）。

## 技术栈与构建

- **Java 21** + Gradle（Kotlin DSL，`build.gradle.kts` + `gradle/libs.versions.toml`），编码 UTF-8；`pom.xml` 已删除
- 构建产物：`./gradlew clean build`（或本地 `gradle clean build`）→ `build/libs/FutureTech-<version>.jar`（shadowJar 打 fat jar 并 `minimize()`）
- 版本号唯一来源为 `gradle.properties` 的 `version=`，`plugin.yml` 使用 `${version}` 占位符
- 运行时依赖（plugin.yml）：`Slimefun`、`GuizhanLibPlugin`（均 provided scope，不打进 jar）
- 可选依赖：PlaceholderAPI（运行时探测，占位符 `%FutureTech_SIRIROBOT%`）
- 注意：升级 Paper/Slimefun 版本需在 `gradle/libs.versions.toml` 同步修改，并确认 jspecify 等编译依赖

## 代码结构

```
net.bxx2004
├── futuretech                  # 插件主体
│   ├── FutureTech             # 入口，继承 pandalib 的 BukkitPlugin，实现 SlimefunAddon
│   ├── core.data              # ConfigManager：config.yml / 语言读取统一入口
│   ├── core.utils             # RegisterBlock / RegisterItem / RegisterMenu 注册工具
│   ├── core.world             # 自定义世界生成（ft_world、矿石/方块 Populator）
│   └── slimefun
│       ├── SlimefunFactory    # 分类（NestedItemGroup/SubItemGroup）与 Research 注册中心
│       ├── Tools              # key() 等命名工具
│       ├── inventory          # CraftMenu / GuideMenu / Menu 界面
│       └── main
│           ├── items.materials.basic / .cpu   # 材料类物品（FT_ 前缀）
│           ├── items.object / .robot          # 成品物品与机器人
│           └── machine                        # 机器（FT_MAKER、FT_CPUMAKER）
├── pandalib                   # 内嵌工具库（GUI、命令、NBT、文件、实体等，改动需谨慎，属通用层）
└── exe                        # 独立配置查看器（main 方法入口，不被服务端加载）
```

## 约定

- **命名**：Slimefun 物品/机器类以 `FT_` 前缀 + 全大写命名（如 `FT_CPU`、`FT_SIRIROBOT`）。
- **注册**：新物品在 `SlimefunFactory.init()` 中实例化注册；新分类走 `SubItemGroup` 挂到 `MAIN` 下。
- **文案**：所有玩家可见文本走 `ConfigManager` + 语言文件（`language/zh_CN.yml`、`en_US.yml`），
  颜色前缀统一 `ConfigManager.color()`，不要硬编码。
- **配置**：`config.yml` 只有三个键：`color`、`language`、`research`；扩展配置经 `ConfigManager` 封装。
- **世界**：自定义世界名硬编码为 `ft_world`（`getDefaultWorldGenerator` 里匹配的是 `ft_World`，注意大小写差异）。
- **主类生命周期**：用 pandalib 的 `start()/end()/load()`，不是 Bukkit 的 `onEnable/onDisable`。

## 验收

- 改动后至少跑：`gradle clean build`（或 `./gradlew clean build`，编译 + shadowJar 通过即基本合格）
- 本仓库无测试套件；运行时验证需真实 Paper + Slimefun 环境，AI 环境下只做静态核对
