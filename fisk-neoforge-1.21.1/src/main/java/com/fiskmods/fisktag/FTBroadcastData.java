package com.fiskmods.fisktag;

import com.fiskmods.heroes.util.FiskServerUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.player.Player;

/** Port fiel de FTBroadcastData (fisktag 1.7.10): estado fisktag de outro jogador (MessageBroadcastState). */
public class FTBroadcastData {
   private final FTPlayerData.PlayerState state;
   private final int spawnProtection;
   private final int level;

   public FTBroadcastData(Player player) {
      FTPlayerData data = FTPlayerData.getData(player);
      this.state = data.getState();
      this.spawnProtection = data.spawnProtection;
      this.level = data.getExperience().getLevel();
   }

   public FTBroadcastData(ByteBuf buf) {
      this.state = FiskServerUtils.get(FTPlayerData.PlayerState.values(), buf.readUnsignedByte());
      this.spawnProtection = buf.readUnsignedByte();
      this.level = buf.readUnsignedByte();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.state.ordinal());
      buf.writeByte(this.spawnProtection);
      buf.writeByte(this.level);
   }

   public void accept(Player player) {
      FTPlayerData data = FTPlayerData.getData(player);
      data.setState(this.state);
      data.spawnProtection = this.spawnProtection;
      data.getExperience().setLevel(this.level);
   }
}
