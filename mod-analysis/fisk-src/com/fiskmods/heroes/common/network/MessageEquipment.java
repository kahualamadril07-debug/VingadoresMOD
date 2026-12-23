package com.fiskmods.heroes.common.network;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.ItemHeroArmor;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class MessageEquipment extends AbstractMessage<MessageEquipment> {
   private int id;
   private int index;

   public MessageEquipment() {
   }

   public MessageEquipment(Entity entity, int index) {
      this.id = entity.func_145782_y();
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
      EntityLivingBase entity = this.getEntity(EntityLivingBase.class, this.id);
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
         ItemStack held = entity.func_70694_bm();
         if (weapon != null && held == null) {
            weapons[this.index] = null;
            ItemHeroArmor.setWeapons(core, weapons);
            entity.func_70062_b(0, weapon.func_77946_l());
            hero.dispatchSoundAtEntity(entity, SoundTrigger.WEAPON_EQUIP);
         } else if (weapon == null && held != null && hero.getWeaponStacks().isValid(this.index, held)) {
            weapons[this.index] = held;
            ItemHeroArmor.setWeapons(core, weapons);
            hero.dispatchSoundAtEntity(entity, SoundTrigger.WEAPON_UNEQUIP);
            entity.func_70062_b(0, null);
         } else if (weapon != null && held != null) {
            int i = hero.getWeaponStacks().indexOf(held);
            if (i > -1 && (weapons[i] == null || i == this.index)) {
               weapons[i] = held;
               if (i != this.index) {
                  weapons[this.index] = null;
               }

               ItemHeroArmor.setWeapons(core, weapons);
               hero.dispatchSoundAtEntity(entity, SoundTrigger.WEAPON_UNEQUIP);
               entity.func_70062_b(0, weapon);
               hero.dispatchSoundAtEntity(entity, SoundTrigger.WEAPON_EQUIP);
            }
         }
      }
   }
}
