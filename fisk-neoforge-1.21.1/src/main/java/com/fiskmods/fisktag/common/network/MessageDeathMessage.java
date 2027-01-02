package com.fiskmods.fisktag.common.network;

import com.fiskmods.fisktag.FTPlayerData;
import com.fiskmods.fisktag.client.gui.HudElementDeathMessages;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.fisktag.common.weapon.FiskTagWeaponRegistry;
import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.LivingEntity;

/** Port fiel de MessageDeathMessage (fisktag 1.7.10): feed de mortes da partida.
 *  NOTA (1.21.1): o HudElementDeathMessages do cliente ainda nao existe no port (HUD fisktag é
 *  lote próprio) — o receive apenas resolve atacante/vítima como no original. */
public class MessageDeathMessage extends AbstractMessage<MessageDeathMessage> {
   private int attackerId;
   private int targetId;
   private FTPlayerData.FTDamageType damageType;
   private FiskTagWeapon weapon;

   public MessageDeathMessage() {
   }

   public MessageDeathMessage(LivingEntity attacker, LivingEntity target, FTPlayerData.FTDamageType damageType, FiskTagWeapon weapon) {
      this.attackerId = attacker.getId();
      this.targetId = target.getId();
      this.damageType = damageType;
      this.weapon = weapon;
   }

   public void fromBytes(ByteBuf buf) {
      this.attackerId = buf.readInt();
      this.targetId = buf.readInt();
      this.damageType = FTPlayerData.FTDamageType.values()[buf.readByte() & 0xFF];
      if (this.damageType.isWeapon()) {
         this.weapon = FiskTagWeaponRegistry.get(SaveHelper.readUTF8String(buf));
      }
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.attackerId);
      buf.writeInt(this.targetId);
      buf.writeByte(this.damageType.ordinal() & 0xFF);
      if (this.damageType.isWeapon()) {
         SaveHelper.writeUTF8String(buf, this.weapon.getName());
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
