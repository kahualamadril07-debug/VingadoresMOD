package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import java.util.Locale;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntitySign;

public class InteractionBatfish extends Interaction {
   public InteractionBatfish() {
   }

   @Override
   public boolean listen(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (info.type == InteractionType.RIGHT_CLICK_BLOCK) {
         TileEntity tile = sender.field_70170_p.func_147438_o(info.x, info.y, info.z);
         if (tile instanceof TileEntitySign) {
            TileEntitySign sign = (TileEntitySign)tile;

            for (String s : sign.field_145915_a) {
               if (s.toLowerCase(Locale.ROOT).contains("batfish")) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @Override
   public void receive(EntityPlayer sender, EntityPlayer clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         TileEntity tile = sender.field_70170_p.func_147438_o(info.x, info.y, info.z);
         if (tile instanceof TileEntitySign) {
            TileEntitySign sign = (TileEntitySign)tile;

            for (String s : sign.field_145915_a) {
               if (s.matches("bAtFiSh|BaTfIsH")) {
                  sender.func_71029_a(SHAchievements.SECRET);
                  break;
               }
            }
         }

         sender.field_70170_p.func_72908_a(info.x + 0.5, info.y + 0.5, info.z + 0.5, SHSounds.RANDOM_BATFISH.toString(), 1.0F, 1.0F);
      }
   }

   @Override
   public TargetPoint getTargetPoint(EntityPlayer player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
