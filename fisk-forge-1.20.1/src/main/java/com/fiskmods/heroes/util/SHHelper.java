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
import net.minecraft.world.level.block.Block;
import com.fiskmods.heroes.common.command.IEntitySelector;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.fiskmods.heroes.common.compat.FurnaceRecipes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import com.fiskmods.heroes.common.compat.EntityDamageSource;
import com.fiskmods.heroes.common.compat.IndirectEntityDamageSource;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import net.minecraft.util.StringUtil;
import net.minecraft.world.phys.Vec3;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.Level;

public class SHHelper {
   public SHHelper() {
   }

   public static ItemStack[] getEquipment(LivingEntity entity) {
      return new ItemStack[]{entity.getItemBySlot(4), entity.getItemBySlot(3), entity.getItemBySlot(2), entity.getItemBySlot(1)};
   }

   public static ItemStack[] getEquipment(Container inventory, int slotOffset) {
      return new ItemStack[]{
         inventory.getStackInSlot(slotOffset),
         inventory.getStackInSlot(slotOffset + 1),
         inventory.getStackInSlot(slotOffset + 2),
         inventory.getStackInSlot(slotOffset + 3)
      };
   }

   public static boolean hasPermission(LivingEntity entity, String permission) {
      Hero hero = HeroTracker.get(entity);
      return hero != null && hero.hasPermission(entity, permission);
   }

   public static boolean canArmorBlock(LivingEntity entity, DamageSource source) {
      return getDamageMult(entity, source) < 1.0F;
   }

   public static float getDamageMult(LivingEntity entity, DamageSource source) {
      Hero hero = HeroTracker.get(entity);
      if (hero == null) {
         return 1.0F;
      }

      float f = SHAttributes.getArmorProtection(entity, hero);
      if (!"indirectMagic".equals(source.damageType)) {
         if (source != DamageSource.onFire && source != DamageSource.lava && source != DamageSource.magic) {
            if (source.isUnblockable()) {
               return 1.0F;
            }
         } else {
            f *= 0.5F;
         }
      }

      return 1.0F - f;
   }

   public static void knockbackWithoutNotify(LivingEntity entity, Entity attacker, float amount) {
      if (attacker != null) {
         double d1 = attacker.getX() - entity.getX();

         double d0;
         for (d0 = attacker.getZ() - entity.getZ(); d1 * d1 + d0 * d0 < 1.0E-4; d0 = (Math.random() - Math.random()) * 0.01) {
            d1 = (Math.random() - Math.random()) * 0.01;
         }

         entity.attackedAtYaw = (float)(Math.atan2(d0, d1) * 180.0 / Math.PI) - entity.yRot;
         entity.knockBack(attacker, 0.0F, d1 * amount, d0 * amount);
         entity.getDeltaMovement().x *= amount;
         entity.getDeltaMovement().z *= amount;
      }
   }

   public static void knockback(LivingEntity entity, Entity attacker, float amount) {
      if (!entity.level.isClientSide) {
         SHNetworkManager.wrapper.sendToDimension(new MessageKnockback(entity, attacker, amount), entity.dimension);
      }

      knockbackWithoutNotify(entity, attacker, amount);
   }

   public static float getDefaultScale(LivingEntity entity, Hero hero) {
      if (hero != null) {
         float defScale = hero.getDefaultScale(entity);
         if (hero.hasEnabledModifier(entity, Modifier.SHAPE_SHIFTING)) {
            float f = Vars.SHAPE_SHIFT_TIMER.get(entity);
            String disguise = Vars.DISGUISE.get(entity);
            String from = Vars.SHAPE_SHIFTING_FROM.get(entity);
            String to = Vars.SHAPE_SHIFTING_TO.get(entity);
            if (StringUtil.isNullOrEmpty(from) && StringUtil.isNullOrEmpty(to) && StringUtil.isNullOrEmpty(disguise)) {
               return defScale;
            }

            if (!StringUtil.isNullOrEmpty(from) && !StringUtil.isNullOrEmpty(to)) {
               return 1.0F;
            }

            if (!StringUtil.isNullOrEmpty(from) && StringUtil.isNullOrEmpty(to)) {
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
      Random random = new Random();
      if (seed != 0L) {
         random.setSeed(seed);
      }

      Lightning lightning = new Lightning(random.nextFloat() * length, scale, color)
         .setRotation(random.nextFloat() * 360.0F, random.nextFloat() * 360.0F, random.nextFloat() * 360.0F);
      branchLightning(lightning, random, length, scale, 0);
      return lightning;
   }

   private static void branchLightning(Lightning parent, Random random, float length, float scale, int branch) {
      Lightning lightning = new Lightning(random.nextFloat() * length, scale)
         .setRotation(random.nextFloat() * random.nextFloat() * 90.0F, random.nextFloat() * random.nextFloat() * 90.0F, random.nextFloat() * random.nextFloat() * 90.0F);
      parent.addChild(lightning);
      if (branch < 10 && random.nextDouble() < 1.0 - branch * 0.1) {
         branchLightning(lightning, random, length, scale, ++branch);
      }

      if (random.nextDouble() < 0.1) {
         branchLightning(parent, random, length, scale, 7);
      }
   }

   public static boolean shouldOverrideReachDistance(Player player) {
      return getReachDistance(player, 1.0) != 1.0F;
   }

   public static float getReachDistance(Player player, double dist) {
      float scale = Vars.SCALE.get(player);
      dist = ArmorAttribute.REACH_DISTANCE.get(player, dist);
      return (float)(scale > 1.0F ? Math.max((scale - 1.0F) * 0.35 + 1.0, 1.0) * dist : dist);
   }

   public static void swingOffhandItem(Player player) {
      ItemStack stack = player.getMainHandItem();
      if (stack != null && stack.getItem() != null) {
         Item item = stack.getItem();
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

   public static void setInQuantumRealm(Player player) {
      if (player instanceof ServerPlayer && !player.level.isClientSide) {
         ServerPlayer playerMP = (ServerPlayer)player;
         DimensionalCoords coords = Vars.QR_ORIGIN.get(player);
         Vars.QR_ORIGIN
            .set(
               player,
               new DimensionalCoords(
                  Mth.floor(player.getX()),
                  Mth.floor(player.getBoundingBox().minY),
                  Mth.floor(player.getZ()),
                  player.dimension
               )
            )
            .sync();
         if (player.dimension != ModDimensions.QUANTUM_REALM_ID) {
            if (coords.isZero() || coords.dimension != ModDimensions.QUANTUM_REALM_ID) {
               coords.posX = Mth.getRandomIntegerInRange(player.getRNG(), -SHConfig.get().qrSpread, SHConfig.get().qrSpread);
               coords.posY = Mth.getRandomIntegerInRange(player.getRNG(), 16, 240);
               coords.posZ = Mth.getRandomIntegerInRange(player.getRNG(), -SHConfig.get().qrSpread, SHConfig.get().qrSpread);
               coords.dimension = ModDimensions.QUANTUM_REALM_ID;
            }

            Vars.SCALE.set(player, getDefaultScale(player, HeroTracker.get(player))).sync();
            Vars.QR_TIMER.set(player, 0.0F).sync();
            float f = 16.0F;
            Vec3 v = Vec3.create(Math.random() * 2.0 - 1.0, -Math.random(), Math.random() * 2.0 - 1.0).normalize();
            playerMP.mcServer
               .getConfigurationManager()
               .transferPlayerToDimension(
                  playerMP, ModDimensions.QUANTUM_REALM_ID, new TeleporterQR(playerMP.mcServer.worldServerForDimension(ModDimensions.QUANTUM_REALM_ID))
               );
            playerMP.playerNetServerHandler
               .setPlayerLocation(
                  coords.getX() + v.x * f,
                  coords.getY() + v.y * f,
                  coords.getZ() + v.z * f,
                  player.yRot,
                  player.xRot
               );
            player.triggerAchievement(SHAchievements.QUANTUM_REALM);
         } else {
            if (!coords.isZero() && coords.dimension != ModDimensions.QUANTUM_REALM_ID) {
               playerMP.mcServer
                  .getConfigurationManager()
                  .transferPlayerToDimension(playerMP, coords.dimension, new TeleporterQR(playerMP.mcServer.worldServerForDimension(coords.dimension)));
               playerMP.playerNetServerHandler
                  .setPlayerLocation(coords.getX(), coords.getY(), coords.getZ(), player.yRot, player.xRot);
            } else {
               player.travelToDimension(0);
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
      return BlockStack.fromItemStack(FurnaceRecipes.instance().getSmeltingResult(new ItemStack(block, 1, metadata == -1 ? 32767 : metadata)));
   }

   public static boolean canPlayerSeeMartianInvis(Player clientPlayer) {
      return Vars.PENETRATE_MARTIAN_INVIS.get(clientPlayer);
   }

   public static boolean ignite(Entity entity, int seconds) {
      if (seconds <= 0 || !(entity instanceof LivingEntity) && !(entity instanceof EntityGrappleArrow)) {
         return false;
      }

      entity.setFire(seconds);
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
      return item == ModItems.eterniumShard || isPoisonEternium(Block.getBlockFromItem(item));
   }

   public static boolean hasLeftClickKey(LivingEntity entity, Hero hero) {
      return hero != null
         && hero.hasKeyBinding(-1)
         && hero.getKeyBindsMatching(-1)
            .stream()
            .anyMatch(key -> hero.isKeyBindEnabled(entity, key) && (key != "AIM" || hero.getFuncBoolean(entity, "canAim", true)));
   }

   public static boolean isEarthCrackTarget(LivingEntity entity) {
      return entity.level.loadedEntityList.stream().anyMatch(t -> t instanceof EntityEarthCrack && ((EntityEarthCrack)t).target == entity);
   }

   public static LivingEntity filterDuplicate(LivingEntity entity) {
      LivingEntity owner;
      return entity instanceof EntitySpellDuplicate && (owner = ((EntitySpellDuplicate)entity).getOwner()) != null ? owner : entity;
   }

   public static boolean hasMaskToggle(Entity entity, HeroIteration iter) {
      return iter != null
         && !iter.disableMask
         && entity instanceof LivingEntity
         && iter.hero.hasProperty((LivingEntity)entity, Hero.Property.MASK_TOGGLE);
   }

   public static void dispatchSound(LivingEntity entity, SoundTrigger trigger, Modifier... modifiers) {
      if (entity.level.isClientSide) {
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

   public static float calculateItemDamage(LivingEntity attacker, Hero hero, Entity target) {
      return calculateItemDamage(
         attacker, hero, target, attacker.getMainHandItem(), (float)attacker.getAttribute(Attributes.ATTACK_DAMAGE).getAttributeValue(), false
      );
   }

   public static float calculateItemDamage(LivingEntity attacker, Hero hero, Entity target, ItemStack heldItem, float damage, boolean crit) {
      MobEffectInstance strength = attacker.getActivePotionEffect(MobEffect.damageBoost);
      MobEffectInstance weakness = attacker.getActivePotionEffect(MobEffect.weakness);
      if (strength != null) {
         damage /= 1.0F + 1.3F * (1 + strength.getAmplifier());
      }

      if (weakness != null) {
         damage += 0.5F;
      }

      if (target instanceof LivingEntity) {
         damage += EnchantmentHelper.func_152377_a(heldItem, ((LivingEntity)target).getCreatureAttribute()) / 2.0F;
      }

      if (hero != null) {
         if (FiskServerUtils.isWeapon(heldItem)) {
            float f = ArmorAttribute.WEAPON_DAMAGE.get(attacker, hero, damage) - damage;
            boolean flag = heldItem != null && hero.getEquipmentStacks().stream().anyMatch(t -> t.getItem() == heldItem.getItem());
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
         damage *= 1.0F + 0.5F * (1 + strength.getAmplifier());
      }

      return damage;
   }

   public static boolean isLookingAtMoon(LivingEntity entity, float partialTicks, boolean goThroughTransparentBlocks) {
      if (entity.dimension != -1 && entity.dimension != 1 && entity.level.provider.isSurfaceWorld()) {
         double de = 2.71828183;
         float f = entity.level.getCelestialAngle(1.0F);
         if (!(f < 0.26) && !(f > 0.74)) {
            if (f > 0.5F) {
               float f2 = f - 0.5F;
            } else {
               float f2 = 0.5F - f;
            }

            float f3 = entity.yRot > 0.0F ? 270.0F : -90.0F;
            f3 = f > 0.5F ? (entity.yRot > 0.0F ? 90.0F : -270.0F) : f3;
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

            boolean yawCheck = entity.yRot % 360.0F <= Math.pow(de, 4.92574 * entity.level.getCelestialAngle(1.0F)) + f3
               && entity.yRot % 360.0F >= -Math.pow(de, 4.92574 * entity.level.getCelestialAngle(1.0F)) + f3;
            float ff = entity.level.getCelestialAngle(1.0F);
            ff = ff > 0.5F ? 1.0F - ff : ff;
            ff -= 0.26F;
            ff = ff / 0.26F * -94.0F - 4.0F;
            boolean pitchCheck = entity.xRot <= ff + 2.5F && entity.xRot >= ff - 2.5F;
            return yawCheck && pitchCheck;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean shouldIgnoreCollision(Level world, MovingObjectPosition mop) {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         int x = mop.blockX;
         int y = mop.blockY;
         int z = mop.blockZ;
         Block block = world.getBlockState(x, y, z);
         if (block.getCollisionShape(world, x, y, z) == null) {
            return true;
         }
      }

      return false;
   }

   public static boolean canBeHeld(Entity entity, boolean physically) {
      if (!physically || !SHPredicates.IS_INTANGIBLE.test(entity) && !Vars.SHADOWFORM.get(entity)) {
         if (entity instanceof AbstractArrow) {
            return !SHReflection.inGroundField.get((AbstractArrow)entity);
         } else if (!physically) {
            return true;
         } else {
            return !(entity instanceof LivingEntity) && !(entity instanceof ItemEntity) && !(entity instanceof Projectile)
               ? entity.canBeCollidedWith()
               : !(entity instanceof INonSolid);
         }
      } else {
         return false;
      }
   }

   public static ItemStack[] getEquippedWeapons(LivingEntity entity, Hero hero) {
      ItemStack stack = HeroTracker.getHeroCore(entity, hero);
      return stack != null ? ItemHeroArmor.getWeapons(stack) : null;
   }

   public static boolean canEquipWeapon(LivingEntity entity, Hero hero) {
      ItemStack[] weapons = getEquippedWeapons(entity, hero);
      if (weapons != null && weapons.length > 0 && !hero.getWeaponStacks().isEmpty()) {
         ItemStack held = entity.getMainHandItem();
         if (hero.getWeaponStacks().size() == 1) {
            return weapons[0] != null ? held == null : held != null && hero.getWeaponStacks().isValid(0, held);
         } else {
            return held == null ? true : held == null || hero.isValidWeapon(held);
         }
      } else {
         return false;
      }
   }

   public static boolean attackEntityMelee(DamageSource source, float amount, Entity target, LivingEntity attacker, Hero hero) {
      DamageProfile profile;
      if ((profile = hero.getMeleeDamageProfile(attacker)) == null) {
         profile = DamageProfiles.DEFAULT;
      }

      DamageSource newSource;
      if (source instanceof EntityDamageSourceIndirect) {
         newSource = new EntityDamageSourceIndirectSH(source.damageType, attacker, source.getEntity());
      } else if (source instanceof EntityDamageSource) {
         newSource = new EntityDamageSourceSH(source.damageType, attacker);
      } else {
         newSource = new DamageSourceSH(source.damageType);
      }

      ((IExtendedDamage)newSource).inherit(source);
      ((IExtendedDamage)newSource).setMelee();
      newSource.damageType = newSource.damageType.substring("fiskheroes".length() + 1);
      return profile.apply(target, attacker, (DamageSource & IExtendedDamage)newSource, () -> amount, false);
   }

   public static void doFlightCollision(LivingEntity entity, Hero hero, ModifierEntry e, DataVar<Boolean> var, double vel) {
      if (!entity.level.isClientSide && !entity.noClip) {
         Collision c = PowerProperty.COLLISION.getOr(e, Collision.GLIDING);
         if (c.any()) {
            double newVel = Math.sqrt(
               entity.getDeltaMovement().x * entity.getDeltaMovement().x + entity.getDeltaMovement().y * entity.getDeltaMovement().y + entity.getDeltaMovement().z * entity.getDeltaMovement().z
            );
            double acceleration = vel - newVel;
            boolean flag = true;
            if (entity.isCollidedHorizontally) {
               float f = (float)(acceleration * 10.0 - 3.0);
               if (f > 0.0F) {
                  if (c.blocksDamage) {
                     entity.playSound(f > 4.0F ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small", 1.0F, 1.0F);
                     entity.hurt(ModDamageSources.FLY_INTO_WALL, f);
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
               AABB aabb = entity.getBoundingBox().copy().expand(entity.width, 0.0, entity.width);
               List<LivingEntity> list = entity.level.selectEntitiesWithinAABB(LivingEntity.class, aabb, IEntitySelector.selectAnything);
               damage = ArmorAttribute.IMPACT_DAMAGE.get(entity, hero, damage);
               float knockback = PowerProperty.KNOCKBACK.getOr(e, 0.75F);
               flag = false;

               for (LivingEntity target : list) {
                  if (target != entity && target.hurt(ModDamageSources.COLLISION.apply(entity), damage)) {
                     if (knockback > 0.0F) {
                        target.motionX = target.getDeltaMovement().x + entity.getDeltaMovement().x * knockback;
                        target.motionY = target.getDeltaMovement().y + (entity.getDeltaMovement().y * knockback + 0.1);
                        target.motionZ = target.getDeltaMovement().z + entity.getDeltaMovement().z * knockback;
                        target.isAirBorne = true;
                     }

                     flag = true;
                  }
               }

               if (flag) {
                  entity.hurtResistantTime = entity.maxHurtResistantTime;
                  entity.fallDistance = 0.0F;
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

   public static boolean shouldStayInvisible(LivingEntity entity) {
      return entity.isPotionActive(MobEffect.invisibility)
         || StatusEffect.has(entity, StatEffect.STEALTH)
         || Vars.INVISIBLE.get(entity)
         || Vars.SHADOWFORM.get(entity);
   }

   public static boolean isInvisibleToMobs(Entity entity, double dist) {
      return (Vars.INVISIBLE.get(entity) || StatusEffect.has(entity, StatEffect.STEALTH)) && (dist > 4.0 || Vars.INTANGIBLE.get(entity))
         || Vars.SCALE.get(entity) <= 0.125F;
   }

   public static boolean shouldDisableCreativeModeBlockBreaking(LivingEntity entity) {
      ItemStack stack = entity.getMainHandItem();
      return stack != null && stack.getItem() instanceof IPunchWeapon && ((IPunchWeapon)stack.getItem()).isPunchWeapon(stack)
         || Vars.SHIELD.get(entity)
         || Vars.BLADE.get(entity)
         || Vars.WEB_SWINGING.get(entity) && Vars.WEB_ROPE_ID.get(entity) > -1
         || hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   public static boolean isOnGroundOrFlying(LivingEntity entity) {
      if (entity.onGround) {
         return true;
      }

      if (entity instanceof Player && ((Player)entity).getAbilities.flying) {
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
