package io.github.kodysimpson.frontier.entity;

import io.github.kodysimpson.frontier.Frontier;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * Entity types and default attributes owned by Frontier.
 */
public final class FrontierEntities {
	public static final ResourceKey<EntityType<?>> BOAR_KEY = ResourceKey.create(
			Registries.ENTITY_TYPE,
			Frontier.id("boar")
	);

	public static final EntityType<BoarEntity> BOAR = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			BOAR_KEY,
			EntityType.Builder.of(BoarEntity::new, MobCategory.CREATURE)
					.sized(1.0F, 0.9F)
					.build(BOAR_KEY)
	);

	public static void initialize() {
		SpawnPlacements.register(
				BOAR,
				SpawnPlacementTypes.ON_GROUND,
				Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
				BoarEntity::checkBoarSpawnRules
		);
		BiomeModifications.addSpawn(
				context -> context.hasTag(BiomeTags.IS_FOREST) || context.hasTag(BiomeTags.IS_TAIGA),
				MobCategory.CREATURE,
				BOAR,
				6,
				2,
				4
		);
		FabricDefaultAttributeRegistry.register(
				BOAR,
				Mob.createMobAttributes()
						.add(Attributes.MAX_HEALTH, 20.0D)
						.add(Attributes.MOVEMENT_SPEED, 0.27D)
						.add(Attributes.ATTACK_DAMAGE, 5.0D)
						.add(Attributes.FOLLOW_RANGE, 20.0D)
						.add(Attributes.ATTACK_KNOCKBACK, 0.5D)
		);
		Frontier.LOGGER.info("Registered entity {}.", BuiltInRegistries.ENTITY_TYPE.getKey(BOAR));
	}

	private FrontierEntities() {
	}
}
