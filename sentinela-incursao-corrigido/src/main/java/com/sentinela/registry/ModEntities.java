package com.sentinela.registry;

import com.sentinela.SentinelaMod;
import com.sentinela.entity.*;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;

public final class ModEntities {
    private ModEntities() {}
    public static final EntityType<MissileEntity> MISSILE = Registry.register(Registries.ENTITY_TYPE,
        SentinelaMod.id("missile"), EntityType.Builder.<MissileEntity>create(MissileEntity::new, SpawnGroup.MISC)
        .dimensions(0.8f, 0.8f).maxTrackingRange(64).trackingTickInterval(1).makeFireImmune().build("missile"));
    public static final EntityType<EarthSoldierEntity> EARTH_SOLDIER = Registry.register(Registries.ENTITY_TYPE,
        SentinelaMod.id("soldado_da_terra_2"), EntityType.Builder.<EarthSoldierEntity>create(EarthSoldierEntity::new, SpawnGroup.MONSTER)
        .dimensions(0.7f, 2.0f).maxTrackingRange(64).build("soldado_da_terra_2"));
    public static final EntityType<SentinelaEntity> SENTINELA = Registry.register(Registries.ENTITY_TYPE,
        SentinelaMod.id("sentinela"), EntityType.Builder.<SentinelaEntity>create(SentinelaEntity::new, SpawnGroup.MISC)
        .dimensions(0.8f, 2.2f).maxTrackingRange(64).build("sentinela"));
    public static final EntityType<VoidEntity> VOID = Registry.register(Registries.ENTITY_TYPE,
        SentinelaMod.id("o_vazio"), EntityType.Builder.<VoidEntity>create(VoidEntity::new, SpawnGroup.MONSTER)
        .dimensions(1.2f, 3.2f).maxTrackingRange(80).build("o_vazio"));
    public static void init() {
        FabricDefaultAttributeRegistry.register(EARTH_SOLDIER, net.minecraft.entity.mob.MobEntity.createMobAttributes()
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH, 34.0)
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0)
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.27).build());
        FabricDefaultAttributeRegistry.register(SENTINELA, net.minecraft.entity.mob.MobEntity.createMobAttributes()
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH, 500.0)
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.30).build());
        FabricDefaultAttributeRegistry.register(VOID, net.minecraft.entity.mob.MobEntity.createMobAttributes()
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MAX_HEALTH, 240.0)
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_ATTACK_DAMAGE, 18.0)
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.22)
            .add(net.minecraft.entity.attribute.EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.9).build());
    }
}
