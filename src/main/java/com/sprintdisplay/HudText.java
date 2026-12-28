package com.sprintdisplay;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class HudText {
	public enum State { TOGGLED, HELD, VANILLA }

	public static List<String> lines(Config c, State state) {
		String word = c.word;
		String how = switch (state) {
			case TOGGLED -> c.toggledWord;
			case HELD -> c.heldWord;
			case VANILLA -> c.vanillaWord;
		};
		String text = switch (c.hudMode) {
			case DETAILED -> "[" + word + " (" + how + ")]";
			case BRACKETED -> "[" + word + "]";
			case SIMPLE -> word;
			case STATE_ONLY -> how;
			case ARROWS -> "\u00bb " + word + " \u00ab";
			case CHEVRON -> ">> " + word;
			case DASHED -> "- " + word + " -";
			case STACKED -> word + "|" + how;
			case CUSTOM -> c.customFormat
					.replace("{word}", word.replace("|", ""))
					.replace("{state}", how.replace("|", ""));
		};
		if (c.textCase == Config.TextCase.UPPER) text = text.toUpperCase(Locale.ROOT);
		if (c.textCase == Config.TextCase.LOWER) text = text.toLowerCase(Locale.ROOT);

		List<String> out = new ArrayList<>();
		for (String line : text.split("\\|")) {
			if (!line.isEmpty()) out.add(line);
		}
		return out;
	}
}
