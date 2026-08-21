package io.github.kodysimpson.frontier.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.github.kodysimpson.frontier.block.FrontierBlocks;
import io.github.kodysimpson.frontier.item.FrontierItems;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.item.ItemStack;

/**
 * Server commands that expose Frontier's survival systems.
 */
public final class FrontierCommands {
	private static final int DEFAULT_FIBER_AMOUNT = 1;
	private static final int KIT_FIBER_AMOUNT = 16;
	private static final int KIT_ROPE_AMOUNT = 4;
	private static final int KIT_HERBS_AMOUNT = 4;
	private static final int KIT_SALT_AMOUNT = 4;
	private static final int KIT_BANDAGE_AMOUNT = 2;
	private static final int KIT_MARKER_AMOUNT = 8;
	private static final int MAX_FIBER_AMOUNT = 64;

	public static void initialize() {
		CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> dispatcher.register(
				Commands.literal("survival")
						.executes(FrontierCommands::showStatus)
						.then(Commands.literal("kit")
								.requires(FrontierCommands::hasModeratorPermission)
								.executes(FrontierCommands::giveFieldcraftKit))
						.then(Commands.literal("fiber")
								.requires(FrontierCommands::hasModeratorPermission)
								.executes(context -> giveFiber(context, DEFAULT_FIBER_AMOUNT))
								.then(Commands.argument("amount", IntegerArgumentType.integer(1, MAX_FIBER_AMOUNT))
										.executes(context -> giveFiber(
												context,
												IntegerArgumentType.getInteger(context, "amount")
										))))
		));
	}

	private static boolean hasModeratorPermission(CommandSourceStack source) {
		return source.permissions().hasPermission(Permissions.COMMANDS_MODERATOR);
	}

	private static int showStatus(CommandContext<CommandSourceStack> context) {
		context.getSource().sendSuccess(
				() -> Component.translatable("command.frontier.survival.status"),
				false
		);
		return Command.SINGLE_SUCCESS;
	}

	private static int giveFieldcraftKit(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayerOrException();

		giveOrDrop(player, new ItemStack(FrontierItems.FLINT_KNIFE));
		giveOrDrop(player, new ItemStack(FrontierItems.PLANT_FIBER, KIT_FIBER_AMOUNT));
		giveOrDrop(player, new ItemStack(FrontierItems.ROPE, KIT_ROPE_AMOUNT));
		giveOrDrop(player, new ItemStack(FrontierItems.WILD_HERBS, KIT_HERBS_AMOUNT));
		giveOrDrop(player, new ItemStack(FrontierItems.ROCK_SALT, KIT_SALT_AMOUNT));
		giveOrDrop(player, new ItemStack(FrontierItems.BANDAGE, KIT_BANDAGE_AMOUNT));
		giveOrDrop(player, new ItemStack(FrontierBlocks.TRAIL_MARKER.asItem(), KIT_MARKER_AMOUNT));

		source.sendSuccess(
				() -> Component.translatable("command.frontier.survival.kit.success"),
				true
		);
		return Command.SINGLE_SUCCESS;
	}

	private static int giveFiber(CommandContext<CommandSourceStack> context, int amount) throws CommandSyntaxException {
		CommandSourceStack source = context.getSource();
		ServerPlayer player = source.getPlayerOrException();

		giveOrDrop(player, new ItemStack(FrontierItems.PLANT_FIBER, amount));
		source.sendSuccess(
				() -> Component.translatable("command.frontier.survival.fiber.success", amount),
				true
		);
		return Command.SINGLE_SUCCESS;
	}

	/**
	 * Inserts everything that fits and drops any remainder at the player's feet.
	 */
	private static void giveOrDrop(ServerPlayer player, ItemStack stack) {
		player.getInventory().placeItemBackInInventory(stack);
	}

	private FrontierCommands() {
	}
}
