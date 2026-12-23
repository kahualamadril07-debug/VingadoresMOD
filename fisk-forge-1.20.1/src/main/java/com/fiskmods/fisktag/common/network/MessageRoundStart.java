package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.client.gui.HudElementRoundAnnouncement;
import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.game.FTMap;
import com.fiskmods.fisktag.common.game.mode.Gamemode;
import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;

public class MessageRoundStart extends AbstractMessage<MessageRoundStart> {
   private String mapName;
   private String authorName;
   private Gamemode gamemode;

   public MessageRoundStart() {
   }

   public MessageRoundStart(FTMap map, Gamemode gamemode) {
      this.mapName = map.getName();
      this.authorName = map.getAuthor();
      this.gamemode = gamemode;
   }

   public void fromBytes(ByteBuf buf) {
      this.mapName = ByteBufUtils.readUTF8String(buf);
      this.authorName = ByteBufUtils.readUTF8String(buf);
      this.gamemode = Gamemode.get(buf.readByte());
   }

   public void toBytes(ByteBuf buf) {
      ByteBufUtils.writeUTF8String(buf, this.mapName);
      ByteBufUtils.writeUTF8String(buf, this.authorName);
      buf.writeByte(this.gamemode.id);
   }

   @Override
   public void receive() {
      HudElementRoundAnnouncement.startAnnouncement(this.mapName, this.authorName, this.gamemode);
      FiskTagConfig.dispatchSound(this.getPlayer(), SoundTrigger.MATCH_START);
   }
}
