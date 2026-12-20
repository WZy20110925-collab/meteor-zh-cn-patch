package meteorzhcnpatch;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import meteordevelopment.meteorclient.settings.Setting;
import meteordevelopment.meteorclient.systems.modules.Module;
import meteordevelopment.meteorclient.systems.modules.Modules;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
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
 * 重要：由于 meteor-client 的 Module 和 Setting 实例可能在 Translator.init()
 * 之前就已构建完成，因此提供 translateAll() 方法主动遍历所有已加载的
 * 模块和设置来应用翻译。
 */
public final class Translator {
	private static final Logger LOGGER = LoggerFactory.getLogger("meteor-zh-cn-patch");
	private static final Gson GSON = new Gson();

	private static final Map<String, String> TRANSLATIONS = new HashMap<>();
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
	 * 翻译 Module 的名称和描述字段。
	 * 直接访问 Module 的 public 字段 name 和 description。
	 */
	public static void translateModule(Module module) {
		if (!initialized) {
			return;
		}
		String originalName = module.getName();
		String nameKey = "Module.Meteor." + originalName.toLowerCase().replace(' ', '-');
		String translatedName = translate(nameKey);
		if (!translatedName.equals(nameKey)) {
			module.name = translatedName;
		}

		String descKey = nameKey + ".Description";
		String translatedDesc = translate(descKey);
		if (!translatedDesc.equals(descKey) && !translatedDesc.isEmpty()) {
			module.description = translatedDesc;
		}
	}

	/**
	 * 翻译 Setting 的名称和描述字段。
	 * 直接访问 Setting 的 public 字段 name 和 description。
	 */
	public static void translateSetting(Setting<?> setting) {
		if (!initialized) {
			return;
		}
		String originalName = setting.name;
		String nameKey = "Setting.Meteor." + originalName.toLowerCase().replace(' ', '-');
		String translatedName = translate(nameKey);
		if (!translatedName.equals(nameKey)) {
			setting.name = translatedName;
		}

		String descKey = nameKey + ".Description";
		String translatedDesc = translate(descKey);
		if (!translatedDesc.equals(descKey) && !translatedDesc.isEmpty()) {
			setting.description = translatedDesc;
		}
	}

	/**
	 * 遍历所有已加载的 Module 及其 Setting，应用中文翻译。
	 * 这是解决“Translator.init() 在模块构造后才调用”导致的翻译不生效问题的关键。
	 */
	public static void translateAll() {
		if (!initialized) {
			return;
		}

		// 翻译所有模块及其内部设置
		List<Module> allModules = Modules.getAll();
		int moduleCount = 0;
		int settingCount = 0;

		for (Module module : allModules) {
			translateModule(module);
			moduleCount++;

			// 翻译该模块的所有 settings
			try {
				List<Setting<?>> moduleSettings = module.settings;
				for (Setting<?> setting : moduleSettings) {
					translateSetting(setting);
					settingCount++;
				}
			} catch (Exception e) {
				LOGGER.debug("无法获取模块 {} 的设置: {}", module.getName(), e.getMessage());
			}
		}

		LOGGER.info("已翻译 {} 个模块，{} 个设置", moduleCount, settingCount);
	}

	/**
	 * 初始化翻译系统，加载简体中文语言包。
	 */
	public static void init() {
		loadLanguage("zh_cn");
	}
}
