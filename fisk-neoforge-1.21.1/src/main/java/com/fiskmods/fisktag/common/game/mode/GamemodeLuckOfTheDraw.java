package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageLoadoutOverride;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.hero.HeroIteration;
import java.util.Random;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de GamemodeLuckOfTheDraw (fisktag 1.7.10): loadout aleatório por seed do jogador. */
public class GamemodeLuckOfTheDraw extends Gamemode {
   public GamemodeLuckOfTheDraw(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public Pair<HeroIteration, ItemStack> getEquipment(ServerFiskTagMatch match, Player player, ScoreTeam team, FTPlayerData data) {
      FiskTagConfig config = FTMapData.get(player.level()).getConfig();
      if (config == null) {
         return super.getEquipment(match, player, team, data);
      }

      if (data.randomSeed == 0L) {
         data.randomSeed = player.getRandom().nextLong();
      }

      Random r = new Random(data.randomSeed);
      FiskTagWeapon weapon = (FiskTagWeapon)config.getWeapons().get(r.nextInt(config.getWeapons().size()));
      int classIndex = r.nextInt(config.getClasses().size());
      FTNetworkManager.wrapper.sendTo(new MessageLoadoutOverride(classIndex, weapon.getName()), (ServerPlayer)player);
      return Pair.of(config.getClass(classIndex).getSuit(team, 0), weapon.create());
   }

   @Override
   public void onPlayerDeath(
      FiskTagSession session, FiskTagMatch match, Player player, LivingEntity attacker, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon
   ) {
      if (attacker != player && attacker instanceof Player) {
         FTPlayerData.getData((Player)attacker).randomSeed = attacker.getRandom().nextLong();
         match.resetPlayer((Player)attacker, ScoreTeam.get(attacker));
      }
   }
}
