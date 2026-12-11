package ro.ophe.manifest;

import com.google.gson.GsonBuilder;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.text.Text;

public class ManifestConfig implements ModMenuApi {

    public static ConfigClassHandler<ManifestConfig> HANDLER = ConfigClassHandler.createBuilder(ManifestConfig.class)
            .id(Manifest.id("manifest_config"))
            .serializer(config -> GsonConfigSerializerBuilder.create(config)
                    .setPath(FabricLoader.getInstance().getConfigDir().resolve("manifest.json"))
                    .appendGsonBuilder(GsonBuilder::setPrettyPrinting)
                    .setJson5(false)
                    .build())
            .build();

    @SerialEntry
    public static boolean alwaysDragonEgg = true;

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parentScreen -> YetAnotherConfigLib.createBuilder()
                    .title(Text.empty())
                    .category(ConfigCategory.createBuilder()
                            .name(Text.translatable("manifest.config.category"))
                            .group(OptionGroup.createBuilder()
                                    .name(Text.translatable("manifest.config.overrides"))
                                    .description(OptionDescription.of(Text.translatable("manifest.config.overrides.desc")))
                                    .option(Option.<Boolean>createBuilder()
                                            .name(Text.translatable("manifest.config.overrides.dragon_egg"))
                                            .description(OptionDescription.of(Text.translatable("manifest.config.overrides.dragon_egg.desc")))
                                            .binding(true, () -> ManifestConfig.alwaysDragonEgg, newVal -> ManifestConfig.alwaysDragonEgg = newVal)
                                            .controller(BooleanControllerBuilder::create)
                                            .build())
                                    .build())
                            .build())
                    .build()
                    .generateScreen(parentScreen);
    }
}
