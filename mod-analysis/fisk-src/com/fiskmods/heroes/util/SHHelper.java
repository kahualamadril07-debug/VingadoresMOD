package com.fiskmods.heroes.util;

import com.fiskmods.heroes.SHReflection;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.client.render.Lightning;
import com.fiskmods.heroes.common.BlockStack;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.DamageSourceSH;
import com.fiskmods.heroes.common.damage.EntityDamageSourceIndirectSH;
import com.fiskmods.heroes.common.damage.EntityDamageSourceSH;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.damage.type.IExtendedDamage;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.EntityTentacle;
import com.fiskmods.heroes.common.entity.arrow.EntityGrappleArrow;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.attribute.SHAttributes;
import com.fiskmods.heroes.common.entity.effect.EntityEarthCrack;
import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.modifier.ModifierTentacles;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.hero.power.prop.Climbing;
import com.fiskmods.heroes.common.hero.power.prop.Collision;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.IDualItem;
import com.fiskmods.heroes.common.item.weapon.IPunchWeapon;
import com.fiskmods.heroes.common.network.MessageKnockback;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.common.world.TeleporterQR;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.StringUtils;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class SHHelper {
   public SHHelper() {
   }

   public static ItemStack[] getEquipment(EntityLivingBase entity) {
      return new ItemStack[]{entity.func_71124_b(4), entity.func_71124_b(3), entity.func_71124_b(2), entity.func_71124_b(1)};
   }

   public static ItemStack[] getEquipment(IInventory inventory, int slotOffset) {
      return new ItemStack[]{
         inventory.func_70301_a(slotOffset),
         inventory.func_70301_a(slotOffset + 1),
         inventory.func_70301_a(slotOffset + 2),
         inventory.func_70301_a(slotOffset + 3)
      };
   }

   public static boolean hasPermission(EntityLivingBase entity, String permission) {
      Hero hero = HeroTracker.get(entity);
      return hero != null && hero.hasPermission(entity, permission);
   }

   public static boolean canArmorBlock(EntityLivingBase entity, DamageSource source) {
      return getDamageMult(entity, source) < 1.0F;
   }

   public static float getDamageMult(EntityLivingBase entity, DamageSource source) {
      Hero hero = HeroTracker.get(entity);
      if (hero == null) {
         return 1.0F;
      }

      float f = SHAttributes.getArmorProtection(entity, hero);
      if (!"indirectMagic".equals(source.field_76373_n)) {
         if (source != DamageSource.field_76370_b && source != DamageSource.field_76371_c && source != DamageSource.field_76376_m) {
            if (source.func_76363_c()) {
               return 1.0F;
            }
         } else {
            f *= 0.5F;
         }
      }

      return 1.0F - f;
   }

   public static void knockbackWithoutNotify(EntityLivingBase entity, Entity attacker, float amount) {
      if (attacker != null) {
         double d1 = attacker.field_70165_t - entity.field_70165_t;

         double d0;
         for (d0 = attacker.field_70161_v - entity.field_70161_v; d1 * d1 + d0 * d0 < 1.0E-4; d0 = (Math.random() - Math.random()) * 0.01) {
            d1 = (Math.random() - Math.random()) * 0.01;
         }

         entity.field_70739_aP = (float)(Math.atan2(d0, d1) * 180.0 / Math.PI) - entity.field_70177_z;
         entity.func_70653_a(attacker, 0.0F, d1 * amount, d0 * amount);
         entity.field_70159_w *= amount;
         entity.field_70179_y *= amount;
      }
   }

   public static void knockback(EntityLivingBase entity, Entity attacker, float amount) {
      if (!entity.field_70170_p.field_72995_K) {
         SHNetworkManager.wrapper.sendToDimension(new MessageKnockback(entity, attacker, amount), entity.field_71093_bK);
      }

      knockbackWithoutNotify(entity, attacker, amount);
   }

   public static float getDefaultScale(EntityLivingBase entity, Hero hero) {
      if (hero != null) {
         float defScale = hero.getDefaultScale(entity);
         if (hero.hasEnabledModifier(entity, Modifier.SHAPE_SHIFTING)) {
            float f = Vars.SHAPE_SHIFT_TIMER.get(entity);
            String disguise = Vars.DISGUISE.get(entity);
            String from = Vars.SHAPE_SHIFTING_FROM.get(entity);
            String to = Vars.SHAPE_SHIFTING_TO.get(entity);
            if (StringUtils.func_151246_b(from) && StringUtils.func_151246_b(to) && StringUtils.func_151246_b(disguise)) {
               return defScale;
            }

            if (!StringUtils.func_151246_b(from) && !StringUtils.func_151246_b(to)) {
               return 1.0F;
            }

            if (!StringUtils.func_151246_b(from) && StringUtils.func_151246_b(to)) {
               f = 1.0F - f;
            }

            return FiskMath.lerp(1.0F, defScale, f);
         } else {
            return defScale;
         }
      } else {
         return 1.0F;
      }
   }

   public static Lightning createLightning(Vec3 color, long seed, float length, float scale) {
      Random rand = new Random();
      if (seed != 0L) {
         rand.setSeed(seed);
      }

      Lightning lightning = new Lightning(rand.nextFloat() * length, scale, color)
         .setRotation(rand.nextFloat() * 360.0F, rand.nextFloat() * 360.0F, rand.nextFloat() * 360.0F);
      branchLightning(lightning, rand, length, scale, 0);
      return lightning;
   }

   private static void branchLightning(Lightning parent, Random rand, float length, float scale, int branch) {
      Lightning lightning = new Lightning(rand.nextFloat() * length, scale)
         .setRotation(rand.nextFloat() * rand.nextFloat() * 90.0F, rand.nextFloat() * rand.nextFloat() * 90.0F, rand.nextFloat() * rand.nextFloat() * 90.0F);
      parent.addChild(lightning);
      if (branch < 10 && rand.nextDouble() < 1.0 - branch * 0.1) {
         branchLightning(lightning, rand, length, scale, ++branch);
      }

      if (rand.nextDouble() < 0.1) {
         branchLightning(parent, rand, length, scale, 7);
      }
   }

   public static boolean shouldOverrideReachDistance(EntityPlayer player) {
      return getReachDistance(player, 1.0) != 1.0F;
   }

   public static float getReachDistance(EntityPlayer player, double dist) {
      float scale = Vars.SCALE.get(player);
      dist = ArmorAttribute.REACH_DISTANCE.get(player, dist);
      return (float)(scale > 1.0F ? Math.max((scale - 1.0F) * 0.35 + 1.0, 1.0) * dist : dist);
   }

   public static void swingOffhandItem(EntityPlayer player) {
      ItemStack stack = player.func_70694_bm();
      if (stack != null && stack.func_77973_b() != null) {
         Item item = stack.func_77973_b();
         if (item instanceof IDualItem && ((IDualItem)item).isDual(stack) && ((IDualItem)item).onEntitySwingOffHand(player, stack)) {
            return;
         }
      }

      if (!Vars.IS_SWING_IN_PROGRESS.get(player)
         || Vars.SWING_PROGRESS_INT.get(player) >= SHReflection.getArmSwingAnimationEnd(player) / 2
         || Vars.SWING_PROGRESS_INT.get(player) < 0) {
         Vars.SWING_PROGRESS_INT.set(player, (byte)-1);
         Vars.IS_SWING_IN_PROGRESS.set(player, true);
      }
   }

   public static void setInQuantumRealm(EntityPlayer player) {
      if (player instanceof EntityPlayerMP && !player.field_70170_p.field_72995_K) {
         EntityPlayerMP playerMP = (EntityPlayerMP)player;
         DimensionalCoords coords = Vars.QR_ORIGIN.get(player);
         Vars.QR_ORIGIN
            .set(
               player,
               new DimensionalCoords(
                  MathHelper.func_76128_c(player.field_70165_t),
                  MathHelper.func_76128_c(player.field_70121_D.field_72338_b),
                  MathHelper.func_76128_c(player.field_70161_v),
                  player.field_71093_bK
               )
            )
            .sync();
         if (player.field_71093_bK != ModDimensions.QUANTUM_REALM_ID) {
            if (coords.isZero() || coords.dimension != ModDimensions.QUANTUM_REALM_ID) {
               coords.field_71574_a = MathHelper.func_76136_a(player.func_70681_au(), -SHConfig.get().qrSpread, SHConfig.get().qrSpread);
               coords.field_71572_b = MathHelper.func_76136_a(player.func_70681_au(), 16, 240);
               coords.field_71573_c = MathHelper.func_76136_a(player.func_70681_au(), -SHConfig.get().qrSpread, SHConfig.get().qrSpread);
               coords.dimension = ModDimensions.QUANTUM_REALM_ID;
            }

            Vars.SCALE.set(player, getDefaultScale(player, HeroTracker.get(player))).sync();
            Vars.QR_TIMER.set(player, 0.0F).sync();
            float f = 16.0F;
            Vec3 v = Vec3.func_72443_a(Math.random() * 2.0 - 1.0, -Math.random(), Math.random() * 2.0 - 1.0).func_72432_b();
            playerMP.field_71133_b
               .func_71203_ab()
               .transferPlayerToDimension(
                  playerMP, ModDimensions.QUANTUM_REALM_ID, new TeleporterQR(playerMP.field_71133_b.func_71218_a(ModDimensions.QUANTUM_REALM_ID))
               );
            playerMP.field_71135_a
               .func_147364_a(
                  coords.field_71574_a + v.field_72450_a * f,
                  coords.field_71572_b + v.field_72448_b * f,
                  coords.field_71573_c + v.field_72449_c * f,
                  player.field_70177_z,
                  player.field_70125_A
               );
            player.func_71029_a(SHAchievements.QUANTUM_REALM);
         } else {
            if (!coords.isZero() && coords.dimension != ModDimensions.QUANTUM_REALM_ID) {
               playerMP.field_71133_b
                  .func_71203_ab()
                  .transferPlayerToDimension(playerMP, coords.dimension, new TeleporterQR(playerMP.field_71133_b.func_71218_a(coords.dimension)));
               playerMP.field_71135_a
                  .func_147364_a(coords.field_71574_a, coords.field_71572_b, coords.field_71573_c, player.field_70177_z, player.field_70125_A);
            } else {
               player.func_71027_c(0);
            }

            Hero hero = HeroTracker.get(player);
            ModifierEntry e;
            if (hero != null && (e = hero.getEnabledModifier(player, Modifier.SIZE_MANIPULATION, PowerProperty.IS_INSTANT.isValue(true))) != null) {
               Vars.SCALE.set(player, e.get(PowerProperty.MIN_SIZE)).sync();
               Vars.SIZE_STATE.set(player, (byte)1).sync();
            }
         }
      }
   }

   public static float getStepDownHeight(Entity entity) {
      return Vars.SPEEDING.get(entity) ? Vars.SPEED.get(entity).byteValue() : 0.0F;
   }

   public static BlockStack getSmeltingResult(Block block, int metadata) {
      return BlockStack.fromItemStack(FurnaceRecipes.func_77602_a().func_151395_a(new ItemStack(block, 1, metadata == -1 ? 32767 : metadata)));
   }

   public static boolean canPlayerSeeMartianInvis(EntityPlayer clientPlayer) {
      return Vars.PENETRATE_MARTIAN_INVIS.get(clientPlayer);
   }

   public static boolean ignite(Entity entity, int seconds) {
      if (seconds <= 0 || !(entity instanceof EntityLivingBase) && !(entity instanceof EntityGrappleArrow)) {
         return false;
      }

      entity.func_70015_d(seconds);
      return true;
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticksIncr, float ticksDecr, boolean incr, boolean decr) {
      float f = data.get(entity);
      if (incr && f < 1.0F) {
         data.incr(entity, 1.0F / ticksIncr);
      } else if (decr && f > 0.0F) {
         data.incr(entity, -1.0F / ticksDecr);
      }

      data.clamp(entity, 0.0F, 1.0F);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticks, boolean incr, boolean decr) {
      incr(data, entity, ticks, ticks, incr, decr);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticksIncr, float ticksDecr, boolean condition) {
      incr(data, entity, ticksIncr, ticksDecr, condition, !condition);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticks, boolean condition) {
      incr(data, entity, ticks, ticks, condition);
   }

   public static boolean isProtectedEternium(Block block) {
      return block == ModBlocks.eterniumOre
         || block == ModBlocks.eterniumStone
         || block == ModBlocks.eterniumBlock
         || block == ModBlocks.superchargedEternium
         || block == ModBlocks.nexusBricks
         || block == ModBlocks.nexusBrickStairs
         || block == ModBlocks.nexusBrickSlab
         || block == ModBlocks.nexusBrickDoubleSlab
         || block == ModBlocks.nexusSoil;
   }

   public static boolean isPoisonEternium(Block block) {
      return block == ModBlocks.eterniumOre || block == ModBlocks.eterniumBlock || block == ModBlocks.superchargedEternium;
   }

   public static boolean isPoisonEternium(Item item) {
      return item == ModItems.eterniumShard || isPoisonEternium(Block.func_149634_a(item));
   }

   public static boolean hasLeftClickKey(EntityLivingBase entity, Hero hero) {
      return hero != null
         && hero.hasKeyBinding(-1)
         && hero.getKeyBindsMatching(-1)
            .stream()
            .anyMatch(key -> hero.isKeyBindEnabled(entity, key) && (key != "AIM" || hero.getFuncBoolean(entity, "canAim", true)));
   }

   public static boolean isEarthCrackTarget(EntityLivingBase entity) {
      return entity.field_70170_p.field_72996_f.stream().anyMatch(t -> t instanceof EntityEarthCrack && ((EntityEarthCrack)t).target == entity);
   }

   public static EntityLivingBase filterDuplicate(EntityLivingBase entity) {
      EntityLivingBase owner;
      return entity instanceof EntitySpellDuplicate && (owner = ((EntitySpellDuplicate)entity).getOwner()) != null ? owner : entity;
   }

   public static boolean hasMaskToggle(Entity entity, HeroIteration iter) {
      return iter != null
         && !iter.disableMask
         && entity instanceof EntityLivingBase
         && iter.hero.hasProperty((EntityLivingBase)entity, Hero.Property.MASK_TOGGLE);
   }

   public static void dispatchSound(EntityLivingBase entity, SoundTrigger trigger, Modifier... modifiers) {
      if (entity.field_70170_p.field_72995_K) {
         Hero hero = HeroTracker.get(entity);
         if (hero != null) {
            if (modifiers.length == 1) {
               hero.dispatchSound(entity, trigger, modifiers[0]);
            } else {
               hero.dispatchSound(entity, trigger, modifiers);
            }
         }
      }
   }

   public static float calculateItemDamage(EntityLivingBase attacker, Hero hero, Entity target) {
      return calculateItemDamage(
         attacker, hero, target, attacker.func_70694_bm(), (float)attacker.func_110148_a(SharedMonsterAttributes.field_111264_e).func_111126_e(), false
      );
   }

   public static float calculateItemDamage(EntityLivingBase attacker, Hero hero, Entity target, ItemStack heldItem, float damage, boolean crit) {
      PotionEffect strength = attacker.func_70660_b(Potion.field_76420_g);
      PotionEffect weakness = attacker.func_70660_b(Potion.field_76437_t);
      if (strength != null) {
         damage /= 1.0F + 1.3F * (1 + strength.func_76458_c());
      }

      if (weakness != null) {
         damage += 0.5F;
      }

      if (target instanceof EntityLivingBase) {
         damage += EnchantmentHelper.func_152377_a(heldItem, ((EntityLivingBase)target).func_70668_bt()) / 2.0F;
      }

      if (hero != null) {
         if (FiskServerUtils.isWeapon(heldItem)) {
            float f = ArmorAttribute.WEAPON_DAMAGE.get(attacker, hero, damage) - damage;
            boolean flag = heldItem != null && hero.getEquipmentStacks().stream().anyMatch(t -> t.func_77973_b() == heldItem.func_77973_b());
            if (f > 0.0F && !flag || f < 0.0F && flag) {
               f /= 2.0F;
            }

            damage += f;
         } else {
            damage = ArmorAttribute.PUNCH_DAMAGE.get(attacker, hero, damage);
         }
      }

      if (weakness != null) {
         damage -= 0.5F;
      }

      if (strength != null) {
         damage *= 1.0F + 0.5F * (1 + strength.func_76458_c());
      }

      return damage;
   }

   public static boolean isLookingAtMoon(EntityLivingBase entity, float partialTicks, boolean goThroughTransparentBlocks) {
      if (entity.field_71093_bK != -1 && entity.field_71093_bK != 1 && entity.field_70170_p.field_73011_w.func_76569_d()) {
         double de = 2.71828183;
         float f = entity.field_70170_p.func_72826_c(1.0F);
         if (!(f < 0.26) && !(f > 0.74)) {
            if (f > 0.5F) {
               float f2 = f - 0.5F;
            } else {
               float f2 = 0.5F - f;
            }

            float f3 = entity.field_70177_z > 0.0F ? 270.0F : -90.0F;
            f3 = f > 0.5F ? (entity.field_70177_z > 0.0F ? 90.0F : -270.0F) : f3;
            f = f > 0.5F ? 1.0F - f : f;
            if (f <= 0.475) {
               de = 2.71828183;
            } else if (f <= 0.4875) {
               de = 3.88377;
            } else if (f <= 0.4935) {
               de = 4.91616;
            } else if (f <= 0.4965) {
               de = 5.40624;
            } else if (f <= 0.5) {
               de = 9.8;
            }

            boolean yawCheck = entity.field_70177_z % 360.0F <= Math.pow(de, 4.92574 * entity.field_70170_p.func_72826_c(1.0F)) + f3
               && entity.field_70177_z % 360.0F >= -Math.pow(de, 4.92574 * entity.field_70170_p.func_72826_c(1.0F)) + f3;
            float ff = entity.field_70170_p.func_72826_c(1.0F);
            ff = ff > 0.5F ? 1.0F - ff : ff;
            ff -= 0.26F;
            ff = ff / 0.26F * -94.0F - 4.0F;
            boolean pitchCheck = entity.field_70125_A <= ff + 2.5F && entity.field_70125_A >= ff - 2.5F;
            return yawCheck && pitchCheck;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean shouldIgnoreCollision(World world, MovingObjectPosition mop) {
      if (mop.field_72313_a == MovingObjectType.BLOCK) {
         int x = mop.field_72311_b;
         int y = mop.field_72312_c;
         int z = mop.field_72309_d;
         Block block = world.func_147439_a(x, y, z);
         if (block.func_149668_a(world, x, y, z) == null) {
            return true;
         }
      }

      return false;
   }

   public static boolean canBeHeld(Entity entity, boolean physically) {
      if (!physically || !SHPredicates.IS_INTANGIBLE.test(entity) && !Vars.SHADOWFORM.get(entity)) {
         if (entity instanceof EntityArrow) {
            return !SHReflection.inGroundField.get((EntityArrow)entity);
         } else if (!physically) {
            return true;
         } else {
            return !(entity instanceof EntityLivingBase) && !(entity instanceof EntityItem) && !(entity instanceof IProjectile)
               ? entity.func_70067_L()
               : !(entity instanceof INonSolid);
         }
      } else {
         return false;
      }
   }

   public static ItemStack[] getEquippedWeapons(EntityLivingBase entity, Hero hero) {
      ItemStack stack = HeroTracker.getHeroCore(entity, hero);
      return stack != null ? ItemHeroArmor.getWeapons(stack) : null;
   }

   public static boolean canEquipWeapon(EntityLivingBase entity, Hero hero) {
      ItemStack[] weapons = getEquippedWeapons(entity, hero);
      if (weapons != null && weapons.length > 0 && !hero.getWeaponStacks().isEmpty()) {
         ItemStack held = entity.func_70694_bm();
         if (hero.getWeaponStacks().size() == 1) {
            return weapons[0] != null ? held == null : held != null && hero.getWeaponStacks().isValid(0, held);
         } else {
            return held == null ? true : held == null || hero.isValidWeapon(held);
         }
      } else {
         return false;
      }
   }

   public static boolean attackEntityMelee(DamageSource source, float amount, Entity target, EntityLivingBase attacker, Hero hero) {
      DamageProfile profile;
      if ((profile = hero.getMeleeDamageProfile(attacker)) == null) {
         profile = DamageProfiles.DEFAULT;
      }

      DamageSource newSource;
      if (source instanceof EntityDamageSourceIndirect) {
         newSource = new EntityDamageSourceIndirectSH(source.field_76373_n, attacker, source.func_76346_g());
      } else if (source instanceof EntityDamageSource) {
         newSource = new EntityDamageSourceSH(source.field_76373_n, attacker);
      } else {
         newSource = new DamageSourceSH(source.field_76373_n);
      }

      ((IExtendedDamage)newSource).inherit(source);
      ((IExtendedDamage)newSource).setMelee();
      newSource.field_76373_n = newSource.field_76373_n.substring("fiskheroes".length() + 1);
      return profile.apply(target, attacker, (DamageSource & IExtendedDamage)newSource, () -> amount, false);
   }

   public static void doFlightCollision(EntityLivingBase entity, Hero hero, ModifierEntry e, DataVar<Boolean> var, double vel) {
      if (!entity.field_70170_p.field_72995_K && !entity.field_70145_X) {
         Collision c = PowerProperty.COLLISION.getOr(e, Collision.GLIDING);
         if (c.any()) {
            double newVel = Math.sqrt(
               entity.field_70159_w * entity.field_70159_w + entity.field_70181_x * entity.field_70181_x + entity.field_70179_y * entity.field_70179_y
            );
            double acceleration = vel - newVel;
            boolean flag = true;
            if (entity.field_70123_F) {
               float f = (float)(acceleration * 10.0 - 3.0);
               if (f > 0.0F) {
                  if (c.blocksDamage) {
                     entity.func_85030_a(f > 4.0F ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small", 1.0F, 1.0F);
                     entity.func_70097_a(ModDamageSources.FLY_INTO_WALL, f);
                  }

                  if (c.blocksStop) {
                     flag = false;
                     var.set(entity, false).sync();
                  }

                  if (e != null) {
                     e.dispatchSoundAtEntity(entity, SoundTrigger.IMPACT_BLOCK);
                  }
               }
            }

            float damage;
            if (flag && c.entitiesDamage && (damage = (float)newVel * 5.0F - 2.0F) > 0.0F) {
               AxisAlignedBB aabb = entity.field_70121_D.func_72329_c().func_72314_b(entity.field_70130_N, 0.0, entity.field_70130_N);
               List<EntityLivingBase> list = entity.field_70170_p.func_82733_a(EntityLivingBase.class, aabb, IEntitySelector.field_94557_a);
               damage = ArmorAttribute.IMPACT_DAMAGE.get(entity, hero, damage);
               float knockback = PowerProperty.KNOCKBACK.getOr(e, 0.75F);
               flag = false;

               for (EntityLivingBase target : list) {
                  if (target != entity && target.func_70097_a(ModDamageSources.COLLISION.apply(entity), damage)) {
                     if (knockback > 0.0F) {
                        target.field_70159_w = target.field_70159_w + entity.field_70159_w * knockback;
                        target.field_70181_x = target.field_70181_x + (entity.field_70181_x * knockback + 0.1);
                        target.field_70179_y = target.field_70179_y + entity.field_70179_y * knockback;
                        target.field_70160_al = true;
                     }

                     flag = true;
                  }
               }

               if (flag) {
                  entity.field_70172_ad = entity.field_70771_an;
                  entity.field_70143_R = 0.0F;
                  if (c.entitiesStop) {
                     var.set(entity, false).sync();
                  }

                  if (e != null) {
                     e.dispatchSoundAtEntity(entity, SoundTrigger.IMPACT_ENTITY);
                  }
               }
            }
         }
      }
   }

   public static boolean shouldStayInvisible(EntityLivingBase entity) {
      return entity.func_70644_a(Potion.field_76441_p)
         || StatusEffect.has(entity, StatEffect.STEALTH)
         || Vars.INVISIBLE.get(entity)
         || Vars.SHADOWFORM.get(entity);
   }

   public static boolean isInvisibleToMobs(Entity entity, double dist) {
      return (Vars.INVISIBLE.get(entity) || StatusEffect.has(entity, StatEffect.STEALTH)) && (dist > 4.0 || Vars.INTANGIBLE.get(entity))
         || Vars.SCALE.get(entity) <= 0.125F;
   }

   public static boolean shouldDisableCreativeModeBlockBreaking(EntityLivingBase entity) {
      ItemStack stack = entity.func_70694_bm();
      return stack != null && stack.func_77973_b() instanceof IPunchWeapon && ((IPunchWeapon)stack.func_77973_b()).isPunchWeapon(stack)
         || Vars.SHIELD.get(entity)
         || Vars.BLADE.get(entity)
         || Vars.WEB_SWINGING.get(entity) && Vars.WEB_ROPE_ID.get(entity) > -1
         || hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   public static boolean isOnGroundOrFlying(EntityLivingBase entity) {
      if (entity.field_70122_E) {
         return true;
      }

      if (entity instanceof EntityPlayer && ((EntityPlayer)entity).field_71075_bZ.field_75100_b) {
         return true;
      }

      if (!Vars.HOVERING.get(entity) && !Vars.FLYING.get(entity)) {
         if (Vars.TENTACLE_LIFT.get(entity) && Vars.TENTACLE_EXTEND_TIMER.get(entity) >= 1.0F) {
            Hero hero = HeroTracker.get(entity);
            ModifierEntry e;
            if (hero != null && (e = hero.getEnabledModifier(entity, Modifier.TENTACLES)) != null) {
               Climbing c = e.get(PowerProperty.CLIMBING);
               if (c.getRange() > 0.0F && ModifierTentacles.count(entity, Vars.TENTACLES.get(entity), EntityTentacle::isAnchored) >= c.minAnchors) {
                  return true;
               }
            }
         }

         return false;
      } else {
         return true;
      }
   }
}
