package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.Vectors;
import com.google.common.collect.Multimap;
import net.minecraft.world.level.block.Block;
import net.minecraft.commands.IEntitySelector;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffect;
import com.fiskmods.heroes.common.compat.AchievementList;
import net.minecraft.stats.StatList;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.level.Level;

public class ItemBoStaff extends ItemUntextured implements IPunchWeapon {
   public ItemBoStaff() {
      this.setMaxStackSize(1);
      this.setMaxDurability(800);
   }

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, Player player) {
      return player.capabilities.isCreativeMode;
   }

   public boolean hitEntity(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      float width = attacker.width * 2.0F;
      Vec3 vec3 = Vectors.getOffsetCoords(attacker, 0.0, 0.0, -0.2F);
      AABB aabb = AABB.getBoundingBox(-width, 0.0, -width, width, attacker.height, width)
         .offset(vec3.xCoord, attacker.boundingBox.minY, vec3.zCoord);

      for (LivingEntity entity : attacker.worldObj.selectEntitiesWithinAABB(LivingEntity.class, aabb, IEntitySelector.selectAnything)) {
         if (entity != attacker) {
            ItemStack heldItem = attacker.getHeldItem();
            if ((
                  !(attacker instanceof Player)
                     || heldItem == null
                     || !heldItem.getItem().onLeftClickEntity(heldItem, (Player)attacker, entity)
               )
               && entity.canAttackWithItem()
               && !entity.hitByEntity(attacker)) {
               float attackDamage = (float)attacker.getEntityAttribute(Attributes.attackDamage).getAttributeValue();
               float livingModifier = EnchantmentHelper.getEnchantmentModifierLiving(attacker, entity);
               int knockback = EnchantmentHelper.getKnockbackModifier(attacker, entity);
               if (attacker.isSprinting()) {
                  knockback++;
               }

               if (attackDamage > 0.0F || livingModifier > 0.0F) {
                  boolean crit = attacker.fallDistance > 0.0F
                     && !attacker.onGround
                     && !attacker.isOnLadder()
                     && !attacker.isInWater()
                     && !attacker.isPotionActive(MobEffect.blindness)
                     && attacker.ridingEntity == null;
                  if (crit && attackDamage > 0.0F) {
                     attackDamage *= 1.5F;
                  }

                  attackDamage += livingModifier;
                  boolean onFire = false;
                  int fire = EnchantmentHelper.getFireAspectModifier(attacker);
                  if (fire > 0 && !entity.isBurning()) {
                     onFire = true;
                     entity.setFire(1);
                  }

                  boolean success = entity.attackEntityFrom(
                     attacker instanceof Player ? DamageSource.causePlayerDamage((Player)attacker) : DamageSource.causeMobDamage(attacker), attackDamage
                  );
                  if (success) {
                     if (knockback > 0) {
                        double d = knockback * 0.25F;
                        double x = attacker.posX - entity.posX;
                        double z = attacker.posZ - entity.posZ;

                        while (Math.sqrt(x * x + z * z) > d) {
                           double d1 = 0.95;
                           x *= d1;
                           z *= d1;
                        }

                        while (Math.sqrt(x * x + z * z) < d) {
                           double d1 = 1.05;
                           x *= d1;
                           z *= d1;
                        }

                        entity.addVelocity(-x, 0.1, -z);
                        attacker.motionX *= 0.6;
                        attacker.motionZ *= 0.6;
                        attacker.setSprinting(false);
                     }

                     if (attacker instanceof Player) {
                        Player player = (Player)attacker;
                        if (crit) {
                           player.onCriticalHit(entity);
                        }

                        if (livingModifier > 0.0F) {
                           player.onEnchantmentCritical(entity);
                        }

                        if (attackDamage >= 18.0F) {
                           player.triggerAchievement(AchievementList.overkill);
                        }

                        player.setLastAttacker(entity);
                        EnchantmentHelper.func_151384_a(entity, player);
                        EnchantmentHelper.func_151385_b(player, entity);
                        player.addStat(StatList.damageDealtStat, Math.round(attackDamage * 10.0F));
                        if (fire > 0) {
                           entity.setFire(fire * 4);
                        }

                        player.addExhaustion(0.3F);
                     }
                  } else if (onFire) {
                     entity.extinguish();
                  }
               }
            }
         }
      }

      stack.damageItem(1, attacker);
      return true;
   }

   public boolean isFull3D() {
      return true;
   }

   public int getItemEnchantability() {
      return 10;
   }

   public boolean getIsRepairable(ItemStack stack1, ItemStack stack2) {
      return stack2.getItem() == Items.iron_ingot || super.getIsRepairable(stack1, stack2);
   }

   public boolean onBlockDestroyed(ItemStack stack, Level world, Block block, int x, int y, int z, LivingEntity entity) {
      if (block.getBlockHardness(world, x, y, z) != 0.0) {
         stack.damageItem(2, entity);
      }

      return true;
   }

   public Multimap getAttributeModifiers(ItemStack stack) {
      Multimap multimap = super.getAttributeModifiers(stack);
      multimap.put(Attributes.attackDamage.getAttributeUnlocalizedName(), new AttributeModifier(itemModifierUUID, "Weapon modifier", 5.0, 0));
      return multimap;
   }
}
