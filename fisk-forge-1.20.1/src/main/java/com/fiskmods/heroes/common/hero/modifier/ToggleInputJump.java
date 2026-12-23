package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import java.util.function.Consumer;
import net.minecraft.world.level.entity.player.Player;

public class ToggleInputJump {
   private boolean prevJumping;
   private int flyToggleTimer;

   public ToggleInputJump() {
   }

   public void tick(Player player, boolean shouldDisable, boolean disableFlying, Consumer<Boolean> c) {
      if (this.flyToggleTimer > 0) {
         this.flyToggleTimer--;
      }

      if (!shouldDisable || disableFlying && this.flyToggleTimer != 0 && player.capabilities.isFlying) {
         if (FiskHeroes.proxy.getMovementInput().jump() && !this.prevJumping) {
            if (this.flyToggleTimer > 0) {
               c.accept(true);
               if (disableFlying && player.capabilities.isFlying) {
                  player.capabilities.isFlying = false;
                  player.sendPlayerAbilities();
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
