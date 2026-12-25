package ro.ophe.manifest;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resource.ResourceManager;
import net.minecraft.resource.ResourceType;
import net.minecraft.resource.SynchronousResourceReloader;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ro.ophe.manifest.config.ManifestConfig;
import ro.ophe.manifest.event.ManifestEventListener;
import ro.ophe.manifest.registry.ManifestBlocks;
import ro.ophe.manifest.registry.ManifestItems;
import ro.ophe.manifest.registry.ManifestStuff;

public class Manifest implements ModInitializer {
	public static final String MOD_ID = "manifest";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ManifestConfig.load();

		ResourceLoader.get(ResourceType.SERVER_DATA).registerReloader(id("on_load"), new SynchronousResourceReloader() {
			@Override
			public void reload(ResourceManager manager) {
				ManifestEventListener.onServerDataReload(manager);
			}
		});

		ManifestBlocks.init();
		ManifestItems.init();
		ManifestStuff.init();
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
