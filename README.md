# Naste

Minecraft **1.8.9** Forge 客户端，面向 **GrimAC HvH** 服务器调优。

- Minecraft **1.8.9** / Forge **11.15.1.2318**
- Mappings `stable_22`
- Kotlin **2.0.21**
- 包名 `net.naste`

---

## 环境要求

| 项 | 版本 | 说明 |
|---|---|---|
| JDK | **8** | ForgeGradle 2.x 只能在 JDK 8 上跑，JDK 9+ 会直接失败 |
| Gradle | 6.9.4 | 由 `gradlew` 自动下载，不要手动升级 |
| 网络 | 需可访问 Maven Central / JitPack / Forge Maven | 首次构建要下 Minecraft + Forge |

构建前确认 `JAVA_HOME` 指向 JDK 8：

```bat
set JAVA_HOME=C:\Program Files\Zulu\zulu-8
```

## 构建

```bat
gradlew.bat build
```

首次构建会下载 Gradle 6.9.4、Minecraft 1.8.9、Forge 与全部依赖，约 10–15 分钟。
本工作区已实测通过：`BUILD SUCCESSFUL`。

产物：

```
build/libs/Naste-1.0.jar
```

把 jar 丢进 `%APPDATA%\.minecraft\mods\` 即可（需要对应版本的 Forge）。

> 构建日志里出现 `Error remapping class module-info` 属于正常现象：某个依赖
> （okhttp / flatlaf）自带 Java 9 的 `module-info.class`，ForgeGradle 的 reobf
> 用的 ASM 5 解析不了它。不影响产物，构建依然成功。

## 开发运行

```bat
gradlew.bat runClient
```

## 目录结构

```
Naste/
├── build.gradle                  # ForgeGradle + Kotlin + Shadow + Mixin
├── settings.gradle               # 插件仓库
├── gradle.properties             # 版本号、Kotlin 版本、工具链版本
├── gradlew / gradlew.bat         # Wrapper
├── gradle/wrapper/               # Wrapper jar + 分发地址（6.9.4）
├── libs/                         # 放自定义 jar，自动进 classpath
├── zip_include/                  # 额外打包内容，输出到 build/libs/zip
└── src/main/
    ├── java/net/naste/...        # 客户端源码
    └── resources/
        ├── naste.forge.mixins.json
        ├── naste_at.cfg           # 构建时自动重命名到 META-INF/
        └── mcmod.info
```

## 分类：Naste

| 模块 | 作用 |
|---|---|
| `GrimVelocity` | 击退处理。`GrimCombat` 模式在收到击退包时向范围内的目标同 tick 连发攻击包，并吞掉击退 |
| `GrimNoslow` | 针对 Grim 的 NoSlow（吃东西/格挡不减速） |
| `ArmorBreak` | 打甲：按目标 hurtTime 自动切换低伤害武器磨耐久 |
| `SaveArmor` | 背包护甲超量时按评分保留最优，防误丢 |
| `AutoGapple` | 自动吃金苹果 |

### 默认参数（已对齐实测配置）

| 模块 | 关键值 |
|---|---|
| `GrimVelocity` | `Mode GrimCombat`、`Range 3.5`、`Attack Counts 12`、`PauseOnExplosion false`、`Debug false` |
| `KillAura` | `Range 3.07`、`CPS 20..20`、`Priority Health`、`AutoBlock QuickMarco`、`ScanRange 0.23`、`BlockRange 2.63` |
| `Criticals` | `Mode Jump`（物理起跳，比 packet 假地面安全） |
| `ArmorBreak` | `SendEvent PreAttack`、`ClickMode SendPacket`、`AddAxe true`、`AutoSwitchBack true`、`onGap true` |
| `SaveArmor` | `MaxStore 1` |
| `GrimNoslow` | `Mode Grim2365`、`Sword false`、`Consume false`、`Bow true` |
| `AutoGapple` | `Health 16`、`C03PacketPlayer 34` |

> `GrimVelocity` 的 `Range` 是**包围盒距离**，3.5 约等于中心距 3.0，不要按中心距理解。

### 参考配置

根目录的 `Naste-HvH.cfg` 是一份完整模块配置导出，上面所有默认值都从它对齐而来。
它不能直接加载（格式属于另一套配置系统），仅作取值参考。

## 占位地址

`Naste.kt` 里三个常量目前是不可解析的占位域名，发布前请替换成自己的：

```kotlin
const val CLIENT_CLOUD   = "https://cloud.naste.invalid/Naste"
const val CLIENT_WEBSITE = "naste.invalid"
const val CLIENT_GITHUB  = "https://github.com/naste/Naste"
```

`CLIENT_CLOUD` 承担 staff 列表、Discord 配置、SRG 映射下载；域名为空或不可解析时
相关功能会静默失败，不影响单机 / 战斗。

## 常见问题

**`Could not resolve com.github.ccbluex:ForgeGradle`**
JitPack 对该仓库只发布了带标签的版本，且 POM 里的 `<version>` 与 tag 不一致。
`build.gradle` 已用 `metadataSources { artifact() }` 只取 jar 并手动列出依赖。
版本号在 `gradle.properties` 的 `forgegradle_version`。

**`Unsupported class file major version`**
`JAVA_HOME` 不是 JDK 8。ForgeGradle 2.x 不支持更高版本。

**`Mixin config ... refmap ... not found`**
先跑一次 `gradlew.bat build` 让 MixinGradle 生成 refmap，再 `runClient`。

**中文注释乱码**
源码统一 UTF-8。`build.gradle` 已设置 `compileJava.options.encoding = "UTF-8"`，
不要用 GBK 保存源文件。

## 许可

GPL-3.0，见 `LICENSE`。
