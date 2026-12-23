package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.gui.HudElementDeathMessages;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.level.entity.LivingEntity;

public class MessageDeathMessage extends AbstractMessage<MessageDeathMessage> {
   private int attackerId;
   private int targetId;
   private FTPlayerData.FTDamageType damageType;
   private FiskTagWeapon weapon;

   public MessageDeathMessage() {
   }

   public MessageDeathMessage(LivingEntity attacker, LivingEntity target, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon) {
      this.attackerId = attacker.getEntityId();
      this.targetId = target.getEntityId();
      this.damageType = damageType;
      this.weapon = weapon;
   }

   public void fromBytes(ByteBuf buf) {
      this.attackerId = buf.readInt();
      this.targetId = buf.readInt();
      this.damageType = FTPlayerData.FTDamageType.values()[buf.readByte() & 0xFF];
      if (this.damageType.isWeapon()) {
         this.weapon = FiskTagWeaponRegistry.get(ByteBufUtils.readUTF8String(buf));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.attackerId);
      buf.writeInt(this.targetId);
      buf.writeByte(this.damageType.ordinal() & 0xFF);
      if (this.damageType.isWeapon()) {
         ByteBufUtils.writeUTF8String(buf, this.weapon.getName());
      }
   }

   @Override
   public void receive() {
      LivingEntity attacker = this.getEntity(LivingEntity.class, this.attackerId);
      LivingEntity target = this.getEntity(LivingEntity.class, this.targetId);
      if (attacker != null && target != null) {
         HudElementDeathMessages.addMessage(attacker, target, this.damageType, this.weapon);
      }
   }
}
