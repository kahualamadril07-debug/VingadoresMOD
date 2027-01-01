package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.data.SHPlayerData;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.world.entity.player.Player;

/** Port fiel de MessageUpdateVanity (1.7.10): colecao vanity do jogador (servidor -> dimensao). */
public class MessageUpdateVanity extends AbstractMessage<MessageUpdateVanity> {
   protected Set<HeroIteration> vanityCollection;

   public MessageUpdateVanity() {
   }

   public MessageUpdateVanity(Player player) {
      this.vanityCollection = SHPlayerData.getData(player).vanityCollection;
   }

   public void fromBytes(ByteBuf buf) {
      this.vanityCollection = new HashSet<>();
      int count = buf.readByte() & 255;

      for (int j = 0; j < count; j++) {
         HeroIteration iter = HeroIteration.lookup(SaveHelper.readUTF8String(buf));
         if (iter != null) {
            this.vanityCollection.add(iter);
         }
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.vanityCollection.size());

      for (HeroIteration iter : this.vanityCollection) {
         SaveHelper.writeUTF8String(buf, iter.getName());
      }
   }

   @Override
   public void receive() {
      SHPlayerData.getData(this.getPlayer()).vanityCollection = this.vanityCollection;
   }
}
