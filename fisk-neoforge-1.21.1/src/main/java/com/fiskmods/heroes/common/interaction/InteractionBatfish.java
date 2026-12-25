package com.fiskmods.heroes.common.interaction;

import com.fiskmods.heroes.client.sound.SHSounds;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.network.TargetPoint;
import com.fiskmods.heroes.common.util.Side;
import java.util.Locale;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.entity.SignText;

/** Port fiel de InteractionBatfish (1.7.10): easter egg "batfish" em placas. */
public class InteractionBatfish extends Interaction {
   public InteractionBatfish() {
   }

   @Override
   public boolean listen(Player sender, Player clientPlayer, InteractionInfo info, Side side) {
      if (info.type == InteractionType.RIGHT_CLICK_BLOCK) {
         if (sender.level().getBlockEntity(new net.minecraft.core.BlockPos(info.x, info.y, info.z)) instanceof SignBlockEntity sign) {
            // fiel: texto das 4 linhas originais -> frente e verso da placa (1.21.1)
            SignText front = sign.getFrontText();
            SignText back = sign.getBackText();

            for (int i = 0; i < 4; i++) {
               if (front.getMessage(i, false).getString().toLowerCase(Locale.ROOT).contains("batfish")) {
                  return true;
               }

               if (back.getMessage(i, false).getString().toLowerCase(Locale.ROOT).contains("batfish")) {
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
         if (sender.level().getBlockEntity(new net.minecraft.core.BlockPos(info.x, info.y, info.z)) instanceof SignBlockEntity sign) {
            SignText front = sign.getFrontText();
            SignText back = sign.getBackText();

            for (int i = 0; i < 4; i++) {
               if (front.getMessage(i, false).getString().matches("bAtFiSh|BaTfIsH")) {
                  SHAchievements.SECRET.award(sender); // fiel: func_71029_a(SECRET)
                  break;
               }

               if (back.getMessage(i, false).getString().matches("bAtFiSh|BaTfIsH")) {
                  SHAchievements.SECRET.award(sender); // fiel: func_71029_a(SECRET)
                  break;
               }
            }
         }

         sender.level().playSound(null, info.x + 0.5, info.y + 0.5, info.z + 0.5, SHSounds.RANDOM_BATFISH.getEvent(), net.minecraft.sounds.SoundSource.NEUTRAL, 1.0F, 1.0F);
      }
   }

   @Override
   public TargetPoint getTargetPoint(Player player, InteractionInfo Info) {
      return TARGET_NONE;
   }
}
