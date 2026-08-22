package io.github.kodysimpson.frontier.item;

import java.util.function.Function;

import io.github.kodysimpson.frontier.Frontier;
import io.github.kodysimpson.frontier.component.CanteenContents;
import io.github.kodysimpson.frontier.component.FrontierDataComponents;
import io.github.kodysimpson.frontier.entity.FrontierEntities;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SpawnEggItem;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.food.FoodProperties;

/**
 * Item instances registered by Frontier.
 */
public final class FrontierItems {
	private static final FoodProperties RAW_BOAR_MEAT_FOOD = new FoodProperties.Builder()
			.nutrition(3)
			.saturationModifier(0.3F)
			.build();
	private static final FoodProperties COOKED_BOAR_MEAT_FOOD = new FoodProperties.Builder()
			.nutrition(8)
			.saturationModifier(0.8F)
			.build();
	private static final FoodProperties BOAR_STEW_FOOD = new FoodProperties.Builder()
			.nutrition(10)
			.saturationModifier(0.8F)
			.build();

	private static final Consumable BANDAGE_CONSUMABLE = Consumable.builder()
			.consumeSeconds(1.6F)
			.onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 0)))
			.build();

	public static final Item FLINT_KNIFE = register(
			FrontierItemKeys.FLINT_KNIFE,
			FlintKnifeItem::new,
			new Item.Properties().durability(64)
	);

	public static final Item PLANT_FIBER = register(
			FrontierItemKeys.PLANT_FIBER,
			Item::new,
			new Item.Properties()
	);

	public static final Item ROPE = register(
			FrontierItemKeys.ROPE,
			Item::new,
			new Item.Properties()
	);

	public static final Item WILD_HERBS = register(
			FrontierItemKeys.WILD_HERBS,
			Item::new,
			new Item.Properties()
	);

	public static final Item ROCK_SALT = register(
			FrontierItemKeys.ROCK_SALT,
			Item::new,
			new Item.Properties()
	);

	public static final Item BANDAGE = register(
			FrontierItemKeys.BANDAGE,
			BandageItem::new,
			new Item.Properties()
					.stacksTo(16)
					.component(DataComponents.CONSUMABLE, BANDAGE_CONSUMABLE)
	);

	public static final Item CANTEEN = register(
			FrontierItemKeys.CANTEEN,
			CanteenItem::new,
			new Item.Properties()
					.stacksTo(1)
					.component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)
					.component(FrontierDataComponents.CANTEEN_CONTENTS, CanteenContents.EMPTY)
	);

	public static final Item HERBAL_TEA = register(
			FrontierItemKeys.HERBAL_TEA,
			properties -> new RestorativeConsumableItem(properties, 5, 6),
			new Item.Properties()
					.stacksTo(16)
					.component(DataComponents.CONSUMABLE, Consumables.DEFAULT_DRINK)
					.usingConvertsTo(Items.GLASS_BOTTLE)
	);

	public static final Item HERB_STEW = register(
			FrontierItemKeys.HERB_STEW,
			properties -> new RestorativeConsumableItem(properties, 3, 2),
			new Item.Properties()
					.stacksTo(16)
					.food(new FoodProperties.Builder()
							.nutrition(6)
							.saturationModifier(0.6F)
							.build(), Consumables.DEFAULT_FOOD)
					.usingConvertsTo(Items.BOWL)
	);

	public static final Item BOAR_SPAWN_EGG = register(
			FrontierItemKeys.BOAR_SPAWN_EGG,
			SpawnEggItem::new,
			new Item.Properties().spawnEgg(FrontierEntities.BOAR)
	);

	public static final Item RAW_BOAR_MEAT = register(
			FrontierItemKeys.RAW_BOAR_MEAT,
			Item::new,
			new Item.Properties().food(RAW_BOAR_MEAT_FOOD, Consumables.DEFAULT_FOOD)
	);

	public static final Item COOKED_BOAR_MEAT = register(
			FrontierItemKeys.COOKED_BOAR_MEAT,
			Item::new,
			new Item.Properties().food(COOKED_BOAR_MEAT_FOOD, Consumables.DEFAULT_FOOD)
	);

	public static final Item BOAR_HIDE = register(
			FrontierItemKeys.BOAR_HIDE,
			Item::new,
			new Item.Properties()
	);

	public static final Item BOAR_STEW = register(
			FrontierItemKeys.BOAR_STEW,
			properties -> new RestorativeConsumableItem(properties, 4, 4),
			new Item.Properties()
					.stacksTo(1)
					.food(BOAR_STEW_FOOD, Consumables.DEFAULT_FOOD)
					.usingConvertsTo(Items.BOWL)
	);

	private static Item register(
			ResourceKey<Item> itemKey,
			Function<Item.Properties, Item> itemFactory,
			Item.Properties properties
	) {
		Item item = itemFactory.apply(properties.setId(itemKey));
		return Registry.register(BuiltInRegistries.ITEM, itemKey, item);
	}

	/**
	 * Loading this class evaluates its static fields and registers every item above.
	 */
	public static void initialize() {
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(FLINT_KNIFE));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(PLANT_FIBER));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(ROPE));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(WILD_HERBS));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(ROCK_SALT));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(BANDAGE));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(CANTEEN));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(HERBAL_TEA));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(HERB_STEW));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(BOAR_SPAWN_EGG));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(RAW_BOAR_MEAT));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(COOKED_BOAR_MEAT));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(BOAR_HIDE));
		Frontier.LOGGER.info("Registered item {}.", BuiltInRegistries.ITEM.getKey(BOAR_STEW));
	}

	private FrontierItems() {
	}
}
