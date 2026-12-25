package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/**
 * Port fiel de BulletModifier (1.7.10): modificadores de bala — TODOS os 9 modificadores originais
 * (TUTRIDIUM/ETERNIUM/EXPLODE/DENSE/CRUDE/STABILIZING/PIERCING/PENETRATING/COUNTER_INTUITIVE) com
 * as mesmas cores; API original integral (onImpact/canPierce*/calculate*).
 */
public abstract class BulletModifier extends FiskRegistryEntry<BulletModifier> {
   public static final FiskSimpleRegistry<BulletModifier> REGISTRY = new FiskSimpleRegistry<>("fiskheroes", null);
   public static final BulletModifier TUTRIDIUM = new BulletModifierEffect(ChatFormatting.DARK_AQUA, com.fiskmods.heroes.common.data.effect.StatEffect.TUTRIDIUM_POISON, 80, 0);
   public static final BulletModifier ETERNIUM = new BulletModifierEffect(ChatFormatting.LIGHT_PURPLE, com.fiskmods.heroes.common.data.effect.StatEffect.ETERNIUM_WEAKNESS, 80, 0);
   public static final BulletModifier EXPLODE = new BulletModifierExplode(ChatFormatting.DARK_BLUE);
   public static final BulletModifier DENSE = new BulletModifierDense(ChatFormatting.GOLD);
   public static final BulletModifier CRUDE = new BulletModifierCrude(ChatFormatting.WHITE);
   public static final BulletModifier STABILIZING = new BulletModifierStabilizing(ChatFormatting.GREEN);
   public static final BulletModifier PIERCING = new BulletModifierPiercing(ChatFormatting.AQUA);
   public static final BulletModifier PENETRATING = new BulletModifierPenetrating(ChatFormatting.DARK_PURPLE);
   public static final BulletModifier COUNTER_INTUITIVE = new BulletModifierCounterIntuitive(ChatFormatting.AQUA);
   public final ChatFormatting color;

   public static void register(String key, BulletModifier value) {
      REGISTRY.putObject(key, value);
   }

   public static BulletModifier get(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getName(BulletModifier value) {
      return REGISTRY.getNameForObject(value);
   }

   public BulletModifier(ChatFormatting color) {
      this.color = color;
   }

   public void onImpact(Level world, Entity shooter, Entity target, Vec3 hitVec, Vec3 direction, BlockPos pos, int sideHit, boolean successful) {
   }

   public boolean canPierceDurability(SimulatedProjectile projectile, LivingEntity entity, Bullet bullet) {
      return false;
   }

   public boolean canPierceMultiple(Bullet bullet) {
      return false;
   }

   public float calculateDamage(Bullet bullet, float damage) {
      return damage;
   }

   public float calculateSpeed(Bullet bullet, float speed) {
      return speed;
   }

   public float calculateAccuracy(Bullet bullet, float accuracy) {
      return accuracy;
   }

   public String getLocalizedName() {
      return Component.translatable(this.getUnlocalizedName()).getString();
   }

   public String getUnlocalizedName() {
      return "tooltip.bullet.modifier." + this.getName();
   }

   public String getLocalizedDesc() {
      return Component.translatable(this.getUnlocalizedDesc()).getString();
   }

   public String getUnlocalizedDesc() {
      return "tooltip.bullet.modifier." + this.getName() + ".desc";
   }

   public String getName() {
      return this.getRegistryName().getPath();
   }

   public static void register() {
      REGISTRY.registerAll(BulletModifier.class, BulletModifier.class);
   }
}
