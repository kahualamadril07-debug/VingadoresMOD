package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.client.render.effect.EffectBeam;
import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.config.GriefRules;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.ModDamageSources;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityColdBall;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.common.item.mode.ColdGunMode;
import com.fiskmods.heroes.common.item.mode.IModeChangingItem;
import com.fiskmods.heroes.common.item.mode.ModeState;
import com.fiskmods.heroes.common.network.MessageSHSound;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.tileentity.TileEntityIceLayer;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.util.TemperatureHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class ItemColdGun extends ItemUntextured implements ICooldownWeapon, IModeChangingItem<ColdGunMode> {
   public ItemColdGun() {
      this.func_77625_d(1);
   }

   @Override
   public ModeState<ColdGunMode> getState() {
      return ColdGunMode.STATE;
   }

   public void onChangeMode(EntityPlayer player, ItemStack stack, ColdGunMode from, ColdGunMode to) {
      player.field_70170_p.func_72956_a(player, SHSounds.ITEM_COLDGUN_AIM.toString(), 1.0F, 0.9F - to.ordinal() * 0.1F);
   }

   @SideOnly(Side.CLIENT)
   public void func_77624_a(ItemStack stack, EntityPlayer player, List list, boolean flag) {
      list.add(
         I18n.func_135052_a(
            "tooltip.mode", new Object[]{EnumChatFormatting.AQUA + I18n.func_135052_a(ColdGunMode.STATE.get(stack).getUnlocalizedName(), new Object[0])}
         )
      );
   }

   public ItemStack func_77659_a(ItemStack stack, World world, EntityPlayer player) {
      Hero hero;
      if ((hero = HeroTracker.get(player)) != null
         && hero.hasPermission(player, "USE_COLD_GUN")
         && Vars.AIMING_TIMER.get(player) >= 1.0F
         && Vars.RECOIL.get(player) == 0.0F) {
         if (ColdGunMode.STATE.get(stack) == ColdGunMode.GRENADE) {
            if (!world.field_72995_K) {
               player.field_70170_p.func_72838_d(new EntityColdBall(world, player, DamageProfiles.COLD_BALL, 1.0F));
            }

            world.func_72956_a(player, SHSounds.ITEM_COLDGUN_GRENADE.toString(), 1.0F, 1.0F);
            ICooldownWeapon.setRecoil(player, stack, hero);
         } else {
            player.func_71008_a(stack, this.func_77626_a(stack));
            if (!world.field_72995_K) {
               SHNetworkManager.wrapper.sendToDimension(new MessageSHSound(player, "cold_gun"), player.field_71093_bK);
            }
         }
      }

      return stack;
   }

   public void onUsingTick(ItemStack stack, EntityPlayer player, int count) {
      count = this.func_77626_a(stack) - count;
      if (count > 10) {
         Hero hero;
         if (Vars.AIMING_TIMER.get(player) >= 1.0F
            && Vars.RECOIL.get(player) == 0.0F
            && (hero = HeroTracker.get(player)) != null
            && hero.hasPermission(player, "USE_COLD_GUN")) {
            float intensity = Math.min((count - 10) / 5.0F, 1.0F);
            double range = Rule.RANGE_COLDGUN.get(player, hero) * intensity;
            MovingObjectPosition mop = Raytrace.rayTrace(player, range, 3, 1.0F);
            if (mop != null
               && (
                  mop.field_72313_a != MovingObjectType.BLOCK
                     || !(player.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) instanceof BlockLiquid)
               )) {
               mop = Raytrace.rayTrace(player, range, 0, 1.0F);
            }

            if (mop != null) {
               if (mop.field_72313_a != MovingObjectType.BLOCK) {
                  if (mop.field_72308_g != null) {
                     mop.field_72308_g.func_70097_a(ModDamageSources.FREEZE.apply(player), Rule.DMG_COLDGUN.get(player, hero));
                     if (mop.field_72308_g instanceof EntityLivingBase) {
                        EntityLivingBase target = (EntityLivingBase)mop.field_72308_g;
                        if (TemperatureHelper.getCurrentBodyTemperature(target) > 0.0F) {
                           TemperatureHelper.setTemperature(target, TemperatureHelper.getTemperature(target) - 0.1F);
                        }
                     }
                  }
               } else {
                  int x = mop.field_72311_b;
                  int y = mop.field_72312_c;
                  int z = mop.field_72309_d;
                  int side = mop.field_72310_e;
                  ForgeDirection dir = ForgeDirection.getOrientation(side);
                  Block block = player.field_70170_p.func_147439_a(x, y, z);
                  if (!(block instanceof BlockLiquid)
                     && (
                        block == Blocks.field_150395_bd
                           || block == Blocks.field_150329_H
                           || block == Blocks.field_150330_I
                           || block.isReplaceable(player.field_70170_p, x, y, z)
                     )) {
                     if (block.isReplaceable(player.field_70170_p, x, y, z) && block != Blocks.field_150395_bd) {
                        side = 1;
                     }
                  } else {
                     x += dir.offsetX;
                     y += dir.offsetY;
                     z += dir.offsetZ;
                  }

                  if (GriefRules.COLDGUN.get()) {
                     List<Entity> list = player.field_70170_p.func_72839_b(null, AxisAlignedBB.func_72330_a(x, y, z, x + 1, y + 1, z + 1));
                     boolean canPlaceLayer = list.isEmpty();
                     if (canPlaceLayer
                        && FiskServerUtils.canEntityEdit(player, mop, stack)
                        && player.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) == ModBlocks.iceLayer) {
                        TileEntityIceLayer tile = (TileEntityIceLayer)player.field_70170_p
                           .func_147438_o(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d);
                        if (tile != null && tile.thickness < 64) {
                           canPlaceLayer = false;
                           tile.setThickness(++tile.thickness);
                        }
                     }

                     if (canPlaceLayer
                        && !player.field_70170_p.field_72995_K
                        && player.func_82247_a(x, y, z, side, stack)
                        && (
                           player.field_70170_p.func_147437_c(x, y, z)
                              || player.field_70170_p.func_147439_a(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) == ModBlocks.iceLayer
                                 && player.field_70170_p.func_72805_g(mop.field_72311_b, mop.field_72312_c, mop.field_72309_d) != side
                        )) {
                        player.field_70170_p.func_147465_d(x, y, z, ModBlocks.iceLayer, side, 3);
                     }
                  }
               }
            }

            if (player.field_70170_p.field_72995_K) {
               EffectRenderHandler.addPersistent(player, EffectBeam.COLD_BEAM);
            } else if (count > 610) {
               player.func_71034_by();
            }

            Vars.HEAT_VISION_LENGTH.set(player, mop != null && mop.hitInfo instanceof Double ? (Double)mop.hitInfo : range);
         } else {
            player.func_71034_by();
         }
      }
   }

   public void func_77615_a(ItemStack stack, World world, EntityPlayer player, int count) {
      ICooldownWeapon.setRecoil(player, stack);
      if (HeroTracker.has(player)) {
         world.func_72956_a(player, SHSounds.ITEM_COLDGUN_BEAM_STOP.toString(), 1.0F, 1.0F);
      }
   }

   public int func_77626_a(ItemStack stack) {
      return 72000;
   }

   public boolean onEntitySwing(EntityLivingBase entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   @Override
   public int getCooldownTime(ItemStack stack, EntityLivingBase entity, Hero hero) {
      return ColdGunMode.STATE.get(stack) == ColdGunMode.GRENADE ? Rule.COOLDOWN_COLDGUN.get(entity, hero) : 4;
   }
}
