package io.github.kodysimpson.frontier.survival;

import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.server.level.ServerPlayer;

/**
 * Clamped access to Frontier's player survival statistics.
 */
public final class SurvivalData {
	public static final int MIN_STAT = 0;
	public static final int MAX_STAT = 20;
	public static final int DEFAULT_STAT = MAX_STAT;

	public static int getHydration(ServerPlayer player) {
		return get(player, FrontierAttachments.HYDRATION);
	}

	public static int setHydration(ServerPlayer player, int value) {
		return set(player, FrontierAttachments.HYDRATION, value);
	}

	public static int addHydration(ServerPlayer player, int amount) {
		return add(player, FrontierAttachments.HYDRATION, amount);
	}

	public static int getStamina(ServerPlayer player) {
		return get(player, FrontierAttachments.STAMINA);
	}

	public static int setStamina(ServerPlayer player, int value) {
		return set(player, FrontierAttachments.STAMINA, value);
	}

	public static int addStamina(ServerPlayer player, int amount) {
		return add(player, FrontierAttachments.STAMINA, amount);
	}

	private static int get(ServerPlayer player, AttachmentType<Integer> type) {
		int storedValue = player.getAttachedOrCreate(type);
		int clampedValue = clamp(storedValue);

		if (clampedValue != storedValue) {
			player.setAttached(type, clampedValue);
		}

		return clampedValue;
	}

	private static int set(ServerPlayer player, AttachmentType<Integer> type, int value) {
		int clampedValue = clamp(value);

		if (clampedValue != get(player, type)) {
			player.setAttached(type, clampedValue);
		}

		return clampedValue;
	}

	private static int add(ServerPlayer player, AttachmentType<Integer> type, int amount) {
		return set(player, type, clamp((long) get(player, type) + amount));
	}

	private static int clamp(long value) {
		return (int) Math.max(MIN_STAT, Math.min(MAX_STAT, value));
	}

	private SurvivalData() {
	}
}
