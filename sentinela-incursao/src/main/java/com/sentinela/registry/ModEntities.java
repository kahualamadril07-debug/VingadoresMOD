package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.entity.MissileEntity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEntities {
	private ModEntities() {}

	public static final EntityType<MissileEntity> MISSILE = Registry.register(
			Registries.ENTITY_TYPE,
			SentinelaMod.id("missile"),
			EntityType.Builder.<MissileEntity>create(MissileEntity::new, SpawnGroup.MISC)
					.dimensions(0.8f, 0.8f)
					.maxTrackingRange(16)
					.trackingTickInterval(1)
					.makeFireImmune()
					.build("missile"));

	public static void init() {}
}
