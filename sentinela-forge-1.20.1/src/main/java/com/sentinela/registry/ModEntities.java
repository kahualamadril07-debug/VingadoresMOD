package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.entity.EarthSoldierEntity;
import com.sentinela.entity.MissileEntity;
import com.sentinela.entity.SentinelaEntity;
import com.sentinela.entity.VoidEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModEntities {
	private ModEntities() {}

	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
			DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, SentinelaMod.MOD_ID);

	public static final RegistryObject<EntityType<MissileEntity>> MISSILE = ENTITY_TYPES.register("missile",
			() -> EntityType.Builder.<MissileEntity>of(MissileEntity::new, MobCategory.MISC)
					.sized(0.8f, 0.8f).clientTrackingRange(64).updateInterval(1).fireImmune().build("missile"));
	public static final RegistryObject<EntityType<EarthSoldierEntity>> EARTH_SOLDIER = ENTITY_TYPES.register("soldado_da_terra_2",
			() -> EntityType.Builder.<EarthSoldierEntity>of(EarthSoldierEntity::new, MobCategory.MONSTER)
					.sized(0.7f, 2.0f).clientTrackingRange(64).build("soldado_da_terra_2"));
	public static final RegistryObject<EntityType<SentinelaEntity>> SENTINELA = ENTITY_TYPES.register("sentinela",
			() -> EntityType.Builder.<SentinelaEntity>of(SentinelaEntity::new, MobCategory.MISC)
					.sized(0.8f, 2.2f).clientTrackingRange(64).build("sentinela"));
	public static final RegistryObject<EntityType<VoidEntity>> VOID = ENTITY_TYPES.register("o_vazio",
			() -> EntityType.Builder.<VoidEntity>of(VoidEntity::new, MobCategory.MONSTER)
					.sized(1.2f, 3.2f).clientTrackingRange(80).build("o_vazio"));

	/** Atributos vivem no bus de mods (equivale ao FabricDefaultAttributeRegistry do Fabric). */
	public static void registerAttributes(EntityAttributeCreationEvent event) {
		event.put(EARTH_SOLDIER.get(), Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 34.0)
				.add(Attributes.ATTACK_DAMAGE, 6.0)
				.add(Attributes.MOVEMENT_SPEED, 0.27).build());
		event.put(SENTINELA.get(), Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 500.0)
				.add(Attributes.MOVEMENT_SPEED, 0.30).build());
		event.put(VOID.get(), Mob.createMobAttributes()
				.add(Attributes.MAX_HEALTH, 240.0)
				.add(Attributes.ATTACK_DAMAGE, 18.0)
				.add(Attributes.MOVEMENT_SPEED, 0.22)
				.add(Attributes.KNOCKBACK_RESISTANCE, 0.9).build());
	}
}
