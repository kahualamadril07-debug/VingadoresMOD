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
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BlockLiquid;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.level.level.Level;
import com.fiskmods.heroes.common.compat.ForgeDirection;

public class ItemColdGun extends ItemUntextured implements ICooldownWeapon, IModeChangingItem<ColdGunMode> {
   public ItemColdGun() {
      this.setMaxStackSize(1);
   }

   @Override
   public ModeState<ColdGunMode> getState() {
      return ColdGunMode.STATE;
   }

   public void onChangeMode(Player player, ItemStack stack, ColdGunMode from, ColdGunMode to) {
      player.worldObj.playSoundAtEntity(player, SHSounds.ITEM_COLDGUN_AIM.toString(), 1.0F, 0.9F - to.ordinal() * 0.1F);
   }

   @SideOnly(Side.CLIENT)
   public void addInformation(ItemStack stack, Player player, List list, boolean flag) {
      list.add(
         I18n.format(
            "tooltip.mode", new Object[]{EnumChatFormatting.AQUA + I18n.format(ColdGunMode.STATE.get(stack).getUnlocalizedName(), new Object[0])}
         )
      );
   }

   public ItemStack onItemRightClick(ItemStack stack, Level world, Player player) {
      Hero hero;
      if ((hero = HeroTracker.get(player)) != null
         && hero.hasPermission(player, "USE_COLD_GUN")
         && Vars.AIMING_TIMER.get(player) >= 1.0F
         && Vars.RECOIL.get(player) == 0.0F) {
         if (ColdGunMode.STATE.get(stack) == ColdGunMode.GRENADE) {
            if (!world.isRemote) {
               player.worldObj.spawnEntityInWorld(new EntityColdBall(world, player, DamageProfiles.COLD_BALL, 1.0F));
            }

            world.playSoundAtEntity(player, SHSounds.ITEM_COLDGUN_GRENADE.toString(), 1.0F, 1.0F);
            ICooldownWeapon.setRecoil(player, stack, hero);
         } else {
            player.setItemInUse(stack, this.getMaxItemUseDuration(stack));
            if (!world.isRemote) {
               SHNetworkManager.wrapper.sendToDimension(new MessageSHSound(player, "cold_gun"), player.dimension);
            }
         }
      }

      return stack;
   }

   public void onUsingTick(ItemStack stack, Player player, int count) {
      count = this.getMaxItemUseDuration(stack) - count;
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
                  mop.typeOfHit != MovingObjectType.BLOCK
                     || !(player.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ) instanceof BlockLiquid)
               )) {
               mop = Raytrace.rayTrace(player, range, 0, 1.0F);
            }

            if (mop != null) {
               if (mop.typeOfHit != MovingObjectType.BLOCK) {
                  if (mop.entityHit != null) {
                     mop.entityHit.attackEntityFrom(ModDamageSources.FREEZE.apply(player), Rule.DMG_COLDGUN.get(player, hero));
                     if (mop.entityHit instanceof LivingEntity) {
                        LivingEntity target = (LivingEntity)mop.entityHit;
                        if (TemperatureHelper.getCurrentBodyTemperature(target) > 0.0F) {
                           TemperatureHelper.setTemperature(target, TemperatureHelper.getTemperature(target) - 0.1F);
                        }
                     }
                  }
               } else {
                  int x = mop.blockX;
                  int y = mop.blockY;
                  int z = mop.blockZ;
                  int side = mop.sideHit;
                  ForgeDirection dir = ForgeDirection.getOrientation(side);
                  Block block = player.worldObj.getBlock(x, y, z);
                  if (!(block instanceof BlockLiquid)
                     && (
                        block == Blocks.vine
                           || block == Blocks.tallgrass
                           || block == Blocks.deadbush
                           || block.isReplaceable(player.worldObj, x, y, z)
                     )) {
                     if (block.isReplaceable(player.worldObj, x, y, z) && block != Blocks.vine) {
                        side = 1;
                     }
                  } else {
                     x += dir.offsetX;
                     y += dir.offsetY;
                     z += dir.offsetZ;
                  }

                  if (GriefRules.COLDGUN.get()) {
                     List<Entity> list = player.worldObj.getEntitiesWithinAABBExcludingEntity(null, AABB.getBoundingBox(x, y, z, x + 1, y + 1, z + 1));
                     boolean canPlaceLayer = list.isEmpty();
                     if (canPlaceLayer
                        && FiskServerUtils.canEntityEdit(player, mop, stack)
                        && player.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ) == ModBlocks.iceLayer) {
                        TileEntityIceLayer tile = (TileEntityIceLayer)player.worldObj
                           .getTileEntity(mop.blockX, mop.blockY, mop.blockZ);
                        if (tile != null && tile.thickness < 64) {
                           canPlaceLayer = false;
                           tile.setThickness(++tile.thickness);
                        }
                     }

                     if (canPlaceLayer
                        && !player.worldObj.isRemote
                        && player.canPlayerEdit(x, y, z, side, stack)
                        && (
                           player.worldObj.isAirBlock(x, y, z)
                              || player.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ) == ModBlocks.iceLayer
                                 && player.worldObj.getBlockMetadata(mop.blockX, mop.blockY, mop.blockZ) != side
                        )) {
                        player.worldObj.setBlock(x, y, z, ModBlocks.iceLayer, side, 3);
                     }
                  }
               }
            }

            if (player.worldObj.isRemote) {
               EffectRenderHandler.addPersistent(player, EffectBeam.COLD_BEAM);
            } else if (count > 610) {
               player.stopUsingItem();
            }

            Vars.HEAT_VISION_LENGTH.set(player, mop != null && mop.hitInfo instanceof Double ? (Double)mop.hitInfo : range);
         } else {
            player.stopUsingItem();
         }
      }
   }

   public void onPlayerStoppedUsing(ItemStack stack, Level world, Player player, int count) {
      ICooldownWeapon.setRecoil(player, stack);
      if (HeroTracker.has(player)) {
         world.playSoundAtEntity(player, SHSounds.ITEM_COLDGUN_BEAM_STOP.toString(), 1.0F, 1.0F);
      }
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 72000;
   }

   public boolean onEntitySwing(LivingEntity entity, ItemStack stack) {
      return SHHelper.hasLeftClickKey(entity, HeroTracker.get(entity));
   }

   @Override
   public int getCooldownTime(ItemStack stack, LivingEntity entity, Hero hero) {
      return ColdGunMode.STATE.get(stack) == ColdGunMode.GRENADE ? Rule.COOLDOWN_COLDGUN.get(entity, hero) : 4;
   }
}
