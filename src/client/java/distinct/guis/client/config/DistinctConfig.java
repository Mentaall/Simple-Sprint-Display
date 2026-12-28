package distinct.guis.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import distinct.guis.DistinctGUIs;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class DistinctConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Type MAP_TYPE = new TypeToken<Map<String, Integer>>() {}.getType();
	private static final Map<GuiTarget, Integer> VALUES = new EnumMap<>(GuiTarget.class);

	private DistinctConfig() {}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("distinctguis.json");
	}

	public static int get(GuiTarget target) {
		return VALUES.getOrDefault(target, 0);
	}

	public static void set(GuiTarget target, int scale) {
		if (scale <= 0) {
			VALUES.remove(target);
		} else {
			VALUES.put(target, scale);
		}
	}

	public static void resetAll() {
		VALUES.clear();
	}

	public static void load() {
		VALUES.clear();
		Path p = file();
		if (!Files.exists(p)) {
			return;
		}
		try (Reader r = Files.newBufferedReader(p)) {
			Map<String, Integer> raw = GSON.fromJson(r, MAP_TYPE);
			if (raw == null) {
				return;
			}
			for (GuiTarget t : GuiTarget.values()) {
				Integer v = raw.get(t.key());
				if (v != null && v > 0) {
					VALUES.put(t, v);
				}
			}
		} catch (Exception e) {
			DistinctGUIs.LOGGER.error("Could not read distinctguis.json, using defaults", e);
		}
	}

	public static void save() {
		Map<String, Integer> raw = new LinkedHashMap<>();
		for (GuiTarget t : GuiTarget.values()) {
			raw.put(t.key(), get(t));
		}
		try (Writer w = Files.newBufferedWriter(file())) {
			GSON.toJson(raw, MAP_TYPE, w);
		} catch (IOException e) {
			DistinctGUIs.LOGGER.error("Could not save distinctguis.json", e);
		}
	}
}
