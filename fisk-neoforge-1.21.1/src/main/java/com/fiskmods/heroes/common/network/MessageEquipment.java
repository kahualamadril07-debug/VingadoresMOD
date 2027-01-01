package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import io.netty.buffer.ByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Port fiel de MessageEquipment (1.7.10): troca equipar/desequipar arma do core (cliente -> servidor). */
public class MessageEquipment extends AbstractMessage<MessageEquipment> {
   private int id;
   private int index;

   public MessageEquipment() {
   }

   public MessageEquipment(Entity entity, int index) {
      this.id = entity.getId();
      this.index = index;
   }

   public void fromBytes(ByteBuf buf) {
      this.id = buf.readInt();
      this.index = buf.readByte() & 255;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.id);
      buf.writeByte(this.index);
   }

   @Override
   public void receive() {
      LivingEntity entity = this.getEntity(LivingEntity.class, this.id);
      Hero hero;
      ItemStack core;
      ItemStack[] weapons;
      if (entity != null
         && (hero = HeroTracker.get(entity)) != null
         && !hero.getWeaponStacks().isEmpty()
         && (core = HeroTracker.getHeroCore(entity, hero)) != null
         && (weapons = ItemHeroArmor.getWeapons(core)) != null
         && this.index >= 0
         && this.index < weapons.length) {
         ItemStack weapon = weapons[this.index];
         ItemStack held = entity.getMainHandItem().isEmpty() ? null : entity.getMainHandItem();
         if (weapon != null && held == null) {
            weapons[this.index] = null;
            ItemHeroArmor.setWeapons(core, weapons);
            entity.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon.copy());
            hero.dispatchSoundAtEntity(entity, SoundTrigger.WEAPON_EQUIP);
         } else if (weapon == null && held != null && hero.getWeaponStacks().isValid(this.index, held)) {
            weapons[this.index] = held;
            ItemHeroArmor.setWeapons(core, weapons);
            hero.dispatchSoundAtEntity(entity, SoundTrigger.WEAPON_UNEQUIP);
            entity.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, ItemStack.EMPTY);
         } else if (weapon != null && held != null) {
            int i = hero.getWeaponStacks().indexOf(held);
            if (i > -1 && (weapons[i] == null || i == this.index)) {
               weapons[i] = held;
               if (i != this.index) {
                  weapons[this.index] = null;
               }

               ItemHeroArmor.setWeapons(core, weapons);
               hero.dispatchSoundAtEntity(entity, SoundTrigger.WEAPON_UNEQUIP);
               entity.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, weapon);
               hero.dispatchSoundAtEntity(entity, SoundTrigger.WEAPON_EQUIP);
            }
         }
      }
   }
}
