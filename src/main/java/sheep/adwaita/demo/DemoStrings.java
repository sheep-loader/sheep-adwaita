package sheep.adwaita.demo;

import sheep.adwaita.theme.ThemePreferences;

/** Complete Chinese / English copy for the demo and settings page. */
public final class DemoStrings {
    private DemoStrings() {
    }

    public enum Text {
        APP_TITLE("Sheep Adwaita 主题", "Sheep Adwaita Theme"),
        APP_SUBTITLE("GTK4 风格 · 组件与主题演示", "GTK4-style theme & component showcase"),
        SIDEBAR_HEADER("GTK4 / Adwaita", "GTK4 / Adwaita"),
        SIDEBAR_FOOTER("sheep.theme.adwaita · v1.0.0", "sheep.theme.adwaita · v1.0.0"),
        HEADER_LIGHT("浅色", "Light"),
        HEADER_DARK("深色", "Dark"),
        HEADER_LANG_TO_EN("English", "中文"),
        HEADER_CLOSE("关闭", "Close"),

        NAV_OVERVIEW("概览", "Overview"),
        NAV_BUTTONS("按钮", "Buttons"),
        NAV_INPUTS("输入控件", "Inputs"),
        NAV_LISTS("列表 / 卡片", "Lists / Cards"),
        NAV_DIALOGS("对话框 / 提示", "Dialogs / Toast"),
        NAV_ABOUT("关于", "About"),

        OVERVIEW_SUBTITLE("主题令牌、颜色、间距与排版层级一览。", "Theme tokens, palette, spacing and typography scale at a glance."),
        SECTION_PALETTE("色板", "Color palette"),
        PALETTE_DESC("当前主题的基础色与语义色；切换右上角浅色 / 深色即时更新。", "Base and semantic colors of the active theme; use Light / Dark in the header to switch."),
        TOKEN_WINDOW("窗口 Window", "Window"),
        TOKEN_VIEW("视图 View", "View"),
        TOKEN_HEADERBAR("标题栏 Header", "Header bar"),
        TOKEN_SIDEBAR("侧边栏 Sidebar", "Sidebar"),
        TOKEN_BORDER("边框 Border", "Border"),
        TOKEN_TEXT("正文 Text", "Text"),
        TOKEN_MUTED("次要 Muted", "Muted text"),
        TOKEN_ACCENT("强调 Accent", "Accent"),
        TOKEN_SELECTION("选中 Selection", "Selection"),
        TOKEN_SUCCESS("成功 Success", "Success"),
        TOKEN_WARNING("警告 Warning", "Warning"),
        TOKEN_ERROR("错误 Error", "Error"),
        SECTION_SPACING("间距节奏", "Spacing rhythm"),
        SPACING_DESC("基于 4 / 8 / 12 / 16 / 24 逻辑像素的面板内边距与组件间距。", "4 / 8 / 12 / 16 / 24 logical px rhythm for panels and controls."),
        SPACING_CAPTION("4 · 8 · 12 · 16 · 24 px；列表行高 48+ px，触摸目标不小于 48 px。", "4 · 8 · 12 · 16 · 24 px; list rows 48+ px and touch targets at least 48 px."),
        SECTION_TYPOGRAPHY("排版层级", "Typography"),
        TYPO_DESC("统一使用游戏自带 CJK 字体（UiTheme.useDefaultCjkFont(24) 与 FontManager 缓存），不携带字体文件。", "Uses the game's bundled CJK font (UiTheme.useDefaultCjkFont(24) and FontManager cache); no font files are bundled."),
        TYPO_TITLE_SAMPLE("标题 Title · Adwaita 主题", "Title · Adwaita Theme"),
        TYPO_SECTION_SAMPLE("分区标题 Section · 清晰层级", "Section · Clear hierarchy"),
        TYPO_BODY_SAMPLE("正文 Body：干净、扁平、圆角与 1px 细边框，中英文混排正常显示。", "Body: clean, flat, rounded corners with 1px borders; Chinese and English render clearly."),
        TYPO_CAPTION_SAMPLE("说明文本 Caption：用于辅助信息与状态提示。", "Caption: secondary information and state hints."),
        TYPO_TITLE_META("Title · 30 px", "Title · 30 px"),
        TYPO_SECTION_META("Section · 23 px", "Section · 23 px"),
        TYPO_BODY_META("Body · 19 px", "Body · 19 px"),
        TYPO_CAPTION_META("Caption · 15 px", "Caption · 15 px"),

        BUTTONS_SUBTITLE("主按钮、次按钮、危险按钮、扁平按钮与图标文字按钮。", "Primary, secondary, danger, flat and icon+text buttons."),
        SECTION_BUTTON_VARIANTS("按钮类型", "Button variants"),
        BUTTONS_VARIANTS_DESC("点击任意可用按钮查看 Toast 反馈；悬停与按下状态由 Scene2D 样式自动切换。", "Click any enabled button for toast feedback; hover and pressed states switch automatically."),
        BTN_PRIMARY("主按钮 Primary", "Primary"),
        BTN_SECONDARY("次按钮 Secondary", "Secondary"),
        BTN_DANGER("危险 Danger", "Danger"),
        BTN_FLAT("扁平 Flat", "Flat"),
        BTN_ICON("新建 New item", "New item"),
        BTN_FOCUSED("聚焦 Focused", "Focused"),
        SECTION_BUTTON_STATES("组件状态", "Component states"),
        BUTTONS_STATES_DESC("覆盖 normal / hover / pressed / disabled / focused / selected；点击任意控件可移动键盘焦点环。", "Covers normal / hover / pressed / disabled / focused / selected; click any control to move the 2px focus ring."),
        BTN_NORMAL("普通 Normal", "Normal"),
        BTN_DISABLED("禁用 Disabled", "Disabled"),
        BTN_SELECTED("选中 Selected", "Selected"),
        BTN_UNSELECTED("未选中 Unselected", "Unselected"),
        HINT_BUTTON_STATES("提示：悬停 / 按住按钮可观察 Hover 与 Pressed 状态；右侧聚焦按钮在打开本页时获得焦点。", "Hint: hover / hold buttons to see Hover and Pressed; the focused sample receives keyboard focus when this page opens."),
        TOAST_CLICK_DEMO("已触发：{0}", "Triggered: {0}"),

        INPUTS_SUBTITLE("文本输入、复选/开关、滑块、进度条与选择框。", "Text fields, checkboxes/switches, slider, progress bar and select box."),
        SECTION_TEXT_FIELDS("文本输入框", "Text fields"),
        TEXT_FIELDS_DESC("圆角 8px、1px 细边框；聚焦时显示 2px accent 边框，错误态使用 error 色。", "8px radius with 1px border; focused shows a 2px accent border, error uses the error color."),
        FIELD_NAME("用户名 Name", "Name"),
        FIELD_NAME_HINT("输入名称… / Enter a name…", "Enter a name…"),
        FIELD_EMAIL("邮箱 Email", "Email"),
        FIELD_EMAIL_VALUE("adwaita@sheep.mod", "adwaita@sheep.mod"),
        FIELD_ERROR("带错误提示 Error", "Field with error"),
        FIELD_ERROR_VALUE("invalid@@example", "invalid@@example"),
        FIELD_ERROR_MSG("请输入有效的邮箱地址。 / Please enter a valid email address.", "Please enter a valid email address."),
        FIELD_DISABLED("禁用 Disabled", "Disabled"),
        FIELD_DISABLED_VALUE("只读内容 Read-only", "Read-only content"),
        SECTION_SELECTION("选择控件", "Selection controls"),
        SELECTION_DESC("复选与开关均带 2px 焦点环；点击标签文字也可以切换。", "Checkboxes and switches share the 2px focus ring; clicking the label toggles too."),
        CHECK_LABEL_1("启用通知 Enable notifications", "Enable notifications"),
        CHECK_LABEL_2("自动保存 Auto save", "Auto save"),
        CHECK_LABEL_DISABLED("实验选项（禁用）Experimental (disabled)", "Experimental (disabled)"),
        SWITCH_LABEL_1("深色模式跟随系统 Follow system", "Follow system theme"),
        SWITCH_LABEL_2("紧凑模式 Compact mode", "Compact mode"),
        SWITCH_LABEL_DISABLED("遥测（禁用）Telemetry (disabled)", "Telemetry (disabled)"),
        TOGGLE_TOAST("{0}：{1}", "{0}: {1}"),
        SECTION_RANGE("滑块、进度与选择", "Slider, progress & select"),
        RANGE_DESC("滑块与进度条使用 12px 圆角轨道，滑块触摸区域高度 48px。", "Slider and progress use a 12px rounded track; the slider touch area is 48px tall."),
        SLIDER_LABEL("音量 Volume", "Volume"),
        PROGRESS_LABEL("加载进度 Progress", "Progress"),
        SELECT_LABEL("剧本版本 Scenario", "Scenario"),
        SELECT_OPTION_A("1440 年经典 Classic 1440", "Classic 1440"),
        SELECT_OPTION_B("现代世界 Modern world", "Modern world"),
        SELECT_OPTION_C("自定义剧本 Custom", "Custom"),
        SELECT_DISABLED_LABEL("禁用选择 Disabled select", "Disabled select"),

        LISTS_SUBTITLE("卡片、列表行、选中态、禁用态与滚动区域。", "Cards, list rows, selected/disabled states and scroll areas."),
        SECTION_CARDS("卡片 Cards", "Cards"),
        CARDS_DESC("12px 圆角、1px 细边框与轻微程序化阴影。", "12px radius, 1px border and a subtle procedural shadow."),
        CARD_1_TITLE("Adwaita 卡片", "Adwaita card"),
        CARD_1_BODY("卡片适合承载设置分组、说明文本与主要操作；内边距采用 20px 节奏。", "Cards group settings, explanatory text and primary actions with 20px padding."),
        CARD_1_META("圆角 12 · 边框 1px · 阴影柔和", "Radius 12 · border 1px · soft shadow"),
        CARD_1_ACTION("查看详情 Details", "Details"),
        CARD_2_TITLE("可复用布局", "Reusable layout"),
        CARD_2_BODY("所有控件由 AdwaitaUi 工厂创建，可在其他 Mod 的设置页或 overlay 中复用。", "All widgets come from the AdwaitaUi factory and can be reused in other mods' pages or overlays."),
        CARD_2_META("AdwaitaTheme · AdwaitaUi", "AdwaitaTheme · AdwaitaUi"),
        CARD_2_ACTION("复制示例 Copy hint", "Copy hint"),
        SECTION_LIST_ROWS("列表行", "List rows"),
        LISTS_DESC("行高 56-60px；包含悬停、按下、选中、禁用与焦点状态。", "Rows are 56-60px tall with hover, pressed, selected, disabled and focused states."),
        ROW_1_TITLE("界面缩放与适配", "UI scaling & fit"),
        ROW_1_SUB("FitViewport 1920×1080 逻辑视口", "FitViewport 1920×1080 logical viewport"),
        ROW_1_BADGE("已选中", "Selected"),
        ROW_2_TITLE("圆角与描边", "Radius & borders"),
        ROW_2_SUB("窗口与卡片 12px，按钮与输入框 8px", "12px windows/cards, 8px buttons/inputs"),
        ROW_2_BADGE("新版", "New"),
        ROW_3_TITLE("字体与排版", "Fonts & hierarchy"),
        ROW_3_SUB("游戏自带 CJK 字体，支持中英文", "Bundled CJK font, Chinese + English"),
        ROW_3_BADGE("CJK", "CJK"),
        ROW_4_TITLE("禁用列表行", "Disabled row"),
        ROW_4_SUB("不可点击，降低对比度", "Not clickable, reduced contrast"),
        ROW_4_BADGE("禁用", "Disabled"),
        ROW_SELECTED_TOAST("已选择列表行：{0}", "Selected row: {0}"),

        DIALOGS_SUBTITLE("模态对话框、确认框、输入框、Toast 与内联提示条。", "Modal dialogs, confirm/input dialogs, toasts and inline banners."),
        SECTION_DIALOGS("模态对话框", "Modal dialogs"),
        DIALOGS_DESC("模态层会拦截底层输入，关闭后恢复；按钮与文案随语言切换。", "The MODAL layer blocks input underneath and restores it when closed."),
        DLG_INFO_BTN("信息对话框 Info", "Info dialog"),
        DLG_INFO_TITLE("Adwaita 提示", "Adwaita notice"),
        DLG_INFO_MSG("这是一个圆角 12px、带阴影的模态对话框。按 OK 继续。", "This is a 12px rounded modal dialog with a soft shadow. Press OK to continue."),
        DLG_CONFIRM_BTN("确认对话框 Confirm", "Confirm dialog"),
        DLG_CONFIRM_TITLE("保存更改？", "Save changes?"),
        DLG_CONFIRM_MSG("更改将写入 sheep-mod/.sheep/config/sheep.theme.adwaita/config.json。", "Changes will be written to sheep-mod/.sheep/config/sheep.theme.adwaita/config.json."),
        DLG_DANGER_BTN("危险确认 Danger", "Danger confirm"),
        DLG_DANGER_TITLE("重置主题配置？", "Reset theme config?"),
        DLG_DANGER_MSG("此操作会恢复默认的浅色主题与中文界面。", "This restores the default light theme and Chinese interface."),
        DLG_INPUT_BTN("输入对话框 Input", "Input dialog"),
        DLG_INPUT_TITLE("输入名称", "Enter a name"),
        DLG_INPUT_MSG("单行文本输入演示，支持焦点态与提示文字。", "Single-line input demo with focus state and placeholder text."),
        DLG_INPUT_INITIAL("Sheep", "Sheep"),
        DLG_INPUT_HINT("输入内容… / Type here…", "Type here…"),
        DLG_INPUT_RESULT("你输入了：{0}", "You entered: {0}"),
        DLG_OK("确定 OK", "OK"),
        DLG_CANCEL("取消 Cancel", "Cancel"),
        DLG_CONFIRMED_TOAST("已确认操作", "Action confirmed"),
        DLG_CANCELLED_TOAST("已取消操作", "Action cancelled"),
        DLG_DANGER_CONFIRMED_TOAST("已重置默认配置", "Defaults restored"),
        SECTION_TOASTS("Toast 提示", "Toasts"),
        TOASTS_DESC("显示在底部居中，2.6 秒后通过主线程 Scheduler 自动消失。", "Shown bottom-center and dismissed after 2.6s by the main-thread Scheduler."),
        TOAST_INFO_BTN("信息 Info", "Info"),
        TOAST_SUCCESS_BTN("成功 Success", "Success"),
        TOAST_WARNING_BTN("警告 Warning", "Warning"),
        TOAST_ERROR_BTN("错误 Error", "Error"),
        TOAST_INFO_MSG("这是一条信息提示。", "This is an informational toast."),
        TOAST_SUCCESS_MSG("主题组件加载成功。", "Theme components loaded successfully."),
        TOAST_WARNING_MSG("配置已修改，将在重启后保留。", "Config changed and will persist after restart."),
        TOAST_ERROR_MSG("示例错误：操作未完成。", "Example error: action was not completed."),
        SECTION_BANNERS("内联提示条", "Inline banners"),
        BANNERS_DESC("四种语义色的提示条，可用于说明、成功、警告与错误信息。", "Four semantic banner styles for info, success, warning and error messages."),
        BANNER_INFO_TITLE("信息 Info", "Info"),
        BANNER_INFO_MSG("主题切换会立即重建界面并写入 config.json。", "Theme switches rebuild the UI and persist to config.json."),
        BANNER_SUCCESS_TITLE("成功 Success", "Success"),
        BANNER_SUCCESS_MSG("所有控件使用共享 Scene2D API，PC 与 Android 双端兼容。", "All controls use shared Scene2D APIs for PC and Android."),
        BANNER_WARNING_TITLE("警告 Warning", "Warning"),
        BANNER_WARNING_MSG("不替换原版主菜单，仅注册独立设置页与可关闭的演示窗口。", "The native main menu is untouched; only a settings page and closable demo window are registered."),
        BANNER_ERROR_TITLE("错误 Error", "Error"),
        BANNER_ERROR_MSG("示例错误条：请检查配置或日志中的 [sheep-adwaita] 前缀。", "Example error banner: check config or logs prefixed with [sheep-adwaita]."),

        ABOUT_SUBTITLE("版本、作者、modId、配置路径与复用说明。", "Version, author, modId, config path and reuse notes."),
        ABOUT_DESC("Sheep Adwaita Theme 是一套受 GTK4 / libadwaita 视觉语言启发的独立实现，仅使用共享 Scene2D API 与程序化绘制，不包含 GTK/libadwaita 源码、图标、字体或截图素材。", "Sheep Adwaita Theme is an independent implementation inspired by GTK4 / libadwaita visual language. It uses only shared Scene2D APIs and procedural drawing, with no GTK/libadwaita source, icons, fonts or screenshots."),
        ABOUT_VERSION("版本 Version", "Version"),
        ABOUT_MOD_ID("Mod ID", "Mod ID"),
        ABOUT_AUTHOR("作者 Author", "Author"),
        ABOUT_AUTHOR_VALUE("sheep_mc", "sheep_mc"),
        ABOUT_THEME("当前主题 Theme", "Active theme"),
        ABOUT_LANG("当前语言 Language", "Language"),
        ABOUT_LOADER("加载器 Loader", "Loader"),
        ABOUT_API("Sheep API", "Sheep API"),
        ABOUT_CONFIG("配置文件 Config", "Config file"),
        ABOUT_FONT("字体 Font", "Font"),
        ABOUT_FONT_VALUE("游戏自带 CJK 字体（useDefaultCjkFont(24) + FontManager 缓存 19px），不携带字体文件。", "Bundled game CJK font (useDefaultCjkFont(24) + FontManager cached 19px); no font files bundled."),
        ABOUT_LICENSE("许可 License", "License"),
        ABOUT_LICENSE_VALUE("MIT（仅本 Mod 源码与程序化资源）", "MIT (this mod's source and procedural resources only)"),
        ABOUT_REUSE_TITLE("在其他 Mod 中复用", "Reuse in other mods"),
        ABOUT_REUSE_MSG("公开入口：sheep.adwaita.AdwaitaTheme（主题令牌、模式切换、配置、订阅）与 sheep.adwaita.ui.AdwaitaUi（按钮、输入框、开关、滑块、选择框、卡片、列表行、对话框、Toast 等控件工厂）。\n\n用法：AdwaitaTheme.get().tokens() 读取令牌；new AdwaitaUi(ctx) 创建控件，例如 ui.primaryButton(\"OK\", () -> {}).height(48)。若跨 Mod 类加载不可保证，可复制本 Mod 源码包或仅参考本页面实现，详见 README。", "Public entry points: sheep.adwaita.AdwaitaTheme (tokens, mode switch, config, listeners) and sheep.adwaita.ui.AdwaitaUi (factory for buttons, fields, switches, sliders, selects, cards, list rows, dialogs and toasts).\n\nUsage: AdwaitaTheme.get().tokens() for tokens; new AdwaitaUi(ctx) for widgets, e.g. ui.primaryButton(\"OK\", () -> {}).height(48). If cross-mod classloading is not guaranteed, copy this mod's source package or use this page as a reference; see README."),
        ABOUT_COMPLIANCE_TITLE("合规与资源释放", "Compliance & resource lifecycle"),
        ABOUT_COMPLIANCE_MSG("不修改游戏原始文件，不携带游戏资源、APK 或字体文件；所有圆角、描边、焦点环、阴影与图标均由 Pixmap / Texture / NinePatch 程序化生成并按主题缓存，在 GameShutdownEvent 时统一释放。日志统一带 [sheep-adwaita] 前缀。", "No game files are modified and no game assets, APKs or font files are bundled. Rounded shapes, borders, focus rings, shadows and icons are generated procedurally via Pixmap / Texture / NinePatch, cached per theme and released on GameShutdownEvent. Logs use the [sheep-adwaita] prefix."),
        THEME_LIGHT_NAME("浅色 Light", "Light"),
        THEME_DARK_NAME("深色 Dark", "Dark"),
        LANG_ZH_NAME("中文", "Chinese"),
        LANG_EN_NAME("English", "English"),
        BADGE_NEW("新版", "NEW"),
        BADGE_BETA("测试", "BETA"),
        BADGE_OK("完成", "OK"),
        ABOUT_ICON_LETTER("A", "A");

        private final String zh;
        private final String en;

        Text(String zh, String en) {
            this.zh = zh;
            this.en = en;
        }

        public String zh() {
            return zh;
        }

        public String en() {
            return en;
        }
    }

    public static String t(Text key, String language, Object... args) {
        if (key == null) {
            return "";
        }
        boolean en = ThemePreferences.LANG_EN.equals(ThemePreferences.normalizeLanguage(language));
        String raw = en ? key.en() : key.zh();
        if (args == null || args.length == 0) {
            return raw;
        }
        String out = raw;
        for (int i = 0; i < args.length; i++) {
            out = out.replace("{" + i + "}", String.valueOf(args[i]));
        }
        return out;
    }
}
