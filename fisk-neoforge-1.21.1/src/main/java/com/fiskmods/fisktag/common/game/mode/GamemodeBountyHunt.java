package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreEvent;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Port fiel de GamemodeBountyHunt (fisktag 1.7.10): matar o alvo vale bônus; alvo redefinido ao morrer/sair. */
public class GamemodeBountyHunt extends Gamemode {
   public GamemodeBountyHunt(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public void onUpdatePlayer(ServerFiskTagMatch match, Player player, FTPlayerData data) {
      if (!player.level().isClientSide()) {
         if (!data.hasBountyTarget()) {
            this.rerollBountyTarget(player, data);
         } else {
            Entity target = data.getBountyEntity();
            if (target == null
               || target == player
               || !FTPlayerData.PlayerState.get(target).isPlaying()
               || target instanceof LivingEntity && ((LivingEntity)target).isOnSameTeam(player)) {
               this.rerollBountyTarget(player, data);
            }
         }
      }
   }

   @Override
   public void onPlayerDeath(
      FiskTagSession session, FiskTagMatch match, Player player, LivingEntity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
      if (attacker != player && attacker instanceof Player) {
         FTPlayerData data = FTPlayerData.getData((Player)attacker);
         if (data.isBountyTarget(player)) {
            this.rerollBountyTarget((Player)attacker, data);
         }
      }
   }

   private void rerollBountyTarget(Player player, FTPlayerData data) {
      ScoreTeam team = ScoreTeam.get(player).swap();
      List<Player> enemies;
      if (team != null && !(enemies = team.getMembers(player.level())).isEmpty()) {
         Player target = enemies.get(player.getRandom().nextInt(enemies.size()));
         data.setBountyTarget(target.getName().getString());
      } else {
         data.setBountyTarget(null);
      }
   }

   @Override
   public ScoreEvent.ScoreReason getKillScoreReason(
      FiskTagSession session, FiskTagMatch match, Player player, LivingEntity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
      return attacker != player && attacker instanceof Player && FTPlayerData.getData((Player)attacker).isBountyTarget(player)
         ? ScoreEvent.ScoreReason.BOUNTY
         : ScoreEvent.ScoreReason.KILL;
   }

   @Override
   public ScoreEvent getScoreEvent(ScoreEvent.ScoreReason reason) {
      switch (reason) {
         case BOUNTY:
            return ScoreEvent.KILL_BOUNTY;
         case KILL:
            return ScoreEvent.KILL_NONBOUNTY;
         default:
            return super.getScoreEvent(reason);
      }
   }
}
