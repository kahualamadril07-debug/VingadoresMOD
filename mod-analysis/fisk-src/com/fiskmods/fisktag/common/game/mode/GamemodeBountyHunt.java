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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class GamemodeBountyHunt extends Gamemode {
   public GamemodeBountyHunt(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public void onUpdatePlayer(ServerFiskTagMatch match, EntityPlayer player, FTPlayerData data) {
      if (!player.field_70170_p.field_72995_K) {
         if (!data.hasBountyTarget()) {
            this.rerollBountyTarget(player, data);
         } else {
            Entity target = data.getBountyEntity();
            if (target == null
               || target == player
               || !FTPlayerData.PlayerState.get(target).isPlaying()
               || target instanceof EntityLivingBase && ((EntityLivingBase)target).func_142014_c(player)) {
               this.rerollBountyTarget(player, data);
            }
         }
      }
   }

   @Override
   public void onPlayerDeath(
      FiskTagSession session, FiskTagMatch match, EntityPlayer player, EntityLivingBase attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
      if (attacker != player && attacker instanceof EntityPlayer) {
         FTPlayerData data = FTPlayerData.getData((EntityPlayer)attacker);
         if (data.isBountyTarget(player)) {
            this.rerollBountyTarget((EntityPlayer)attacker, data);
         }
      }
   }

   private void rerollBountyTarget(EntityPlayer player, FTPlayerData data) {
      ScoreTeam team = ScoreTeam.get(player).swap();
      List<EntityPlayer> enemies;
      if (team != null && !(enemies = team.getMembers(player.field_70170_p)).isEmpty()) {
         EntityPlayer target = enemies.get(player.func_70681_au().nextInt(enemies.size()));
         data.setBountyTarget(target.func_70005_c_());
      } else {
         data.setBountyTarget(null);
      }
   }

   @Override
   public ScoreEvent.ScoreReason getKillScoreReason(
      FiskTagSession session, FiskTagMatch match, EntityPlayer player, EntityLivingBase attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
      return attacker != player && attacker instanceof EntityPlayer && FTPlayerData.getData((EntityPlayer)attacker).isBountyTarget(player)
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
