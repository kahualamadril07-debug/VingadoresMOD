package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.level.entity.player.Player;

public class MessageUpdateVanity extends AbstractMessage<MessageUpdateVanity> {
   protected Set<HeroIteration> vanityCollection;

   public MessageUpdateVanity() {
   }

   public MessageUpdateVanity(Player player) {
      this.vanityCollection = SHPlayerData.getData(player).vanityCollection;
   }

   public void fromBytes(ByteBuf buf) {
      this.vanityCollection = new HashSet<>();
      int i = buf.readByte() & 255;

      for (int j = 0; j < i; j++) {
         HeroIteration iter = HeroIteration.lookup(ByteBufUtils.readUTF8String(buf));
         if (iter != null) {
            this.vanityCollection.add(iter);
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.vanityCollection.size());

      for (HeroIteration iter : this.vanityCollection) {
         ByteBufUtils.writeUTF8String(buf, iter.getName());
      }
   }

   @Override
   public void receive() {
      SHPlayerData.getData(this.getPlayer()).vanityCollection = this.vanityCollection;
   }
}
