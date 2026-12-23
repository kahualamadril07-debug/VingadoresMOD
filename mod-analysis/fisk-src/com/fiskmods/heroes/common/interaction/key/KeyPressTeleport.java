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
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class KeyPressTeleport extends KeyPressBase {
   public static final String KEY = "TELEPORT";

   public KeyPressTeleport() {
      this.requireModifier(Modifier.TELEPORTATION);
   }

   @Override
   public boolean serverRequirements(EntityPlayer player, Hero hero, InteractionInfo info) {
      return Vars.TELEPORT_DELAY.get(player) <= 0 && !SHHelper.isEarthCrackTarget(player);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public KeyBinding getKey(EntityPlayer player, Hero hero) {
      return hero.getKey(player, "TELEPORT");
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         Hero hero = HeroTracker.get(sender);
         ModifierEntry e;
         if (hero != null && (e = hero.getEnabledModifier(sender, Modifier.TELEPORTATION)) != null) {
            float range = e.get(PowerProperty.RANGE);
            MovingObjectPosition mop = Raytrace.rayTraceBlocks(sender, range, 2, 1.0F);
            if (mop != null && mop.field_72313_a == MovingObjectType.BLOCK) {
               int x = mop.field_72311_b;
               int y = mop.field_72312_c + 1;
               int z = mop.field_72309_d;
               float w = sender.field_70130_N / 2.0F;
               boolean flag = false;
               AxisAlignedBB aabb = AxisAlignedBB.func_72330_a(-w, 0.0, -w, w, sender.field_70131_O, w).func_72317_d(0.5, 0.0, 0.5);
               if (sender.field_70170_p.func_72829_c(aabb.func_72325_c(x, y, z))) {
                  flag = true;
                  if (mop.field_72310_e == 0) {
                     flag = sender.field_70170_p.func_72829_c(aabb.func_72325_c(x, y = (int)(y - (sender.field_70131_O + 1.0F)), z));
                  } else {
                     while (y < sender.field_70170_p.func_72940_L()) {
                        if (!sender.field_70170_p.func_72829_c(aabb.func_72325_c(x, ++y, z))) {
                           break;
                        }
                     }

                     flag = false;
                  }
               }

               DimensionalCoords coords = new DimensionalCoords(x, y, z, sender.field_71093_bK);
               if (flag) {
                  coords = null;
               } else {
                  SHNetworkManager.wrapper.sendToDimension(new MessageTeleport(sender, coords), sender.field_71093_bK);
               }

               Vars.TELEPORT_DEST.set(sender, coords);
               e.dispatchSoundAtEntity(sender, SoundTrigger.TELEPORT);
            } else if (e.get(PowerProperty.CAN_REACH_MOON)) {
               if (sender.field_71093_bK == ModDimensions.MOON_ID) {
                  float yaw = MathHelper.func_76142_g(sender.field_70177_z);
                  float pitch = MathHelper.func_76142_g(sender.field_70125_A);
                  if (yaw > -10.0F
                     && yaw < 10.0F
                     && pitch > -30.0F
                     && pitch < -10.0F
                     && (range > 500.0F || Raytrace.rayTraceBlocks(sender, 500.0, 2, 1.0F) == null)) {
                     DimensionalCoords coords = new DimensionalCoords(0, 0, 0, 0);
                     SHNetworkManager.wrapper.sendToDimension(new MessageTeleport(sender, null), sender.field_71093_bK);
                     Vars.TELEPORT_DEST.set(sender, coords);
                     e.dispatchSoundAtEntity(sender, SoundTrigger.TELEPORT);
                  }
               } else if (SHHelper.isLookingAtMoon(sender, 1.0F, true) && (range > 500.0F || Raytrace.rayTraceBlocks(sender, 500.0, 2, 1.0F) == null)) {
                  DimensionalCoords coords = new DimensionalCoords(0, 0, 0, ModDimensions.MOON_ID);
                  SHNetworkManager.wrapper.sendToDimension(new MessageTeleport(sender, null), sender.field_71093_bK);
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
