package distinct.guis.client;

import distinct.guis.client.config.DistinctConfig;
import net.fabricmc.api.ClientModInitializer;

public class DistinctGUIsClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		DistinctConfig.load();
		HudScaler.register();
	}
}
