package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageShuffleAlert;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Port fiel de GamemodeShuffle (fisktag 1.7.10): a cada 10 min os jogadores trocam de posição em cadeia.
 *  NOTA (1.21.1): o setPosition via conexão do 1.7 vira teleportTo do ServerPlayer. */
public class GamemodeShuffle extends Gamemode {
   public GamemodeShuffle(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public FiskTagMatch.Result onUpdateMatch(ServerFiskTagMatch match, Level world, int redScore, int blueScore) {
      if (world.players().size() < 2) {
         return FiskTagMatch.Result.CONTINUE;
      }

      int time = match.getTimeRemaining() % 600;
      if (time == 60) {
         FTNetworkManager.wrapper.sendToDimension(new MessageShuffleAlert(), world.dimension());
      }

      if (time == 0) {
         List<GamemodeShuffle.SwapEntry> swaps = new ArrayList<>();
         List<Player> players = new ArrayList<>(world.players());
         players.removeIf(t -> ScoreTeam.get(t) == null);
         Player target = players.remove(0);
         Player first = target;

         while (!players.isEmpty()) {
            Player dest = players.remove(world.getRandom().nextInt(players.size()));
            swaps.add(new GamemodeShuffle.SwapEntry(target, dest));
            target = dest;
         }

         swaps.add(new GamemodeShuffle.SwapEntry(target, first));
         swaps.forEach(GamemodeShuffle.SwapEntry::teleport);
      }

      return FiskTagMatch.Result.CONTINUE;
   }

   private static class SwapEntry {
      private final Player target;
      private final double x;
      private final double y;
      private final double z;
      private final float yaw;
      private final float pitch;

      public SwapEntry(Player target, double x, double y, double z, float yaw, float pitch) {
         this.target = target;
         this.x = x;
         this.y = y;
         this.z = z;
         this.yaw = yaw;
         this.pitch = pitch;
      }

      public SwapEntry(Player target, Player dest) {
         this(target, dest.getX(), dest.getY(), dest.getZ(), dest.getYRot(), dest.getXRot());
      }

      public void teleport() {
         ((ServerPlayer)this.target).teleportTo(this.x, this.y, this.z);
         // NOTA (1.21.1): o ambient=true do 1.7 nao tem ctor equivalente no molde do port (3-args)
         this.target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 22, 0));
      }
   }
}
