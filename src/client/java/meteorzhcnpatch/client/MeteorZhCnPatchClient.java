package meteorzhcnpatch.client;

import meteorzhcnpatch.Translator;
import net.fabricmc.api.ClientModInitializer;

public class MeteorZhCnPatchClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		// 加载简体中文语言包，随后构造的 Module/Setting 实例会通过 Mixin 自动翻译
		Translator.init();
	}
}
