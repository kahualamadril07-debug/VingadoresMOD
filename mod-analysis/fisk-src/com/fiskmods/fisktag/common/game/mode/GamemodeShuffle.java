package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.ScoreTeam;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import com.fiskmods.fisktag.common.network.FTNetworkManager;
import com.fiskmods.fisktag.common.network.MessageShuffleAlert;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.World;

public class GamemodeShuffle extends Gamemode {
   public GamemodeShuffle(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public FiskTagMatch.Result onUpdateMatch(ServerFiskTagMatch match, World world, int redScore, int blueScore) {
      if (world.field_73010_i.size() < 2) {
         return FiskTagMatch.Result.CONTINUE;
      }

      int time = match.getTimeRemaining() % 600;
      if (time == 60) {
         FTNetworkManager.wrapper.sendToDimension(new MessageShuffleAlert(), world.field_73011_w.field_76574_g);
      }

      if (time == 0) {
         List<GamemodeShuffle.SwapEntry> swaps = new ArrayList<>();
         List<EntityPlayer> players = new ArrayList<>(world.field_73010_i);
         players.removeIf(t -> ScoreTeam.get(t) == null);
         EntityPlayer target = players.remove(0);
         EntityPlayer first = target;

         while (!players.isEmpty()) {
            EntityPlayer dest = players.remove(world.field_73012_v.nextInt(players.size()));
            swaps.add(new GamemodeShuffle.SwapEntry(target, dest));
            target = dest;
         }

         swaps.add(new GamemodeShuffle.SwapEntry(target, first));
         swaps.forEach(GamemodeShuffle.SwapEntry::teleport);
      }

      return FiskTagMatch.Result.CONTINUE;
   }

   private static class SwapEntry {
      private final EntityPlayer target;
      private final double x;
      private final double y;
      private final double z;
      private final float yaw;
      private final float pitch;

      public SwapEntry(EntityPlayer target, double x, double y, double z, float yaw, float pitch) {
         this.target = target;
         this.x = x;
         this.y = y;
         this.z = z;
         this.yaw = yaw;
         this.pitch = pitch;
      }

      public SwapEntry(EntityPlayer target, EntityPlayer dest) {
         this(target, dest.field_70165_t, dest.field_70163_u, dest.field_70161_v, dest.field_70177_z, dest.field_70125_A);
      }

      public void teleport() {
         ((EntityPlayerMP)this.target).field_71135_a.func_147364_a(this.x, this.y, this.z, this.yaw, this.pitch);
         this.target.func_70690_d(new PotionEffect(Potion.field_76440_q.field_76415_H, 22, 0, true));
      }
   }
}
