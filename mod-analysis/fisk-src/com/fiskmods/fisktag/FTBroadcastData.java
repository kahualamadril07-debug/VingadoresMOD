package com.fiskmods.fisktag;

import com.fiskmods.heroes.util.FiskServerUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;

public class FTBroadcastData {
   private final FTPlayerData.PlayerState state;
   private final int spawnProtection;
   private final int level;

   public FTBroadcastData(EntityPlayer player) {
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

   public void accept(EntityPlayer player) {
      FTPlayerData data = FTPlayerData.getData(player);
      data.setState(this.state);
      data.spawnProtection = this.spawnProtection;
      data.getExperience().setLevel(this.level);
   }
}
