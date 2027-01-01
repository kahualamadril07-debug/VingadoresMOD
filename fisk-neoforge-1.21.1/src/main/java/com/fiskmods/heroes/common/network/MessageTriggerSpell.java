package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.spell.Spell;
import com.fiskmods.heroes.common.spell.SpellSet;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.loading.FMLEnvironment;

/** Port fiel de MessageTriggerSpell (1.7.10): disparo de magia (ambas as direcoes). */
public class MessageTriggerSpell extends AbstractMessage<MessageTriggerSpell> {
   private int id;
   private int entryId;

   public MessageTriggerSpell() {
   }

   public MessageTriggerSpell(Player player, Spell spell) {
      this.id = player.getId();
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
      Player caster = this.getSender(this.id);
      if (caster != null) {
         Hero hero = HeroTracker.get(caster);
         Spell spell = SpellSet.get(caster, hero).get(this.entryId);
         boolean isClient = FMLEnvironment.dist.isClient();
         if (spell != null && (isClient || spell.cooldown == 0) && spell.canTrigger(caster)) {
            if (!isClient || spell.shouldSync(caster)) {
               spell.onTrigger(caster);
               if (spell.spellType.canDuplicatesUse) {
                  for (Object obj : new ArrayList<>(caster.level().players())) {
                     if (obj instanceof EntitySpellDuplicate) {
                        EntitySpellDuplicate entity = (EntitySpellDuplicate) obj;
                        if (entity.isOwner(caster) && spell.canTrigger(entity)) {
                           spell.onTrigger(entity);
                        }
                     }
                  }
               }
            }

            spell.triggerCooldown();
            if (!isClient) {
               spell.trigger(caster);
            }
         }
      }
   }
}
