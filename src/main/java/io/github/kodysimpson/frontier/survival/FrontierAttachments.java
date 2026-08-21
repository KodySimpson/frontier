package io.github.kodysimpson.frontier.survival;

import com.mojang.serialization.Codec;
import io.github.kodysimpson.frontier.Frontier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;

/**
 * Persistent survival statistics attached to each player.
 */
public final class FrontierAttachments {
	private static final Codec<Integer> SURVIVAL_STAT_CODEC = Codec.intRange(
			SurvivalData.MIN_STAT,
			SurvivalData.MAX_STAT
	);

	public static final AttachmentType<Integer> HYDRATION = register("hydration");
	public static final AttachmentType<Integer> STAMINA = register("stamina");

	private static AttachmentType<Integer> register(String path) {
		return AttachmentRegistry.<Integer>create(
				Frontier.id(path),
				builder -> builder
						.initializer(() -> SurvivalData.DEFAULT_STAT)
						.persistent(SURVIVAL_STAT_CODEC)
						.syncWith(ByteBufCodecs.VAR_INT, AttachmentSyncPredicate.targetOnly())
		);
	}

	public static void initialize() {
		Frontier.LOGGER.info("Registered attachment {}.", HYDRATION.identifier());
		Frontier.LOGGER.info("Registered attachment {}.", STAMINA.identifier());
	}

	private FrontierAttachments() {
	}
}
