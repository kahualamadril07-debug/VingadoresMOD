package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.function.Predicate;
import net.minecraft.entity.player.EntityPlayer;

public class MessageKeyFuncPress extends AbstractMessage<MessageKeyFuncPress> {
   private int id;
   private String key;

   public MessageKeyFuncPress() {
   }

   public MessageKeyFuncPress(EntityPlayer player, String key) {
      this.id = player.func_145782_y();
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
      EntityPlayer sender = this.getSender(this.id);
      if (sender != null) {
         EntityPlayer clientPlayer = this.getPlayer();
         if (this.context.side.isClient()) {
            if (sender != clientPlayer) {
               this.tryListen(sender);
            }
         } else if (this.tryListen(sender)) {
            SHNetworkManager.wrapper.sendToDimension(this, sender.field_71093_bK);
         }
      }
   }

   private boolean tryListen(EntityPlayer player) {
      Hero hero = HeroTracker.get(player);
      Predicate<EntityPlayer> p;
      return hero != null && (p = hero.getKeyBindFuncs().get(this.key)) != null ? p.test(player) : false;
   }
}
