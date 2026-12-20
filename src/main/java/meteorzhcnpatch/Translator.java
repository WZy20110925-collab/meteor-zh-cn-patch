package meteorzhcnpatch;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/**
 * 翻译引擎：从资源包中的 lang 文件加载中文翻译，
 * 并在运行时通过 Mixin 将 meteor-client 的硬编码英文模块名/设置名替换为中文。
 *
 * 该类复用了 Meteor-I18n-Support 的设计思路：
 * - en_us.json 存放原始英文键值（作为键名规范）
 * - zh_cn.json 存放对应的简体中文翻译
 * - 翻译键采用 Module.Meteor.<模块名> 和 Setting.Meteor.<设置名> 等命名空间
 *
 * Translator 只负责加载语言包和查询翻译，不直接操作 Module/Setting 字段。
 * 字段修改由 ModuleMixin / SettingMixin 在构造时通过 @Shadow @Mutable 完成。
 */
public final class Translator {
	private static final Logger LOGGER = LoggerFactory.getLogger("meteor-zh-cn-patch");
	private static final Gson GSON = new Gson();

	private static Map<String, String> TRANSLATIONS = new HashMap<>();
	private static boolean initialized = false;

	private Translator() {
		// 工具类，不允许实例化
	}

	/**
	 * 加载指定语言的翻译文件。当前仅支持 zh_cn（简体中文）。
	 */
	public static void loadLanguage(String languageCode) {
		if (initialized) {
			return;
		}

		String path = String.format("assets/meteor-zh-cn-patch/lang/%s.json", languageCode);
		InputStream is = null;

		try {
			is = Translator.class.getClassLoader().getResourceAsStream(path);
			if (is == null) {
				// 尝试从类路径根目录加载（Fabric 资源加载器）
				is = Translator.class.getResourceAsStream("/" + path);
			}
			if (is == null) {
				LOGGER.warn("未找到语言文件: {}", path);
				return;
			}

			try (BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {
				JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
				root.entrySet().forEach(entry -> TRANSLATIONS.put(entry.getKey(), entry.getValue().getAsString()));
			}

			initialized = true;
			LOGGER.info("已加载 {} 条简体中文翻译", TRANSLATIONS.size());
		} catch (Exception e) {
			LOGGER.warn("加载语言文件失败: {}", path, e);
		}
	}

	/**
	 * 根据键名获取翻译文本。如果找不到翻译，返回原始键。
	 */
	public static String translate(String key) {
		if (!initialized) {
			return key;
		}
		String result = TRANSLATIONS.get(key);
		return result != null ? result : key;
	}

	/**
	 * 判断翻译系统是否已初始化（语言包已加载）。
	 */
	public static boolean isInitialized() {
		return initialized;
	}

	/**
	 * 初始化翻译系统，加载简体中文语言包。
	 */
	public static void init() {
		loadLanguage("zh_cn");
	}
}
