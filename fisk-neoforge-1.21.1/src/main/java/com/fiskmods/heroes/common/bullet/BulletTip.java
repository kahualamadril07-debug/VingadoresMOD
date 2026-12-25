package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.common.bullet.modifier.BulletModifier;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.projectile.ProjectileTarget;
import com.fiskmods.heroes.common.projectile.SimulatedProjectile;
import com.fiskmods.heroes.common.world.sfx.SFXBulletImpact;
import java.util.function.BiFunction;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.FurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.Vec3;

/**
 * Port fiel de BulletTip (1.7.10): ponta da bala — TODAS as 15 pontas originais com os mesmos
 * valores/cor/modificadores; handleBlockCollision/handleEntityCollision originais integrais
 * (griefing por GriefRules.BULLET + SFX de impacto). Ícones (fase 4).
 */
public class BulletTip extends BulletComponentRegistry.BulletComponent<BulletTip> {
   public static final BulletComponentRegistry<BulletTip> REGISTRY = new BulletComponentRegistry<>("iron");
   public static final BulletTip IRON = new BulletTip(6.0F).setColor(13421772);
   public static final BulletTip GOLD = new BulletTip(5.0F).setColor(16773548).setModifiers(BulletModifier.DENSE);
   public static final BulletTip DIAMOND = new BulletTip(8.0F).setColor(10088420).setModifiers(BulletModifier.PIERCING);
   public static final BulletTip EMERALD = new BulletTip(6.0F).setColor(12643023).setModifiers(BulletModifier.STABILIZING);
   public static final BulletTip WOOD = new BulletTip(4.0F).setColor(12364685);
   public static final BulletTip FLINT = new BulletTip(4.5F).setColor(14474482);
   public static final BulletTip BONE = new BulletTip(4.0F).setColor(15263186).setModifiers(BulletModifier.CRUDE);
   public static final BulletTip QUARTZ = new BulletTip(5.0F).setColor(14537926).setModifiers(BulletModifier.PIERCING);
   public static final BulletTip TUTRIDIUM = new BulletTip(5.0F).setColor(12966641).setModifiers(BulletModifier.TUTRIDIUM, BulletModifier.PENETRATING);
   public static final BulletTip TITANIUM = new BulletTip(6.5F).setColor(15325165);
   public static final BulletTip GOLD_TITANIUM = new BulletTip(7.0F).setColor(16777132);
   public static final BulletTip VIBRANIUM = new BulletTip(8.0F).setColor(14474482).setModifiers(BulletModifier.PENETRATING);
   public static final BulletTip ETERNIUM = new BulletTip(7.0F).setColor(15966971).setModifiers(BulletModifier.ETERNIUM).setDamageType(DamageType.ETERNIUM);
   public static final BulletTip DWARF_STAR = new BulletTip(6.5F).setColor(8752869).setModifiers(BulletModifier.EXPLODE, BulletModifier.PENETRATING);
   public static final BulletTip TUTRITE = new BulletTip(6.0F).setColor(11718634).setModifiers(BulletModifier.COUNTER_INTUITIVE);
   public final float damage;
   private BulletModifier[] modifiers = new BulletModifier[0];
   private DamageType damageType;
   private int color;

   public static BulletTip get(String key) {
      return REGISTRY.getObject(key);
   }

   public static BulletTip get(int id) {
      return REGISTRY.getObjectById(id);
   }

   public static String getName(BulletTip value) {
      return REGISTRY.getNameForObject(value);
   }

   public static int getId(BulletTip value) {
      return value == null ? 0 : REGISTRY.getIDForObject(value);
   }

   public static void register() {
      REGISTRY.register(0, "iron", IRON, Items.IRON_INGOT);
      REGISTRY.register(1, "gold", GOLD, Items.GOLD_INGOT);
      REGISTRY.register(2, "diamond", DIAMOND, Items.DIAMOND);
      REGISTRY.register(3, "emerald", EMERALD, Items.EMERALD);
      REGISTRY.register(4, "wood", WOOD, Blocks.OAK_PLANKS.asItem());
      REGISTRY.register(5, "flint", FLINT, Items.FLINT);
      REGISTRY.register(6, "bone", BONE, Items.BONE);
      REGISTRY.register(7, "quartz", QUARTZ, Items.QUARTZ);
      REGISTRY.register(8, "tutridium", TUTRIDIUM, ModItems.tutridiumGem);
      REGISTRY.register(9, "titanium", TITANIUM, ModItems.titaniumIngot);
      REGISTRY.register(10, "gold_titanium", GOLD_TITANIUM, ModItems.goldTitaniumIngot);
      REGISTRY.register(11, "vibranium", VIBRANIUM, ModItems.vibraniumIngot);
      REGISTRY.register(12, "eternium", ETERNIUM, ModItems.eterniumShard);
      REGISTRY.register(13, "dwarf_star", DWARF_STAR, ModItems.rawDwarfStar);
      REGISTRY.register(14, "tutrite", TUTRITE, ModItems.rawTutrite);
   }

   public BulletTip(float damage) {
      this.damage = damage;
   }

   public BulletTip setColor(int color) {
      this.color = color;
      return this;
   }

   public BulletTip setModifiers(BulletModifier... modifiers) {
      this.modifiers = modifiers;
      return this;
   }

   public BulletTip setDamageType(DamageType type) {
      this.damageType = type;
      return this;
   }

   public int getColor() {
      return this.color;
   }

   public BulletModifier[] getModifiers() {
      return this.modifiers;
   }

   public DamageType getDamageType() {
      return this.damageType;
   }

   // fiel: colisão com bloco — destrói blocos macios conforme GriefRules.BULLET (lógica original integral)
   public void handleBlockCollision(SimulatedProjectile projectile, Level world, ProjectileTarget target, Vec3 direction) {
      com.fiskmods.heroes.common.BlockPos pos = new com.fiskmods.heroes.common.BlockPos(target.blockPos.x, target.blockPos.y, target.blockPos.z);
      BlockState state = world.getBlockState(pos.toMinecraft());
      Block block = state.getBlock();
      boolean flag = false;
      MapColor mapColor = state.getMapColor(world, pos.toMinecraft());
      if (
         (
            mapColor == MapColor.SAND
               || mapColor == MapColor.COLOR_YELLOW
               || mapColor == MapColor.COLOR_ORANGE
         )
         && GriefRules.BULLET.get()
      ) {
         float hardness = state.getDestroySpeed(world, pos.toMinecraft());
         if (hardness >= 0.0F) {
            if (state.is(BlockTags.SLABS) || state.is(BlockTags.WALLS) || state.is(BlockTags.FENCES) || state.is(BlockTags.PANE)) {
               hardness /= 4.0F;
            }

            if (mapColor == MapColor.COLOR_YELLOW) {
               hardness *= 0.75F;
            }

            float threshold = 0.1F;
            if (hardness < threshold || 2.0F * threshold / (hardness + threshold) >= world.random.nextFloat()) {
               flag = world.destroyBlock(pos.toMinecraft(), true);
            }
         }
      }

      for (BulletModifier modifier : this.modifiers) {
         modifier.onImpact(world, projectile.ray.getShooter(), null, target.toVec3(), direction, target.blockPos, target.sideHit, flag);
      }

      if (!flag) {
         SFXBulletImpact.executeBlock(world, target.toVec3(), target.blockPos, target.sideHit);
      }
   }

   // fiel: colisão com entidade — dano GUN + tipo custom + SFX de deflexão (lógica original integral)
   public boolean handleEntityCollision(
      SimulatedProjectile projectile, net.minecraft.world.entity.Entity entity, Vec3 hitVec, Vec3 direction, int sideHit, BiFunction<net.minecraft.world.entity.Entity, Hero, Float> damageFunc
   ) {
      net.minecraft.world.entity.Entity shooter = projectile.ray.getShooter();
      DamageProfile profile = DamageProfiles.GUN;
      if (this.damageType != null) {
         profile = profile.copy().put(this.damageType, 0.8F);
      }

      boolean flag = profile.apply(entity, shooter, ModDamageSources.causeBulletDamage(projectile, shooter), damageFunc, false);

      for (BulletModifier modifier : this.modifiers) {
         modifier.onImpact(entity.level(), projectile.ray.getShooter(), entity, hitVec, direction, null, sideHit, flag);
      }

      if (!flag) {
         SFXBulletImpact.executeEntity(entity.level(), hitVec, direction);
         entity.level().playSound(null, entity.getX(), entity.getY(), entity.getZ(), com.fiskmods.heroes.client.sound.SHSounds.SUIT_BULLET_DEFLECT.getEvent(), net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 1.1F - entity.level().random.nextFloat() * 0.3F);
      }

      return flag;
   }

   public boolean canPierceDurability(SimulatedProjectile projectile, net.minecraft.world.entity.LivingEntity entity, Bullet bullet) {
      for (BulletModifier modifier : this.modifiers) {
         if (modifier.canPierceDurability(projectile, entity, bullet)) {
            return true;
         }
      }

      return false;
   }

   public boolean canPierceMultiple(Bullet bullet) {
      for (BulletModifier modifier : this.modifiers) {
         if (modifier.canPierceMultiple(bullet)) {
            return true;
         }
      }

      return false;
   }

   public float calculateDamage(Bullet bullet, float damage) {
      for (BulletModifier modifier : this.modifiers) {
         damage = modifier.calculateDamage(bullet, damage);
      }

      return damage;
   }

   public float calculateSpeed(Bullet bullet, float speed) {
      for (BulletModifier modifier : this.modifiers) {
         speed = modifier.calculateSpeed(bullet, speed);
      }

      return speed;
   }

   public float calculateAccuracy(Bullet bullet, float accuracy) {
      for (BulletModifier modifier : this.modifiers) {
         accuracy = modifier.calculateAccuracy(bullet, accuracy);
      }

      return accuracy;
   }

   @Override
   public String getLocalizedName() {
      return Component.translatable("tooltip.bullet.tip." + this.getName()).getString();
   }

   public String getTextureName() {
      return this.getDomain() + ":bullets/bullet_tip_" + this.getName();
   }
}
