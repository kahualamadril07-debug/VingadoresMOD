package com.fiskmods.heroes.common.entity;

import com.fiskmods.heroes.common.arrowtype.ArrowType;
import com.fiskmods.heroes.common.arrowtype.ArrowTypeManager;
import com.fiskmods.heroes.common.entity.arrow.EntityTrickArrow;
import com.fiskmods.heroes.common.entity.effect.*;
import com.fiskmods.heroes.common.entity.projectile.*;
import java.lang.reflect.Constructor;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Port fiel de SHEntities (1.7.10) para NeoForge 1.21.1.
 * TODAS as 33 entidades registradas com os nomes originais (ThrownShield, CanaryCry, Cactus,
 * Creetle, ...); o id de registro 1.21.1 e o snake_case do nome original (exigencia da plataforma:
 * ids minusculos). Chaves de traducao originais preservadas via getTypeName() nas entidades.
 *
 * fiel: trackingRange/updateFrequency/sendVelocityUpdates originais preservados por entidade.
 * Ovos (cores originais Cactus 1348644/13949088, Creetle 5915790/5159568) na fase 4 (itens).
 * spawn de Creetles nos biomas (registerSpawning original) na fase 7 (datapacks).
 * Flechas truque (ArrowType.REGISTRY -> "arrow_<nome>") na fase 3.
 */
public class SHEntities {
   private static int nextID;

   public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "fiskheroes");

   // fiel: registro na mesma ordem e com os mesmos nomes/parametros do original
   public static final DeferredHolder<EntityType<?>, EntityType<EntityThrownShield>> THROWN_SHIELD = register("ThrownShield", EntityThrownShield::new, 160, 20, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityFireBlast>> FIRE_BLAST = register("FireBlast", EntityFireBlast::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityEarthquake>> GROUND_SHOCKWAVE = register("GroundShockwave", EntityEarthquake::new, 64, 10, false);
   // NOTA: no 1.7.10 a corda do gancho não tinha EntityType (renderer por classe
   // e spawn visual); tipo registrado p/ o RegisterRenderers do 1.21.1, tamanho 0.1 fiel
   public static final DeferredHolder<EntityType<?>, EntityType<EntityGrappleRope>> GRAPPLE_ROPE = register("GrappleRope", EntityGrappleRope::new, 64, 1, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityShadowDome>> SHADOW_DOME = register("ShadowDome", EntityShadowDome::new, 256, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur>> SPEED_BLUR = register("SpeedBlur", com.fiskmods.heroes.common.entity.effect.EntitySpeedBlur::new, 64, 1, false); // fiel: afterimage do velocista
   public static final DeferredHolder<EntityType<?>, EntityType<EntityIcicle>> ICICLE = register("Icicle", EntityIcicle::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityCactusSpike>> CACTUS_SPIKE = register("CactusSpike", EntityCactusSpike::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityBatarang>> BATARANG = register("Batarang", EntityBatarang::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityThrowingStar>> THROWING_STAR = register("ThrowingStar", EntityThrowingStar::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityFreezeGrenade>> FREEZE_GRENADE = register("FreezeGrenade", EntityFreezeGrenade::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntitySmokePellet>> SMOKE_PELLET = register("SmokePellet", EntitySmokePellet::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityGrapplingHook>> GRAPPLING_HOOK = register("GrapplingHook", EntityGrapplingHook::new, 64, 20, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityGrapplingPair>> GRAPPLING_PAIR = register("GrapplingPair", EntityGrapplingPair::new, 64, 20, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntitySonicWave>> CANARY_CRY = register("CanaryCry", EntitySonicWave::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityEnergyBolt>> ENERGY_BOLT = register("EnergyBolt", EntityEnergyBolt::new, 64, 20, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityLightningCast>> LIGHTNING_SHOT = register("LightningShot", EntityLightningCast::new, 64, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityEarthCrack>> EARTH_CRACK = register("EarthCrack", EntityEarthCrack::new, 64, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntitySpellWhip>> SPELL_WHIP = register("SpellWhip", EntitySpellWhip::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityEnergyBlast>> ENERGY_BLAST = register("EnergyBlast", EntityEnergyBlast::new, 160, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityEnergyDischarge>> ENERGY_DISCHARGE = register("EnergyDischarge", EntityEnergyDischarge::new, 160, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityColdBall>> COLD_BALL = register("ColdBall", EntityColdBall::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityTentacle>> TENTACLE = register("Tentacle", EntityTentacle::new, 64, 20, true, 0.4F, 0.4F); // fiel: setSize(0.4, 0.4) do ctor original
   public static final DeferredHolder<EntityType<?>, EntityType<EntityRottenTomato>> ROTTEN_TOMATO = register("RottenTomato", EntityRottenTomato::new, 64, 10, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityGravityWave>> GRAVITY_WAVE = register("GravityWave", EntityGravityWave::new, 64, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityGrenade>> GRENADE = register("Grenade", EntityGrenade::new, 64, 20, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityWebRope>> WEB_ROPE = register("WebRope", EntityWebRope::new, 160, 20, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityStickyWeb>> STICKY_WEB = register("StickyWeb", EntityStickyWeb::new, 64, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityImpactWeb>> IMPACT_WEB = register("ImpactWeb", EntityImpactWeb::new, 64, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityRapidWeb>> RAPID_WEB = register("RapidWeb", EntityRapidWeb::new, 64, 10, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityRicochetWeb>> RICOCHET_WEB = register("RicochetWeb", EntityRicochetWeb::new, 64, 10, false);
   // fiel: registerGlobalEntityID(Cactus, "fiskheroes.Cactus", ..., 1348644, 13949088) — cores na fase 4
   public static final DeferredHolder<EntityType<?>, EntityType<EntityCactus>> CACTUS = register("Cactus", EntityCactus::new, 80, 1, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityIronMan>> IRON_MAN = register("IronMan", EntityIronMan::new, 80, 1, true);
   public static final DeferredHolder<EntityType<?>, EntityType<EntitySpellDuplicate>> SPELL_DUPLICATE = register("SpellDuplicate", EntitySpellDuplicate::new, 80, 1, false);
   public static final DeferredHolder<EntityType<?>, EntityType<EntityIllusionDrone>> ILLUSION_DRONE = register("IllusionDrone", EntityIllusionDrone::new, 80, 1, true);
   // fiel: registerGlobalEntityID(Creetle, "fiskheroes.Creetle", ..., 5915790, 5159568) — cores na fase 4
   public static final DeferredHolder<EntityType<?>, EntityType<EntityCreetle>> CREETLE = register("Creetle", EntityCreetle::new, 80, 1, true);

   public SHEntities() {
   }

   // fiel: register() do original — mantido como ponto de entrada
   public static void register() {
      nextID = -1;
      ArrowTypeManager.register();

      for (ArrowType type : ArrowType.REGISTRY) {
         // NOTA (1.21.1): o nome completo "fiskheroes:<nome>" do original vira
         // "arrow_fiskheroes_<nome>" (o ':' nao e valido no path do DeferredRegister)
         String name = "arrow_" + ArrowType.getNameForArrow(type).replace(':', '_');
         ARROW_TYPES.put(type, registerArrow(name, type));
      }
      // fiel: registerSpawning() — spawns de Creetle nos biomas — fase 7 (datapacks)
   }

   // fiel: tipos de flecha truque registrados por ArrowType ("arrow_<nome>")
   public static final Map<ArrowType, DeferredHolder<EntityType<?>, EntityType<?>>> ARROW_TYPES = new HashMap<>();

   // fiel: registerEntity(type.entity, "arrow_<nome>", 64, 20, true) do original
   private static DeferredHolder<EntityType<?>, EntityType<?>> registerArrow(String id, ArrowType type) {
      nextID++;
      return ENTITIES.register(id, () -> EntityType.Builder.of((entityType, level) -> newArrowInstance(type, entityType, level), MobCategory.MISC)
         .sized(0.5F, 0.5F)
         .clientTrackingRange(64)
         .updateInterval(20)
         .setShouldReceiveVelocityUpdates(true)
         .build(id));
   }

   // NOTA (1.21.1): o ctor (EntityType, Level) de cada subclasse de flecha e
   // invocado por reflexao (o original usava o construtor (World) da classe)
   private static EntityTrickArrow newArrowInstance(ArrowType type, EntityType<?> entityType, Level level) {
      try {
         Constructor<?> ctor = type.entity.getDeclaredConstructor(EntityType.class, Level.class);
         ctor.setAccessible(true);
         return (EntityTrickArrow)ctor.newInstance(entityType, level);
      } catch (ReflectiveOperationException e) {
         throw new IllegalStateException("Falha ao instanciar flecha truque: " + type.entity, e);
      }
   }

   // fiel: registerEntity(Class, name, trackingRange, updateFrequency, sendVelocityUpdates)
   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name,
      EntityType.EntityFactory<T> factory, int trackingRange, int updateFrequency, boolean sendVelocityUpdates) {
      return register(name, factory, trackingRange, updateFrequency, sendVelocityUpdates, 0.25F, 0.25F);
   }

   private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String name,
      EntityType.EntityFactory<T> factory, int trackingRange, int updateFrequency, boolean sendVelocityUpdates, float width, float height) {
      String id = toSnakeCase(name);
      nextID++;
      return ENTITIES.register(id, () -> EntityType.Builder.of(factory, MobCategory.MISC)
         .sized(width, height) // fiel: tamanhos reais definidos nos construtores originais (fase 3)
         .clientTrackingRange(trackingRange)
         .updateInterval(updateFrequency)
         .setShouldReceiveVelocityUpdates(sendVelocityUpdates)
         .build(id));
   }

   // fiel: nomes CamelCase originais -> id snakeCase valido no 1.21.1 (exigencia da plataforma)
   private static String toSnakeCase(String name) {
      return name.replaceAll("(?<=[a-z0-9])(?=[A-Z])", "_").toLowerCase(Locale.ROOT);
   }
}
