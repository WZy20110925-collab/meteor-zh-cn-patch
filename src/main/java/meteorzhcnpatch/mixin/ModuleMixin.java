package meteorzhcnpatch.mixin;

import meteorzhcnpatch.Translator;
import meteorzhcnpatch.MeteorZhCnPatch;
import meteordevelopment.meteorclient.systems.modules.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将 meteor-client 的 Module 字段在构造时翻译为中文。
 * 通过 Mixin @Shadow @Mutable 直接访问 Module 的 public final 字段 name 和 description，
 * 在构造方法尾部将硬编码的英文名称替换为简体中文。
 * 这与 Meteor-I18n-Support 的做法保持一致。
 */
@Mixin(Module.class)
public class ModuleMixin {
	static {
		System.out.println("ModuleMixin class loaded!");
	}
	
	@Shadow
	@Mutable
	public String name;

	@Shadow
	@Mutable
	public String title;

	@Shadow
	@Mutable
	public String description;

	@Inject(at = @At("TAIL"), method = "<init>(Lmeteordevelopment/meteorclient/systems/modules/Category;Ljava/lang/String;Ljava/lang/String;)V")
	private void onConstruct(CallbackInfo info) {
		MeteorZhCnPatch.LOGGER.info("ModuleMixin.onConstruct called for: " + name);
		if (!Translator.isInitialized()) {
			MeteorZhCnPatch.LOGGER.warn("Translator not initialized!");
			return;
		}
		String originalName = name;
		String nameKey = "Module.Meteor." + originalName.toLowerCase().replace(' ', '-');
		String translatedName = Translator.translate(nameKey);
		MeteorZhCnPatch.LOGGER.info("  nameKey=" + nameKey + " translatedName=" + translatedName);
		if (!translatedName.equals(nameKey)) {
			name = translatedName;
			title = translatedName;
		}

		String descKey = nameKey + ".Description";
		String translatedDesc = Translator.translate(descKey);
		if (!translatedDesc.equals(descKey) && !translatedDesc.isEmpty()) {
			description = translatedDesc;
		}
	}
}
