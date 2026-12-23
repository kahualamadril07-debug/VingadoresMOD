package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import java.util.function.Consumer;
import net.minecraft.entity.player.EntityPlayer;

public class ToggleInputJump {
   private boolean prevJumping;
   private int flyToggleTimer;

   public ToggleInputJump() {
   }

   public void tick(EntityPlayer player, boolean shouldDisable, boolean disableFlying, Consumer<Boolean> c) {
      if (this.flyToggleTimer > 0) {
         this.flyToggleTimer--;
      }

      if (!shouldDisable || disableFlying && this.flyToggleTimer != 0 && player.field_71075_bZ.field_75100_b) {
         if (FiskHeroes.proxy.getMovementInput().jump() && !this.prevJumping) {
            if (this.flyToggleTimer > 0) {
               c.accept(true);
               if (disableFlying && player.field_71075_bZ.field_75100_b) {
                  player.field_71075_bZ.field_75100_b = false;
                  player.func_71016_p();
               }
            }

            if (this.flyToggleTimer == 0) {
               this.flyToggleTimer = 7;
            }
         }
      } else {
         c.accept(false);
      }

      this.prevJumping = FiskHeroes.proxy.getMovementInput().jump();
   }
}
