package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.heroes.common.network.AbstractMessage;
import io.netty.buffer.ByteBuf;

/** Port fiel de MessageSyncHealth (fisktag 1.7.10): saúde/armadura fisktag do jogador local. */
public class MessageSyncHealth extends AbstractMessage<MessageSyncHealth> {
   private int maxHealth;
   private int health;
   private int maxArmor;
   private int armor;

   public MessageSyncHealth() {
   }

   public MessageSyncHealth(int maxHealth, int health, int maxArmor, int armor) {
      this.maxHealth = maxHealth;
      this.health = health;
      this.maxArmor = maxArmor;
      this.armor = armor;
   }

   public void fromBytes(ByteBuf buf) {
      this.maxHealth = buf.readByte() & 255;
      this.health = buf.readByte() & 255;
      this.maxArmor = buf.readByte();
      this.armor = buf.readByte();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeByte(this.maxHealth);
      buf.writeByte(this.health);
      buf.writeByte(this.maxArmor);
      buf.writeByte(this.armor);
   }

   @Override
   public void receive() {
      FTPlayerData.getData(this.getPlayer()).updateHealth(this.maxHealth, this.health, this.maxArmor, this.armor);
   }
}
