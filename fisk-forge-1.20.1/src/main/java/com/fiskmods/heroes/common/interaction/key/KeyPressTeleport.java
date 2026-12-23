package com.fiskmods.heroes.common.interaction.key;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.interaction.InteractionInfo;
import com.fiskmods.heroes.common.network.MessageTeleport;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.KeyMapping;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import com.fiskmods.heroes.util.MovingObjectPosition;
import com.fiskmods.heroes.util.MovingObjectPosition.MovingObjectType;

public class KeyPressTeleport extends KeyPressBase {
   public static final String KEY = "TELEPORT";

   public KeyPressTeleport() {
      this.requireModifier(Modifier.TELEPORTATION);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.TELEPORT_DELAY.get(player) <= 0 && !SHHelper.isEarthCrackTarget(player);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(Player player, Hero hero) {
      return hero.getKey(player, "TELEPORT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.TELEPORTATION)) != null) {
            float range = e.get(PowerProperty.RANGE);
            MovingObjectPosition mop = Raytrace.rayTraceBlocks(sender, range, 2, 1.0F);
            if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
               int x = mop.blockX;
               int y = mop.blockY + 1;
               int z = mop.blockZ;
               float w = sender.width / 2.0F;
               boolean flag = false;
               AABB aabb = AABB.getBoundingBox(-w, 0.0, -w, w, sender.height, w).offset(0.5, 0.0, 0.5);
               if (sender.worldObj.checkBlockCollision(aabb.getOffsetBoundingBox(x, y, z))) {
                  flag = true;
                  if (mop.sideHit == 0) {
                     flag = sender.worldObj.checkBlockCollision(aabb.getOffsetBoundingBox(x, y = (int)(y - (sender.height + 1.0F)), z));
                  } else {
                     while (y < sender.worldObj.getActualHeight()) {
                        if (!sender.worldObj.checkBlockCollision(aabb.getOffsetBoundingBox(x, ++y, z))) {
                           break;
                        }
                     }

                     flag = false;
                  }
               }

               DimensionalCoords coords = new DimensionalCoords(x, y, z, sender.dimension);
               if (flag) {
                  coords = null;
               } else {
                  SHNetworkManager.wrapper.sendToDimension(new MessageTeleport(sender, coords), sender.dimension);
               }

               Vars.TELEPORT_DEST.set(sender, coords);
               e.dispatchSoundAtEntity(sender, SoundTrigger.TELEPORT);
            } else if (e.get(PowerProperty.CAN_REACH_MOON)) {
               if (sender.dimension == ModDimensions.MOON_ID) {
                  float yaw = Mth.wrapAngleTo180_float(sender.rotationYaw);
                  float pitch = Mth.wrapAngleTo180_float(sender.rotationPitch);
                  if (yaw > -10.0F
                     && yaw < 10.0F
                     && pitch > -30.0F
                     && pitch < -10.0F
                     && (range > 500.0F || Raytrace.rayTraceBlocks(sender, 500.0, 2, 1.0F) == null)) {
                     DimensionalCoords coords = new DimensionalCoords(0, 0, 0, 0);
                     SHNetworkManager.wrapper.sendToDimension(new MessageTeleport(sender, null), sender.dimension);
                     Vars.TELEPORT_DEST.set(sender, coords);
                     e.dispatchSoundAtEntity(sender, SoundTrigger.TELEPORT);
                  }
               } else if (SHHelper.isLookingAtMoon(sender, 1.0F, true) && (range > 500.0F || Raytrace.rayTraceBlocks(sender, 500.0, 2, 1.0F) == null)) {
                  DimensionalCoords coords = new DimensionalCoords(0, 0, 0, ModDimensions.MOON_ID);
                  SHNetworkManager.wrapper.sendToDimension(new MessageTeleport(sender, null), sender.dimension);
                  Vars.TELEPORT_DEST.set(sender, coords);
                  e.dispatchSoundAtEntity(sender, SoundTrigger.TELEPORT);
               }
            }

            Vars.TELEPORT_DELAY.set(sender, (byte)6).sync();
         }
      }
   }

   @Override
   public boolean syncWithServer() {
      return true;
   }
}
