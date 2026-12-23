package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.spell.Spell;
import com.fiskmods.heroes.common.spell.SpellSet;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import net.minecraft.entity.player.EntityPlayer;

public class MessageTriggerSpell extends AbstractMessage<MessageTriggerSpell> {
   private int id;
   private int entryId;

   public MessageTriggerSpell() {
   }

   public MessageTriggerSpell(EntityPlayer player, Spell spell) {
      this.id = player.func_145782_y();
      this.entryId = spell.id();
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.entryId = buf.readByte();
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.entryId);
   }

   @Override
   public void receive() {
      EntityPlayer caster = this.getSender(this.id);
      if (caster != null) {
         Hero hero = HeroTracker.get(caster);
         Spell spell = SpellSet.get(caster, hero).get(this.entryId);
         if (spell != null && (this.context.side.isClient() || spell.cooldown == 0) && spell.canTrigger(caster)) {
            if (this.context.side.isServer() || spell.shouldSync(caster)) {
               spell.onTrigger(caster);
               if (spell.spellType.canDuplicatesUse) {
                  for (Object obj : new ArrayList(caster.field_70170_p.field_72996_f)) {
                     if (obj instanceof EntitySpellDuplicate) {
                        EntitySpellDuplicate entity = (EntitySpellDuplicate)obj;
                        if (entity.isOwner(caster) && spell.canTrigger(entity)) {
                           spell.onTrigger(entity);
                        }
                     }
                  }
               }
            }

            spell.triggerCooldown();
            if (this.context.side.isServer()) {
               spell.trigger(caster);
            }
         }
      }
   }
}
