package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.Vectors;
import com.google.common.collect.Multimap;
import net.minecraft.block.Block;
import net.minecraft.command.IEntitySelector;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatList;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class ItemBoStaff extends ItemUntextured implements IPunchWeapon {
   public ItemBoStaff() {
      this.func_77625_d(1);
      this.func_77656_e(800);
   }

   public boolean onBlockStartBreak(ItemStack itemstack, int x, int y, int z, EntityPlayer player) {
      return player.field_71075_bZ.field_75098_d;
   }

   public boolean func_77644_a(ItemStack stack, EntityLivingBase target, EntityLivingBase attacker) {
      float width = attacker.field_70130_N * 2.0F;
      Vec3 vec3 = Vectors.getOffsetCoords(attacker, 0.0, 0.0, -0.2F);
      AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(-width, 0.0, -width, width, attacker.field_70131_O, width)
         .func_72317_d(vec3.field_72450_a, attacker.field_70121_D.field_72338_b, vec3.field_72449_c);

      for (EntityLivingBase entity : attacker.field_70170_p.func_82733_a(EntityLivingBase.class, aabb, IEntitySelector.field_94557_a)) {
         if (entity != attacker) {
            ItemStack heldItem = attacker.func_70694_bm();
            if ((
                  !(attacker instanceof EntityPlayer)
                     || heldItem == null
                     || !heldItem.func_77973_b().onLeftClickEntity(heldItem, (EntityPlayer)attacker, entity)
               )
               && entity.func_70075_an()
               && !entity.func_85031_j(attacker)) {
               float attackDamage = (float)attacker.func_110148_a(SharedMonsterAttributes.field_111264_e).func_111126_e();
               float livingModifier = EnchantmentHelper.func_77512_a(attacker, entity);
               int knockback = EnchantmentHelper.func_77507_b(attacker, entity);
               if (attacker.func_70051_ag()) {
                  knockback++;
               }

               if (attackDamage > 0.0F || livingModifier > 0.0F) {
                  boolean crit = attacker.field_70143_R > 0.0F
                     && !attacker.field_70122_E
                     && !attacker.func_70617_f_()
                     && !attacker.func_70090_H()
                     && !attacker.func_70644_a(Potion.field_76440_q)
                     && attacker.field_70154_o == null;
                  if (crit && attackDamage > 0.0F) {
                     attackDamage *= 1.5F;
                  }

                  attackDamage += livingModifier;
                  boolean onFire = false;
                  int fire = EnchantmentHelper.func_90036_a(attacker);
                  if (fire > 0 && !entity.func_70027_ad()) {
                     onFire = true;
                     entity.func_70015_d(1);
                  }

                  boolean success = entity.func_70097_a(
                     attacker instanceof EntityPlayer ? DamageSource.func_76365_a((EntityPlayer)attacker) : DamageSource.func_76358_a(attacker), attackDamage
                  );
                  if (success) {
                     if (knockback > 0) {
                        double d = knockback * 0.25F;
                        double x = attacker.field_70165_t - entity.field_70165_t;
                        double z = attacker.field_70161_v - entity.field_70161_v;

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

                        entity.func_70024_g(-x, 0.1, -z);
                        attacker.field_70159_w *= 0.6;
                        attacker.field_70179_y *= 0.6;
                        attacker.func_70031_b(false);
                     }

                     if (attacker instanceof EntityPlayer) {
                        EntityPlayer player = (EntityPlayer)attacker;
                        if (crit) {
                           player.func_71009_b(entity);
                        }

                        if (livingModifier > 0.0F) {
                           player.func_71047_c(entity);
                        }

                        if (attackDamage >= 18.0F) {
                           player.func_71029_a(AchievementList.field_75999_E);
                        }

                        player.func_130011_c(entity);
                        EnchantmentHelper.func_151384_a(entity, player);
                        EnchantmentHelper.func_151385_b(player, entity);
                        player.func_71064_a(StatList.field_75951_w, Math.round(attackDamage * 10.0F));
                        if (fire > 0) {
                           entity.func_70015_d(fire * 4);
                        }

                        player.func_71020_j(0.3F);
                     }
                  } else if (onFire) {
                     entity.func_70066_B();
                  }
               }
            }
         }
      }

      stack.func_77972_a(1, attacker);
      return true;
   }

   public boolean func_77662_d() {
      return true;
   }

   public int func_77619_b() {
      return 10;
   }

   public boolean func_82789_a(ItemStack stack1, ItemStack stack2) {
      return stack2.func_77973_b() == Items.field_151042_j || super.func_82789_a(stack1, stack2);
   }

   public boolean func_150894_a(ItemStack stack, World world, Block block, int x, int y, int z, EntityLivingBase entity) {
      if (block.func_149712_f(world, x, y, z) != 0.0) {
         stack.func_77972_a(2, entity);
      }

      return true;
   }

   public Multimap getAttributeModifiers(ItemStack stack) {
      Multimap multimap = super.getAttributeModifiers(stack);
      multimap.put(SharedMonsterAttributes.field_111264_e.func_111108_a(), new AttributeModifier(field_111210_e, "Weapon modifier", 5.0, 0));
      return multimap;
   }
}
