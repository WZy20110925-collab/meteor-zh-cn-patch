# Meteor 中文汉化补丁 (Meteor Zh-CN Patch)

为 Minecraft 1.21.11 的 [meteor-client](https://github.com/MeteorDevelopment/meteor-client) 提供全面的简体中文汉化。

## 功能特性

- **完整的模块翻译**：翻译 meteor-client 的所有模块名称（如“核爆”、“透视”、“飞行”等）
- **完整的设置翻译**：翻译所有模块设置项的名称和描述
- **GUI 界面翻译**：翻译菜单、按钮、提示等界面文本
- **基于 Meteor-I18n-Support**：复用并扩展了 [Meteor-I18n-Support](https://github.com/dingzhen-vape/meteor-addon-Translate) 的现有汉化功能
- **运行时 Mixin 注入**：通过 SpongePowered Mixin 在运行时翻译 meteor-client 硬编码的英文字符串

## 支持的版本

- Minecraft: 1.21.11
- Fabric Loader: >= 0.20.1
- Java: >= 21
- meteor-client: 1.21.11-86

## 安装方法

1. 使用构建工具编译模组：
   ```bash
   ./gradlew build
   ```
2. 将生成的 JAR 文件（`build/libs/` 下）放入你的 Fabric `mods` 文件夹
3. 确保 `meteor-client-1.21.11-86.jar` 也已安装
4. 启动游戏，语言设置为简体中文（简体中文）即可看到汉化效果

## 项目结构

```
meteor-zh-cn-patch/
├── build.gradle              # Gradle 构建配置
├── gradle.properties         # 项目属性（版本、依赖等）
├── settings.gradle           # Gradle 设置
├── gradlew                   # Gradle 包装脚本
├── libs/
│   └── meteor-client-1.21.11-86.jar  # 本地依赖（meteor-client）
├── src/
│   ├── main/
│   │   ├── resources/
│   │   │   ├── fabric.mod.json           # 模组元数据
│   │   │   ├── meteor-zh-cn-patch.mixins.json  # 主端 Mixin 配置
│   │   │   └── assets/
│   │   │       └── meteor-zh-cn-patch/
│   │   │           ├── lang/
│   │   │           │   ├── en_us.json    # 英文键值表（178 KB）
│   │   │           │   └── zh_cn.json    # 简体中文翻译表（170 KB）
│   │   │           └── textures/
│   │   │               └── icon.png      # 模组图标
│   │   └── java/
│   │       └── meteorzhcnpatch/
│   │           ├── MeteorZhCnPatch.java  # 主模组初始化类
│   │           ├── Translator.java        # 翻译引擎（加载 lang 文件，提供翻译方法）
│   │           └── mixin/
│   │               ├── ModuleMixin.java   # 注入 Module 类，翻译模块名
│   │               └── SettingMixin.java  # 注入 Setting 类，翻译设置名
│   └── client/
│       ├── resources/
│       │   └── meteor-zh-cn-patch.client.mixins.json  # 客户端 Mixin 配置
│       └── java/
│           └── meteorzhcnpatch/
│               └── client/
│                   ├── MeteorZhCnPatchClient.java     # 客户端初始化类
│                   └── mixin/
│                       ├── TextRendererMixin.java     # 文本渲染器 Mixin
│                       └── VanillaTextRendererMixin.java  # 原生渲染器 Mixin
└── LICENSE                   # CC0-1.0 授权
```

## 参考资料

- [Meteor-I18n-Support](https://github.com/dingzhen-vape/meteor-addon-Translate) - 原始汉化插件，提供了 en_us.json 和 zh_cn.json 翻译表
- [fabric-example-mod](https://github.com/FabricMC/fabric-example-mod) - Fabric 模组示例，本模组的结构参考了该项目
- [meteor-client](https://github.com/MeteorDevelopment/meteor-client) - 被汉化的目标模组

## 许可证

本模组采用 [CC0-1.0](https://creativecommons.org/publicdomain/zero/1.0/) 公开授权。
