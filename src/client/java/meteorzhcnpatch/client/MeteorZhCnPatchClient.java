package meteorzhcnpatch.client;

import meteorzhcnpatch.Translator;
import net.fabricmc.api.ClientModInitializer;

public class MeteorZhCnPatchClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// 1. 首先加载简体中文语言包
		Translator.init();
		// 2. 遍历所有已加载的 meteor-client 模块和设置，应用中文翻译
		//    这是必要的，因为模块可能在 init() 之前就已构建完成
		Translator.translateAll();
	}
}
