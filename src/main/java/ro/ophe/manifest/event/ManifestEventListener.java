package ro.ophe.manifest.event;

import net.minecraft.resource.ResourceManager;
import ro.ophe.manifest.config.ManifestConfig;

public class ManifestEventListener {

    public static void onServerDataReload(ResourceManager manager) {
        ManifestConfig.load();
    }
}
