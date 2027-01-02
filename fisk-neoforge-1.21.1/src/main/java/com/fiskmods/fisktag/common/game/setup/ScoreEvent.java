package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageScoreEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

/** Port fiel de ScoreEvent (fisktag 1.7.10): eventos de pontuação da partida. */
public enum ScoreEvent {
   KILL("kill", 100),
   KILL_BOUNTY("killBounty", 250),
   KILL_NONBOUNTY("killNonBounty", 0),
   VICTORY("victory", 500),
   ELIMINATION("elimination", 500),
   VICTORY_ELIM("victoryElim", 1000),
   VICTORY_SOLO("victorySolo", 1000),
   HEADSHOT("headshot", 50),
   MELEE("melee", 75),
   MELEE_ELIM("meleeElim", 150),
   CAPTURE("capture", 150),
   DEFENSIVE("defensive", 50),
   OFFENSIVE("offensive", 50),
   FRIENDLY_FIRE("friendlyFire", -200),
   FRIENDLY_FIRE_ELIM("friendlyFireElim", -1000);

   public final String name;
   public final int amount;

   ScoreEvent(String name, int amount) {
      this.name = name;
      this.amount = amount;
   }

   public String getUnlocalizedName() {
      return "fisktag.ingame.scoreevent." + this.name;
   }

   @OnlyIn(Dist.CLIENT)
   public String getLocalizedName() {
      return Component.translatable(this.getUnlocalizedName()).getString();
   }

   public void add(LivingEntity entity, int ticks) {
      FiskTagSession.get(entity.level()).ifPresent(t -> t.increaseScore(entity, this.amount));
      if (entity instanceof ServerPlayer serverPlayer) {
         FTNetworkManager.wrapper.sendTo(new MessageScoreEvent(this), serverPlayer);
      }
   }

   public enum ScoreReason {
      KILL,
      MELEE,
      FRIENDLY_FIRE,
      VICTORY,
      BOUNTY;

      public ScoreEvent get(Gamemode gamemode) {
         return gamemode.getScoreEvent(this);
      }
   }
}
