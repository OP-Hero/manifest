package ro.ophe.manifest;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.minecraft.util.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Manifest implements ModInitializer {
	public static final String MOD_ID = "manifest";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ManifestConfig.HANDLER.load();

		ServerLifecycleEvents.SERVER_STOPPING.register(server ->  ManifestConfig.HANDLER.save());
	}

	public static Identifier id(String path) {
		return Identifier.of(MOD_ID, path);
	}
}
