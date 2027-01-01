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
import com.fiskmods.heroes.common.util.Side;
import com.fiskmods.heroes.common.world.ModDimensions;
import com.fiskmods.heroes.util.Raytrace;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Port fiel de KeyPressTeleport (1.7.10): teleporte + alcance da Lua. Rede (MessageTeleport) na fase 7. */
public class KeyPressTeleport extends KeyPressBase {
   public static final String KEY = "TELEPORT";

   public KeyPressTeleport() {
      this.requireModifier(Modifier.TELEPORTATION);
   }

   @Override
   public boolean serverRequirements(Player player, Hero hero, InteractionInfo info) {
      return Vars.TELEPORT_DELAY.get(player) <= 0 && !SHHelper.isEarthCrackTarget(player);
   }

   @Override
   @OnlyIn(Dist.CLIENT)
   public KeyMapping getKey(Player player, Hero hero) {
      return hero.getKey(player, "TELEPORT");
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.TELEPORTATION)) != null) {
            float range = e.get(PowerProperty.RANGE);
            HitResult mop = Raytrace.rayTraceBlocks(sender, range, 2, 1.0F);
            if (mop != null && mop instanceof BlockHitResult bhr) {
               int x = bhr.getBlockPos().getX();
               int y = bhr.getBlockPos().getY() + 1;
               int z = bhr.getBlockPos().getZ();
               float w = sender.getBbWidth() / 2.0F;
               boolean flag = false;
               AABB aabb = new AABB(-w, 0.0, -w, w, sender.getBbHeight(), w).move(0.5, 0.0, 0.5);
               if (!sender.level().noCollision(aabb.move(x, y, z))) {
                  flag = true;
                  if (bhr.getDirection() == net.minecraft.core.Direction.DOWN) {
                     flag = !sender.level().noCollision(aabb.move(x, y = (int)(y - (sender.getBbHeight() + 1.0F)), z));
                  } else {
                     while (y < sender.level().getHeight()) {
                        if (sender.level().noCollision(aabb.move(x, ++y, z))) {
                           break;
                        }
                     }

                     flag = false;
                  }
               }

               DimensionalCoords coords = new DimensionalCoords(x, y, z, sender.level().dimension().hashCode());
               if (flag) {
                  coords = null;
               } else {
                  com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(new com.fiskmods.heroes.common.network.MessageTeleport(sender, coords), sender.level().dimension());
               }

               Vars.TELEPORT_DEST.set(sender, coords);
               e.dispatchSoundAtEntity(sender, SoundTrigger.TELEPORT);
            } else if (e.get(PowerProperty.CAN_REACH_MOON)) {
               if (sender.level().dimension().hashCode() == ModDimensions.MOON_ID) {
                  float yaw = Mth.wrapDegrees(sender.getYRot());
                  float pitch = Mth.wrapDegrees(sender.getXRot());
                  if (yaw > -10.0F
                     && yaw < 10.0F
                     && pitch > -30.0F
                     && pitch < -10.0F
                     && (range > 500.0F || Raytrace.rayTraceBlocks(sender, 500.0F, 2, 1.0F) == null)) {
                     DimensionalCoords coords = new DimensionalCoords(0, 0, 0, 0);
                     com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(new com.fiskmods.heroes.common.network.MessageTeleport(sender, null), sender.level().dimension());
                     Vars.TELEPORT_DEST.set(sender, coords);
                     e.dispatchSoundAtEntity(sender, SoundTrigger.TELEPORT);
                  }
               } else if (SHHelper.isLookingAtMoon(sender, 1.0F, true) && (range > 500.0F || Raytrace.rayTraceBlocks(sender, 500.0F, 2, 1.0F) == null)) {
                  DimensionalCoords coords = new DimensionalCoords(0, 0, 0, ModDimensions.MOON_ID);
                  com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToDimension(new com.fiskmods.heroes.common.network.MessageTeleport(sender, null), sender.level().dimension());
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
