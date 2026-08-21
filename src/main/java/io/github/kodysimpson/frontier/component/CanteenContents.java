package io.github.kodysimpson.frontier.component;

import java.util.function.Consumer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponentGetter;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipProvider;

/**
 * Immutable, serialized state stored on each Canteen item stack.
 */
public record CanteenContents(int servings, boolean purified) implements TooltipProvider {
	public static final int MAX_SERVINGS = 4;
	public static final CanteenContents EMPTY = new CanteenContents(0, false);

	public static final Codec<CanteenContents> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.intRange(0, MAX_SERVINGS)
					.optionalFieldOf("servings", 0)
					.forGetter(CanteenContents::servings),
			Codec.BOOL
					.optionalFieldOf("purified", false)
					.forGetter(CanteenContents::purified)
	).apply(instance, CanteenContents::new));

	public static final StreamCodec<RegistryFriendlyByteBuf, CanteenContents> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT,
			CanteenContents::servings,
			ByteBufCodecs.BOOL,
			CanteenContents::purified,
			CanteenContents::new
	);

	public CanteenContents {
		if (servings < 0 || servings > MAX_SERVINGS) {
			throw new IllegalArgumentException("Canteen servings must be between 0 and " + MAX_SERVINGS);
		}

		if (servings == 0) {
			purified = false;
		}
	}

	@Override
	public void addToTooltip(
			Item.TooltipContext context,
			Consumer<Component> tooltip,
			TooltipFlag flag,
			DataComponentGetter components
	) {
		if (servings == 0) {
			tooltip.accept(
					Component.translatable("tooltip.frontier.canteen.empty")
							.withStyle(ChatFormatting.GRAY)
			);
			return;
		}

		tooltip.accept(
				Component.translatable("tooltip.frontier.canteen.water", servings)
						.withStyle(ChatFormatting.GRAY)
		);
		tooltip.accept(
				Component.translatable(
						purified
								? "tooltip.frontier.canteen.purified"
								: "tooltip.frontier.canteen.untreated"
				).withStyle(purified ? ChatFormatting.AQUA : ChatFormatting.YELLOW)
		);
	}
}
