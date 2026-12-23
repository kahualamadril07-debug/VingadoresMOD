package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.network.NetworkRegistry.TargetPoint;
import com.fiskmods.heroes.common.network.Side;
import java.util.Locale;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;

public class InteractionBatfish extends Interaction {
   public InteractionBatfish() {
   }

   @Override
   public boolean listen(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (info.type == InteractionType.RIGHT_CLICK_BLOCK) {
         BlockEntity tile = sender.worldObj.getTileEntity(info.x, info.y, info.z);
         if (tile instanceof TileEntitySign) {
            TileEntitySign sign = (TileEntitySign)tile;

            for (String s : sign.signText) {
               if (s.toLowerCase(Locale.ROOT).contains("batfish")) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   @Override
   public void receive(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (side.isServer()) {
         BlockEntity tile = sender.worldObj.getTileEntity(info.x, info.y, info.z);
         if (tile instanceof TileEntitySign) {
            TileEntitySign sign = (TileEntitySign)tile;

            for (String s : sign.signText) {
               if (s.matches("bAtFiSh|BaTfIsH")) {
                  sender.triggerAchievement(SHAchievements.SECRET);
                  break;
               }
            }
         }

         sender.worldObj.playSoundEffect(info.x + 0.5, info.y + 0.5, info.z + 0.5, SHSounds.RANDOM_BATFISH.toString(), 1.0F, 1.0F);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
