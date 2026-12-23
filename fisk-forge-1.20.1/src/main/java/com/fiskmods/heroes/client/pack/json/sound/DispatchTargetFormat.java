package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.fisktag.common.configuration.FiskTagConfig;
import com.fiskmods.fisktag.common.weapon.FiskTagWeapon;
import com.fiskmods.heroes.common.equipment.Equipment;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.spell.Spell;
import com.fiskmods.heroes.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import java.util.function.Function;

public enum DispatchTargetFormat {
   SUIT(buf -> Hero.getHeroFromName(ByteBufUtils.readUTF8String(buf))),
   MODIFIER(ModifierEntry::fromBytes),
   SPELL(Spell::fromBytes),
   EQUIPMENT(Equipment::fromBytes),
   INTEGRATED(buf -> {
      throw new IllegalArgumentException();
   }),
   WEAPON(FiskTagWeapon::fromBytes),
   FISKTAG(FiskTagConfig::fromBytes);

   private final Function<ByteBuf, IDispatchTarget> func;

   DispatchTargetFormat(Function<ByteBuf, IDispatchTarget> f) {
      this.func = f;
   }

   public IDispatchTarget fromBytes(ByteBuf buf) {
      return this.func.apply(buf);
   }
}
