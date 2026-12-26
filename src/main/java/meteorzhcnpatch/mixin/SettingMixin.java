package meteorzhcnpatch.mixin;

import meteorzhcnpatch.Translator;
import meteordevelopment.meteorclient.settings.Setting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 将 meteor-client 的 Setting 字段在构造时翻译为中文。
 * 通过 Mixin @Shadow @Mutable 直接访问 Setting 的 public final 字段 name 和 description，
 * 在构造方法尾部将硬编码的英文名称替换为简体中文。
 * 这与 Meteor-I18n-Support 的做法保持一致。
 */
@Mixin(Setting.class)
public class SettingMixin {
	@Shadow
	@Mutable
	public String name;

	@Shadow
	@Mutable
	public String title;

	@Shadow
	@Mutable
	public String description;

	@Inject(at = @At("TAIL"), method = "<init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Object;Ljava/util/function/Consumer;Ljava/util/function/Consumer;Lmeteordevelopment/meteorclient/settings/IVisible;)V")
	private void onConstruct(CallbackInfo info) {
		if (!Translator.isInitialized()) {
			return;
		}
		String originalName = name;
		String nameKey = "Setting.Meteor." + originalName.toLowerCase().replace(' ', '-');
		String translatedName = Translator.translate(nameKey);
		System.out.println("SettingMixin: name=" + originalName + " title_before=" + title + " nameKey=" + nameKey + " translated=" + translatedName);
		if (!translatedName.equals(nameKey) && !translatedName.isEmpty()) {
			name = translatedName;
			title = translatedName;
			System.out.println("SettingMixin: title set to=" + title + " (readback=" + title + ")");
		}

		String descKey = nameKey + ".Description";
		String translatedDesc = Translator.translate(descKey);
		if (!translatedDesc.equals(descKey) && !translatedDesc.isEmpty()) {
			description = translatedDesc;
		}
	}
}
