package com.fiskmods.fisktag.common.game.match;

import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.EliminationMap;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.level.Level;

/** Port fiel de ClientFiskTagMatch (fisktag 1.7.10): espelho cliente da partida (pontos + escudos). */
public class ClientFiskTagMatch extends FiskTagMatch {
   public ClientFiskTagMatch(
      FiskTagSession session, Gamemode gamemode, EliminationMap eliminations, int time, List<ControlPoint> points, List<ShieldBarrier> shields
   ) {
      super(session, gamemode, eliminations, time);
      this.controlPoints.addAll(points);
      this.shields.addAll(shields);
   }

   @Override
   public Tag writeToNBT(CompoundTag nbt) {
      return null;
   }

   @Override
   public FTMap getMap() {
      return null;
   }

   public void init(Level world) {
      this.controlPoints.forEach(ControlPoint::initClient);
      this.shields.forEach(ShieldBarrier::initClient);
   }
}
