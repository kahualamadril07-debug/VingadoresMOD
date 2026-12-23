package com.fiskmods.heroes.common.bullet;

import com.fiskmods.heroes.client.sound.SHSounds;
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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.function.BiFunction;
import net.minecraft.block.Block;
import net.minecraft.block.BlockPane;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.util.IIcon;
import net.minecraft.util.StatCollector;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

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
   @SideOnly(Side.CLIENT)
   private IIcon icon;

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
      REGISTRY.register(0, "iron", IRON, Items.field_151042_j);
      REGISTRY.register(1, "gold", GOLD, Items.field_151043_k);
      REGISTRY.register(2, "diamond", DIAMOND, Items.field_151045_i);
      REGISTRY.register(3, "emerald", EMERALD, Items.field_151166_bC);
      REGISTRY.register(4, "wood", WOOD, Item.func_150898_a(Blocks.field_150344_f));
      REGISTRY.register(5, "flint", FLINT, Items.field_151145_ak);
      REGISTRY.register(6, "bone", BONE, Items.field_151103_aS);
      REGISTRY.register(7, "quartz", QUARTZ, Items.field_151128_bU);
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

   public void handleBlockCollision(SimulatedProjectile projectile, World world, ProjectileTarget target, Vec3 direction) {
      Block block = world.func_147439_a(target.blockPos.x, target.blockPos.y, target.blockPos.z);
      boolean flag = false;
      if ((
            block.func_149688_o() == Material.field_151592_s
               || block.func_149688_o() == Material.field_151588_w
               || block.func_149688_o() == Material.field_151598_x
         )
         && GriefRules.BULLET.get()) {
         float hardness = block.func_149712_f(world, target.blockPos.x, target.blockPos.y, target.blockPos.z);
         if (hardness >= 0.0F) {
            if (block instanceof BlockPane) {
               hardness /= 4.0F;
            }

            if (block.func_149688_o() == Material.field_151588_w) {
               hardness *= 0.75F;
            }

            float threshold = 0.1F;
            if (hardness < threshold || 2.0F * threshold / (hardness + threshold) >= world.field_73012_v.nextFloat()) {
               flag = world.func_147480_a(target.blockPos.x, target.blockPos.y, target.blockPos.z, true);
            }
         }
      }

      for (BulletModifier modifier : this.modifiers) {
         modifier.onImpact(world, projectile.ray.getShooter(), null, target, direction, target.blockPos, target.sideHit, flag);
      }

      if (!flag) {
         SFXBulletImpact.executeBlock(world, target, target.blockPos, target.sideHit);
      }
   }

   public boolean handleEntityCollision(
      SimulatedProjectile projectile, Entity entity, Vec3 hitVec, Vec3 direction, int sideHit, BiFunction<Entity, Hero, Float> damageFunc
   ) {
      Entity shooter = projectile.ray.getShooter();
      DamageProfile profile = DamageProfiles.GUN;
      if (this.damageType != null) {
         profile = profile.copy().put(this.damageType, 0.8F);
      }

      boolean flag = profile.apply(entity, shooter, ModDamageSources.causeBulletDamage(projectile, shooter), damageFunc, false);

      for (BulletModifier modifier : this.modifiers) {
         modifier.onImpact(entity.field_70170_p, projectile.ray.getShooter(), entity, hitVec, direction, null, sideHit, flag);
      }

      if (!flag) {
         SFXBulletImpact.executeEntity(entity.field_70170_p, hitVec, direction);
         entity.field_70170_p.func_72956_a(entity, SHSounds.SUIT_BULLET_DEFLECT.toString(), 1.0F, 1.1F - entity.field_70170_p.field_73012_v.nextFloat() * 0.3F);
      }

      return flag;
   }

   public boolean canPierceDurability(SimulatedProjectile projectile, EntityLivingBase entity, Bullet bullet) {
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
      return StatCollector.func_74838_a("tooltip.bullet.tip." + this.getName());
   }

   public String getTextureName() {
      return this.getDomain() + ":bullets/bullet_tip_" + this.getName();
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIcon() {
      return this.icon;
   }

   @SideOnly(Side.CLIENT)
   public void registerIcons(IIconRegister iconRegister) {
      this.icon = iconRegister.func_94245_a(this.getTextureName());
   }
}
