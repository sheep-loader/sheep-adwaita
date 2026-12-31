[中文](README.md) | [English](README.en.md)

# Sheep Adwaita Theme（GTK4 风格）

[![持续集成](https://github.com/sheep-loader/sheep-adwaita/actions/workflows/ci.yml/badge.svg)](https://github.com/sheep-loader/sheep-adwaita/actions/workflows/ci.yml)
[![发布](https://img.shields.io/github/v/release/sheep-loader/sheep-adwaita)](https://github.com/sheep-loader/sheep-adwaita/releases/latest)
[![许可证](https://img.shields.io/badge/license-GPL--3.0--or--later%20%7C%20Sheep%20Authorized-blue)](LICENSE)

- **Mod ID**：`sheep.theme.adwaita`
- **项目目录 / 产物名**：`sheep-adwaita`
- **版本**：`1.0.0`
- **平台**：PC + Android（`environment: "*"`，`schemaVersion: 3`）
- **入口**：`sheep.adwaita.SheepAdwaitaMod`（实现 `sheep.loader.api.ModInitializer`）
- **依赖**：`sheeploader >=0.9.0, <2.0.0`、`sheep.api >=0.9.0, <2.0.0`
- **日志前缀**：`[sheep-adwaita]`

一套基于 `sheep-api` 共享 Scene2D UI 系统实现的 GTK4 / libadwaita 风格界面主题与可复用组件库，包含独立开关的主题 Demo / 设置页。**不会替换原版主菜单或修改游戏文件**，默认仅注册入口，用户点击后才打开 Demo。

> 本实现只参考 Adwaita 的视觉语言（浅/深色令牌、圆角、细边框、焦点环、间距与字形层级），**不包含** GTK/libadwaita 的源码、图标、字体或截图素材；也不携带任何游戏资源、APK 或字体文件。

- 贡献要求：[CONTRIBUTING.md](CONTRIBUTING.md) · 安全问题：[SECURITY.md](SECURITY.md) · 支持：[SUPPORT.md](SUPPORT.md) · 行为准则：[CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md)
- 更新日志：当前暂无独立 `docs/CHANGELOG.md`，版本变化以本说明和发布页为准。

---

## 1. 功能概览

### 主题系统
- `ThemeTokens`：完整颜色（基础色 + 派生状态色）、圆角（窗口/卡片 12px，按钮/输入框 8px）、1px 边框、2px 焦点环、4/8/12/16/24 间距、字号层级（30 / 23 / 20 / 19 / 18 / 15 / 14）、阴影与触摸目标参数。
- 浅色 / 深色两套主题，默认浅色；右上角 **浅色 / 深色** 切换立即生效并写入配置。
- 中英文两套完整文案，右上角语言按钮切换，写入配置。
- 配置持久化：`sheep-mod/.sheep/config/sheep.theme.adwaita/config.json`
  ```json
  {
    "theme": "light",
    "language": "zh"
  }
  ```
  - `theme`: `"light"` / `"dark"`
  - `language`: `"zh"` / `"en"`
  - 非法值自动回退为浅色 / 中文并规范化写回；重启后保留。
- `AdwaitaDrawables`：完全程序化生成（Pixmap / Texture / NinePatchDrawable / TextureRegionDrawable），包括圆角矩形、描边、焦点环、分隔线、柔和阴影、开关轨道与圆点、复选框与勾选、下拉箭头、加号/对勾/状态点图标。
  - 无任何外部图片资源。
  - 按主题模式缓存复用；在 `GameShutdownEvent` 调用 `AdwaitaTheme.get().disposeResources()` 统一释放纹理。

### 字体与中文显示
- 在 `onLoad` 与 `GameReadyEvent` 中调用 `SheepApi.ui().theme().useDefaultCjkFont(24)`，保证首次构建共享 Skin 前使用游戏自带 CJK 字体（Noto Sans CJK / DOSGothic 回退）。
- 通过 `FontManager.loadDefaultCjkFont(19)` 加载并缓存一份 19px 游戏自带字体用于输入框/选择框/正文；字体缓存由 `sheep-api` 的 `FontManager.disposeAll()` 在关闭时释放；若不可用则自动回退到共享 `Skin` 字体。
- 标题/分区标题复用共享 Skin 的 `title-font` 并按 `Label#setFontScale` 缩放；不携带字体文件。

### 基础控件（`sheep.adwaita.ui`）
所有控件都基于共享 Scene2D / `Skin` 组合封装，**不修改官方 `UiKit` / `Skin` 样式**：

| 控件 | 类 / 工厂方法 | 状态覆盖 |
|---|---|---|
| 按钮（主/次/危险/扁平/图标文字/分段切换/导航项） | `AdwaitaButton`、`AdwaitaUi.primaryButton/secondaryButton/dangerButton/flatButton/iconTextButton/toggleChip/navButton` | normal / hover / pressed / disabled / focused / selected(checked) |
| 文本输入框 | `AdwaitaTextField`、`AdwaitaUi.textField/errorField/disabledTextField` | normal / focused / error / disabled |
| 复选框 | `AdwaitaCheckBox`、`AdwaitaUi.checkBox` | unchecked / checked / hover / disabled / focused |
| 开关 | `AdwaitaSwitch`、`AdwaitaUi.switchControl/switchRow` | off / on / hover / pressed / disabled / focused |
| 滑块 | `AdwaitaSlider`、`AdwaitaUi.slider` | normal / hover / pressed / disabled / focused（2px 焦点环）+ 键盘左右键 |
| 进度条 | `AdwaitaUi.progressBar` | normal / disabled |
| 选择框 | `AdwaitaSelectBox`、`AdwaitaUi.selectBox` | normal / hover / open(focus) / disabled |
| 卡片 / 面板 | `AdwaitaCard`、`AdwaitaUi.card/panel/windowCard` | 圆角 12 + 1px 边框 + 程序化阴影 |
| 标题栏 / 侧边栏 | `AdwaitaHeaderBar`、`AdwaitaUi.headerBar/sidebarBackground/contentBackground` | 顶部/底部圆角、分层背景 |
| 列表行 | `AdwaitaListRow`、`AdwaitaUi.listRow` | normal / hover / pressed / selected / disabled / focused |
| 提示条 / 分隔线 / 徽标 | `AdwaitaUi.banner/divider/badge` | info / success / warning / error |
| 模态对话框 / 确认框 / 输入框 | `AdwaitaDialogs`、`AdwaitaUi.showInfoDialog/showConfirmDialog/showInputDialog` | `UiLayer.MODAL` + 背景遮罩 + 键盘焦点清理 |
| Toast | `AdwaitaToast`、`AdwaitaUi.toast` | `UiLayer.TOOLTIP`，底部居中，2.6 秒后通过 `SheepApi.scheduler()` 自动消失 |
| 滚动区域 | `AdwaitaUi.scrollPane` | 细圆角滚动条、触摸滑动/滚轮、不横向滚动 |

### 交互与性能
- 所有 UI 更新、重建与 Toast 定时均在主线程执行；重建/关闭通过 `SheepApi.scheduler().runLater(0, ...)` 合并到下一帧，避免在点击事件迭代中移除自身；连续点击不会重复排队。
- 页面无逐帧 `update` 逻辑，无每帧 new 对象；悬停/按下状态由 Scene2D 样式切换，滑块数值只在 `ChangeEvent` 时更新文本。
- 触摸目标：按钮/输入框/导航项/开关行 ≥ 48 逻辑像素，列表行 56–60 逻辑像素；逻辑视口固定 1920×1080（`FitViewport`），手机端按比例缩放并留边，不溢出/不重叠，长文本可滚动并自动换行。
- 焦点环：点击按钮/开关/复选框/滑块会自动获取键盘焦点并显示 2px `accent` 焦点环；对话框打开时自动聚焦主按钮或输入框，关闭时清理 Stage 键盘焦点。

---

## 2. Demo 与入口

### 打开方式
1. **Mod Settings**：主菜单左下 Sheep 工具栏 → **Mod Settings** → **Sheep Adwaita Theme**。
2. **独立 Demo 窗口**：主菜单左下 Sheep 工具栏 → **Sheep Adwaita** 按钮（`Ui.menuButtons().add(...)`），以 `UiLayer.MODAL` overlay 打开，右上角 **关闭 / Close** 按钮或关闭设置页返回原版界面。

首次加载不会自动弹出任何界面，也不会替换 `MAIN_MENU`。

### Demo 页面（左侧导航 + 右侧可滚动内容）
1. **概览 Overview**：12 个主题色板与十六进制值、4/8/12/16/24 间距节奏示意、30/23/19/15 字号排版与中英文样例。
2. **按钮 Buttons**：主/次/危险/扁平/图标文字按钮；普通/禁用/选中(selected)/未选中切换芯片；页面打开时自动聚焦一个按钮以展示 Focused 焦点环。
3. **输入控件 Inputs**：普通输入框、已填充输入框、错误态输入框（红色边框 + 错误文案）、禁用输入框；复选框（选中/未选/禁用）；开关行（开/关/禁用，点击标签也可切换）；滑块（实时显示百分比）、进度条、选择框（启用/禁用）。
4. **列表 / 卡片 Lists / Cards**：双列嵌套卡片、带标题/副标题/尾标/选中态/禁用态的列表行。
5. **对话框 / 提示 Dialogs / Toast**：信息对话框、确认框、危险确认框、输入对话框；四种 Toast（信息/成功/警告/错误）；四种内联提示条。
6. **关于 About**：版本、modId、作者、当前主题/语言、Loader / API 版本、配置文件路径、字体说明、许可与复用示例说明。

> 本次交付环境未启动游戏客户端，因此未附游戏内截图；上面的 Demo 页面说明对应代码中的实际页面结构与所有字符串（`DemoStrings.java` / `DemoPage.java`）。

---

## 3. PC 构建与加载

环境：JDK 17+（编译目标 Java 8，字节码 major 52）、自带 Maven Wrapper（`./mvnw`；也可用系统 `mvn`）。
编译依赖 `sheep-loader` / `sheep-api`（`provided`，默认版本 `0.9.7`，可用 `-Dsheep.version=<version>` 覆盖）。若本机 `~/.m2` 还没有对应版本的构件，先在同级 `sheep-loader` 仓库安装一次：

```bash
cd ~/sheep-loader
./mvnw -pl sheep-core,sheep-loader,sheep-api -am install -DskipTests
```

然后在本工程目录构建：

```bash
cd ~/sheep-adwaita
./mvnw test          # 单元测试（25 项）
./mvnw package       # 生成 target/sheep-adwaita-1.0.0.jar
# 或使用脚本：
bash scripts/build-pc.sh
```

PC 产物：`~/sheep-adwaita/target/sheep-adwaita-1.0.0.jar`（并复制到 `~/sheep-adwaita/dist/` 附带 `.sha256`）。

安装：
1. 将 `sheep-adwaita-1.0.0.jar`（或 `dist/` 中的副本）复制到游戏的 `sheep-mod/` 目录；
2. 确认 `sheep-mod/sheep-api.jar` 已存在（安装器会自动放入）；
3. 通过 sheep-loader 启动游戏（不修改游戏原始文件）；
4. 启动日志中应出现 `[sheep-adwaita]` 前缀的加载、配置读取与入口注册日志；
5. 在主菜单 Sheep 工具栏打开 **Mod Settings** 或 **Sheep Adwaita**。

---

## 4. Android pack-mod 构建

Android 端代码 Mod 必须为 **DEX JAR**（`mod.json` + `classes.dex`，不能只有 `.class`）。使用 `sheep-mobile-patcher.jar` 的 `pack-mod` 转换（本仓库环境使用 0.9.7 版 patcher）：

```bash
cd ~/sheep-adwaita
PATCHER=../sheep-loader-android/release/sheep-loader-0.9.7/sheep-mobile-patcher.jar
java -Djava.awt.headless=true -Xmx1g -jar "$PATCHER" pack-mod \
  target/sheep-adwaita-1.0.0.jar \
  -o target/sheep-adwaita-1.0.0-android.jar

# 或使用脚本（会自动定位 patcher、先构建 PC JAR 并校验产物）：
bash scripts/build-android.sh
```

脚本也支持通过环境变量 `SHEEP_MOBILE_PATCHER` 或第一个参数指定 patcher 路径。

Android 产物：`~/sheep-adwaita/target/sheep-adwaita-1.0.0-android.jar`（并复制到 `~/sheep-adwaita/dist/` 附带 `.sha256`）。

校验 DEX JAR（必须包含 `classes.dex` 且不含 `.class`）：
```bash
unzip -l ~/sheep-adwaita/target/sheep-adwaita-1.0.0-android.jar
# 期望看到 mod.json、classes.dex、META-INF/...，且 grep '\.class' 为 0
```

安装到手机：
1. 将 DEX JAR 复制到手机公共 Mod 目录 `/storage/emulated/0/sheep-mod/`（例如 `sheep-adwaita-1.0.0-android.jar`）；
2. 通过已注入 0.9.7 手机运行时的游戏启动，进入主菜单 Sheep 工具栏 → **Mod Settings** / **Sheep Adwaita**。

双端约束确认：
- 仅使用共享 Scene2D / `sheep.api.ui` API，无 Mixin、ASM、Nashorn、嵌套 JAR、`NativeUi.addButton`、AWT/Swing 或 PC 专属类反射；
- `mod.json` 为 `schemaVersion: 3`、`environment: "*"`、`entrypoints.main`，依赖范围兼容 0.9.0+ / 1.x；
- Java 8 字节码基线；
- 不携带字体文件，中文使用游戏自带 CJK 字体。

> 说明：本环境完成了 DEX 转换与静态检查（83 个类打包为 1 个 `classes.dex`，无 `.class`、无禁用引用），但**未在 Android 真机/模拟器上实际启动游戏验证**；也未在本次环境启动 PC 游戏客户端做真机运行验证。因此“Android 真机可加载运行”与“PC 实机界面效果”属于未验证项，需要按上述步骤在对应环境回归。API 引用已与 0.9.7 Android `sheep-api.jar` 核对存在。

---

## 5. 配置说明

配置文件位置：`sheep-mod/.sheep/config/sheep.theme.adwaita/config.json`（通过 `SheepApi.config("sheep.theme.adwaita", "config.json")` 获取）。

```json
{
  "theme": "light",
  "language": "zh"
}
```

- 首次加载自动写入默认值（浅色 + 中文）；`save()` 失败时记录 `[sheep-adwaita]` 警告并继续使用内存值。
- 主题/语言切换立即持久化，重启后保留；无效的 `theme`/`language` 会自动回退并规范化写回。
- 设置页 About 页会显示当前实际配置文件路径。

---

## 6. 在其他 Mod 中复用

公开入口：
- `sheep.adwaita.AdwaitaTheme`
  - `AdwaitaTheme.get().tokens()` 获取当前 `ThemeTokens`
  - `AdwaitaTheme.get().setMode(ThemeMode.LIGHT/DARK)`、`toggleLanguage()`
  - `AdwaitaTheme.get().subscribe(Listener)` 订阅主题/语言变化
  - `AdwaitaDrawables` 由主题统一缓存与释放
- `sheep.adwaita.ui.AdwaitaUi`
  - 构造函数：`new AdwaitaUi(UiContext ctx)`（须在首个 UI 帧后的主线程调用）
  - 控件工厂：`primaryButton`、`secondaryButton`、`dangerButton`、`flatButton`、`iconTextButton`、`toggleChip`、`navButton`、`textField`、`errorField`、`checkbox`、`switchRow`、`slider`、`progressBar`、`selectBox`、`card`、`panel`、`windowCard`、`headerBar`、`banner`、`divider`、`badge`、`listRow`、`scrollPane`
  - 对话框与 Toast：`showInfoDialog`、`showConfirmDialog`、`showInputDialog`、`toast`
- 其余可复用类：`ThemeTokens`、`ThemeMode`、`ColorMath`、`LayoutSpec`、`ThemePreferences`、`AdwaitaFonts`、`AdwaitaDrawables`、`AdwaitaButton`、`AdwaitaTextField`、`AdwaitaCheckBox`、`AdwaitaSwitch`、`AdwaitaSlider`、`AdwaitaSelectBox`、`AdwaitaCard`、`AdwaitaHeaderBar`、`AdwaitaListRow`。

示例（在自定义 `UiOverlay.createActor(UiContext ctx)` 或 `SettingsPage.createActor(UiContext ctx)` 内）：
```java
AdwaitaUi ui = new AdwaitaUi(ctx);
AdwaitaCard card = ui.card();
card.add(ui.cardTitle("Hello Adwaita")).growX().left().padBottom(12).row();
Table controls = new Table();
controls.add(ui.primaryButton("OK", () -> ui.toast("Saved"))).height(48).minWidth(120);
card.add(controls).row();
return card;
```

跨 Mod 类加载说明：
- PC 端所有 Mod 共享同一系统类加载器，其他 Mod 可直接引用这些公开类（如作为依赖/随包提供）。
- Android 端每个 DEX Mod 使用独立 `InMemoryDexClassLoader`，**跨 Mod 类加载不保证**。如需在 Android 其他 Mod 中复用，建议复制本目录源码（至少 `sheep/adwaita/theme/*` 与 `sheep/adwaita/ui/*`，并保留 `AdwaitaLog` 或替换日志）到该 Mod 中，或参考本 Mod 实现；不要让多个 Mod 同时打包同名类（PC 上会触发重复类检查）。

### 资源生命周期
- 程序化纹理按主题模式（light/dark）各自缓存并跨页面重开复用；页面关闭只移除 Actor 和监听器，不重复生成纹理。
- `GameShutdownEvent` 时调用 `AdwaitaTheme.get().disposeResources()` 释放所有 `Texture`。
- 字体由共享 `FontManager` 缓存并在 UI 关闭时统一释放；本 Mod 不持有外部字体/图片流。

---

## 7. 源码结构

```text
~/sheep-adwaita/
├─ pom.xml
├─ mvnw / mvnw.cmd / .mvn/
├─ README.md
├─ LICENSE
├─ scripts/
│  ├─ build-pc.sh
│  └─ build-android.sh
├─ src/main/resources/mod.json
├─ src/main/java/sheep/adwaita/
│  ├─ SheepAdwaitaMod.java          # ModInitializer：设置页、主菜单按钮、Demo 窗口、生命周期
│  ├─ AdwaitaTheme.java             # 公开主题入口：模式/语言/配置/监听/纹理缓存/字体配置
│  ├─ AdwaitaLog.java               # [sheep-adwaita] 日志
│  ├─ theme/
│  │  ├─ ThemeMode.java
│  │  ├─ ThemeTokens.java           # 浅/深色设计令牌（纯 Java）
│  │  ├─ ColorMath.java             # ARGB/混合/对比度/Hex（纯 Java）
│  │  ├─ ThemePreferences.java      # config.json 读写（纯 Java + ModConfig）
│  │  └─ LayoutSpec.java            # 1920x1080 / 手机 FitViewport 布局计算（纯 Java）
│  ├─ ui/
│  │  ├─ AdwaitaDrawables.java      # Pixmap/Texture/NinePatch 程序化绘制与缓存释放
│  │  ├─ AdwaitaFonts.java          # 游戏 CJK 字体 + 字号缩放
│  │  ├─ AdwaitaUi.java             # 公开控件工厂（按钮/输入/选择/卡片/列表/提示条/对话框入口）
│  │  ├─ AdwaitaButton.java / AdwaitaTextField.java / AdwaitaCheckBox.java
│  │  ├─ AdwaitaSwitch.java / AdwaitaSlider.java / AdwaitaSelectBox.java
│  │  ├─ AdwaitaCard.java / AdwaitaHeaderBar.java / AdwaitaListRow.java
│  │  ├─ AdwaitaDialogs.java / AdwaitaToast.java
│  │  └─ FocusSupport.java
│  └─ demo/
│     ├─ DemoStrings.java           # 中英文案（185 个文案键）
│     └─ DemoPage.java              # 左侧导航 6 页 + 主题/语言切换 + 重建调度
└─ src/test/java/sheep/adwaita/
   ├─ ModManifestTest.java
   ├─ theme/ColorMathTest.java
   ├─ theme/ThemeTokensTest.java
   ├─ theme/ThemePreferencesTest.java
   ├─ theme/LayoutSpecTest.java
   └─ demo/DemoStringsTest.java
```

---

## 8. 测试与已验证结果

```bash
cd ~/sheep-adwaita
./mvnw test
```

单元测试（共 25 项，全部通过）覆盖：
- `ModManifestTest`：校验 `mod.json` 的 `schemaVersion: 3`、`environment: "*"`、入口类、依赖范围，且无 mixins/jars/scripts。
- `ThemeTokensTest`：浅/深色规范色值、派生状态色、圆角/边框/焦点环/间距/字号/触摸目标、对比度、模式解析与切换。
- `ColorMathTest`：ARGB 通道、混合、透明度、亮度与 WCAG 对比度、Hex 格式化。
- `ThemePreferencesTest`：默认值持久化、模式与语言保存/重载、切换逻辑、非法值回退、保存失败返回 false。
- `LayoutSpecTest`：1920×1080 Demo 窗口边界、侧边栏/内容区宽度、对话框宽度边界、触摸目标、16:9 与 20:9 手机 FitViewport 缩放/留边、网格列数。
- `DemoStringsTest`：每个文案键中英文均非空、代表性中英文差异、`{0}` 参数替换、缺失语言回退。

构建与静态校验（本次已执行）：
- PC JAR 构建成功：`~/sheep-adwaita/target/sheep-adwaita-1.0.0.jar`
- Android 转换成功：`~/sheep-adwaita/target/sheep-adwaita-1.0.0-android.jar`（1 个 `classes.dex`，83 个类，无 `.class`）
- 83 个 PC class 的字节码主版本均为 52（Java 8）
- PC class 与 DEX 字符串扫描未发现 `java/awt`、`javax/swing`、`NativeUi`、`NativeMenu`、Mixin、Nashorn/`javax/script` 等禁用引用
- 使用的 `SheepApi`/UI API 已与 0.9.7 Android `sheep-api.jar` 对照存在

未验证项（如实说明）：
- 未在本次环境启动 PC 游戏客户端，因此未做游戏内实际渲染/点击/截图与连续点击运行验收；
- 未在 Android 真机或模拟器上加载该 DEX JAR 运行（仅完成 `pack-mod` 转换、包结构校验与静态合规检查）。

---

## 9. 许可与合规

- 本仓库采用双许可证：
  1. **GPL-3.0-or-later**：完整条款见 [LICENSE](LICENSE)。
  2. **Sheep Authorized Closed-Source License**：完整条款见 [LICENSE-CLOSED-SOURCE.md](LICENSE-CLOSED-SOURCE.md)；需事前书面授权、保留版权与署名，授权不自动传给下游；未获授权必须按 GPL-3.0-or-later 开源。
- 不使用 GTK/libadwaita 的源码、图标、字体或截图素材；仅独立实现其视觉风格。
- 不修改游戏原始文件；不包含游戏资源、APK 或字体文件。
- 所有 UI 走共享 `sheep.api.ui` Scene2D API；中文使用游戏自带 CJK 字体；无 PC 专用 UI API、无 Mixin/ASM/Nashorn/AWT/Swing。
- 贡献提交与衍生项目要求见 [CONTRIBUTING.md](CONTRIBUTING.md)；安全与支持分别见 [SECURITY.md](SECURITY.md)、[SUPPORT.md](SUPPORT.md)。
