package com.fiskmods.fisktag.common.game.setup;

import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageScoreEvent;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.fiskmods.heroes.common.compat.I18n;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.server.level.ServerPlayer;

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

   @SideOnly(Side.CLIENT)
   public String getLocalizedName() {
      return I18n.format(this.getUnlocalizedName(), new Object[0]);
   }

   public void add(LivingEntity entity, int ticks) {
      FiskTagSession.get(entity.worldObj).ifPresent(t -> t.increaseScore(entity, this.amount));
      if (entity instanceof ServerPlayer) {
         FTNetworkManager.wrapper.sendTo(new MessageScoreEvent(this), (ServerPlayer)entity);
      }
   }

   public enum ScoreReason {
      KILL,
      MELEE,
      FRIENDLY_FIRE,
      VICTORY,
      BOUNTY;

      ScoreReason() {
      }

      public ScoreEvent get(Gamemode gamemode) {
         return gamemode.getScoreEvent(this);
      }
   }
}
