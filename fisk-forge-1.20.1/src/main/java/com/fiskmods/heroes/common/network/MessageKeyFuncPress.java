package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.function.Predicate;
import net.minecraft.world.level.entity.player.Player;

public class MessageKeyFuncPress extends AbstractMessage<MessageKeyFuncPress> {
   private int id;
   private String key;

   public MessageKeyFuncPress() {
   }

   public MessageKeyFuncPress(Player player, String key) {
      this.id = player.getEntityId();
      this.key = key;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.key = ByteBufUtils.readUTF8String(buf);
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      ByteBufUtils.writeUTF8String(buf, this.key);
   }

   @Override
   public void receive() {
      Player sender = this.getSender(this.id);
      if (sender != null) {
         Player clientPlayer = this.getPlayer();
         if (this.context.side.isClient()) {
            if (sender != clientPlayer) {
               this.tryListen(sender);
            }
         } else if (this.tryListen(sender)) {
            SHNetworkManager.wrapper.sendToDimension(this, sender.dimension);
         }
      }
   }

   private boolean tryListen(Player player) {
      Hero hero = HeroTracker.get(player);
      Predicate<Player> p;
      return hero != null && (p = hero.getKeyBindFuncs().get(this.key)) != null ? p.test(player) : false;
   }
}
