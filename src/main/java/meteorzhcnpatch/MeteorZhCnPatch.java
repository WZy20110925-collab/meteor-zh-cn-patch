package meteorzhcnpatch;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MeteorZhCnPatch implements ModInitializer {
	public static final String MOD_ID = "meteor-zh-cn-patch";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Meteor 中文汉化补丁已加载 - 准备为 meteor-client 提供简体中文翻译");
		Translator.init();
	}
}
