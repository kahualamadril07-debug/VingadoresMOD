package com.fiskmods.fisktag.common.game.mode;

import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.ServerFiskTagMatch;
import com.fiskmods.fisktag.common.game.setup.WinCondition;
import java.util.concurrent.atomic.AtomicInteger;
import com.fiskmods.heroes.common.compat.ChunkPosition;
import net.minecraft.world.level.level.Level;

public class GamemodeController extends Gamemode {
   public GamemodeController(String name, WinCondition winCondition) {
      super(name, winCondition);
   }

   @Override
   public void onStartMatch(ServerFiskTagMatch match, ChunkCoordinates coords, FTMap map) {
      AtomicInteger index = new AtomicInteger();
      map.getObjectives().stream().map(t -> t.makeControlPoint(coords, map.getSchematic(), index.getAndIncrement())).forEach(match.controlPoints::add);
   }

   @Override
   public FiskTagMatch.Result onUpdateMatch(ServerFiskTagMatch match, Level world, int redScore, int blueScore) {
      return match.controlPoints.isEmpty() || redScore < match.controlPoints.size() && blueScore < match.controlPoints.size()
         ? FiskTagMatch.Result.CONTINUE
         : FiskTagMatch.Result.STOP;
   }

   @Override
   public int getCaptureTime(FiskTagConfig config) {
      return config.captureTicks.controller;
   }
}
