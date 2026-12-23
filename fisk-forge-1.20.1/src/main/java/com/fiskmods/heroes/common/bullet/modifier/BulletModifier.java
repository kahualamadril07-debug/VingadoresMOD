package com.fiskmods.heroes.common.bullet.modifier;

import com.fiskmods.heroes.common.BlockPos;
import com.fiskmods.heroes.common.bullet.Bullet;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskSimpleRegistry;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.locale.Language;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public abstract class BulletModifier extends FiskRegistryEntry<BulletModifier> {
   public static final FiskSimpleRegistry<BulletModifier> REGISTRY = new FiskSimpleRegistry<>("fiskheroes", null);
   public static final BulletModifier TUTRIDIUM = new BulletModifierEffect(EnumChatFormatting.DARK_AQUA, StatEffect.TUTRIDIUM_POISON, 80, 0);
   public static final BulletModifier ETERNIUM = new BulletModifierEffect(EnumChatFormatting.LIGHT_PURPLE, StatEffect.ETERNIUM_WEAKNESS, 80, 0);
   public static final BulletModifier EXPLODE = new BulletModifierExplode(EnumChatFormatting.DARK_BLUE);
   public static final BulletModifier DENSE = new BulletModifierDense(EnumChatFormatting.GOLD);
   public static final BulletModifier CRUDE = new BulletModifierCrude(EnumChatFormatting.WHITE);
   public static final BulletModifier STABILIZING = new BulletModifierStabilizing(EnumChatFormatting.GREEN);
   public static final BulletModifier PIERCING = new BulletModifierPiercing(EnumChatFormatting.AQUA);
   public static final BulletModifier PENETRATING = new BulletModifierPenetrating(EnumChatFormatting.DARK_PURPLE);
   public static final BulletModifier COUNTER_INTUITIVE = new BulletModifierCounterIntuitive(EnumChatFormatting.AQUA);
   public final EnumChatFormatting color;

   public static void register(String key, BulletModifier value) {
      REGISTRY.putObject(key, value);
   }

   public static BulletModifier get(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getName(BulletModifier value) {
      return REGISTRY.getNameForObject(value);
   }

   public BulletModifier(EnumChatFormatting color) {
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

   @SideOnly(Side.CLIENT)
   public String getLocalizedName() {
      return Language.translateToLocal(this.getUnlocalizedName());
   }

   public String getUnlocalizedName() {
      return "tooltip.bullet.modifier." + this.getName();
   }

   @SideOnly(Side.CLIENT)
   public String getLocalizedDesc() {
      return Language.translateToLocal(this.getUnlocalizedDesc());
   }

   public String getUnlocalizedDesc() {
      return "tooltip.bullet.modifier." + this.getName() + ".desc";
   }

   public String getName() {
      return this.getRegistryName().getResourcePath();
   }

   public static void register() {
      REGISTRY.registerAll(BulletModifier.class, BulletModifier.class);
   }
}
