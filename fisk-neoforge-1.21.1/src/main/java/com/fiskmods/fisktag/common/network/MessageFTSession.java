package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTMapData;
import com.fiskmods.fisktag.common.game.ControlPoint;
import com.fiskmods.fisktag.common.game.EliminationMap;
import com.fiskmods.fisktag.common.game.ShieldBarrier;
import com.fiskmods.fisktag.common.game.match.ClientFiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagMatch;
import com.fiskmods.fisktag.common.game.match.FiskTagSession;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.level.Level;

/** Port fiel de MessageFTSession (fisktag 1.7.10): Enable / SyncGame / StopGame da sessão de partida. */
public class MessageFTSession {
   public MessageFTSession() {
   }

   public static class Enable extends AbstractMessage<MessageFTSession.Enable> {
      private boolean enabled;

      public Enable() {
      }

      public Enable(boolean enabled) {
         this.enabled = enabled;
      }

      public void fromBytes(ByteBuf buf) {
         this.enabled = buf.readBoolean();
      }

      public void toBytes(ByteBuf buf) {
         buf.writeBoolean(this.enabled);
      }

      @Override
      public void receive() {
         FTMapData.get(this.getWorld()).setEnabled(this.enabled);
      }
   }

   public static class StopGame extends AbstractMessage<MessageFTSession.StopGame> {
      public StopGame() {
      }

      public void fromBytes(ByteBuf buf) {
      }

      public void toBytes(ByteBuf buf) {
      }

      @Override
      public void receive() {
         FTMapData data = FTMapData.get(this.getWorld());
         if (data.getSession() != null) {
            data.getSession().setMatchInfo(null);
         }
      }
   }

   public static class SyncGame extends AbstractMessage<MessageFTSession.SyncGame> {
      private Gamemode gamemode;
      private EliminationMap eliminations;
      private int time;
      private List<ControlPoint> points;
      private List<ShieldBarrier> shields;

      public SyncGame() {
      }

      public SyncGame(Gamemode gamemode, EliminationMap eliminations, int time, List<ControlPoint> points, List<ShieldBarrier> shields) {
         this.gamemode = gamemode;
         this.eliminations = eliminations;
         this.time = time;
         this.points = points;
         this.shields = shields;
      }

      public void fromBytes(ByteBuf buf) {
         this.gamemode = Gamemode.get(buf.readByte());
         this.time = buf.readInt();
         this.eliminations = new EliminationMap(buf);
         this.points = new ArrayList<>();
         int i = buf.readByte() & 255;

         for (int j = 0; j < i; j++) {
            this.points.add(new ControlPoint(buf));
         }

         this.shields = new ArrayList<>();
         i = buf.readByte() & 255;

         for (int j = 0; j < i; j++) {
            this.shields.add(new ShieldBarrier(buf));
         }
      }

      public void toBytes(ByteBuf buf) {
         buf.writeByte(this.gamemode.id);
         buf.writeInt(this.time);
         this.eliminations.toBytes(buf);
         buf.writeByte(this.points.size());
         this.points.forEach(t -> t.toBytes(buf));
         buf.writeByte(this.shields.size());
         this.shields.forEach(t -> t.toBytes(buf));
      }

      @Override
      public void receive() {
         Level world = this.getWorld();
         FTMapData data = FTMapData.get(world);
         FiskTagSession session = data.getSession();
         if (session == null) {
            data.setSession(session = FiskTagSession.empty());
         }

         ClientFiskTagMatch newMatch = new ClientFiskTagMatch(session, this.gamemode, this.eliminations, this.time, this.points, this.shields);
         FiskTagMatch prevMatch = session.getMatch();
         if (prevMatch != null) {
            newMatch.updateInfo(this.time, prevMatch.getRedScore(), prevMatch.getBlueScore());
            newMatch.controlPoints.clear();
            newMatch.controlPoints.addAll(prevMatch.controlPoints);
            newMatch.shields.clear();
            newMatch.shields.addAll(prevMatch.shields);
         } else {
            newMatch.init(world);
         }

         session.setMatchInfo(newMatch);
      }
   }
}
