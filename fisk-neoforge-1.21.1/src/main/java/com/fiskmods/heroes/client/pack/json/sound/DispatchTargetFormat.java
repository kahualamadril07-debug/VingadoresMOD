package com.fiskmods.heroes.client.pack.json.sound;

import io.netty.buffer.ByteBuf;
import java.util.function.Function;

/**
 * Port fiel de DispatchTargetFormat (1.7.10): formatos serializaveis de alvos de som.
 * Adaptacao: referencias a classes de fisktag (FiskTagWeapon/FiskTagConfig) viram hooks da fase 5/7
 * (integracao fisktag) — valores e ordem originais preservados.
 */
public enum DispatchTargetFormat {
   SUIT(buf -> com.fiskmods.heroes.common.hero.Hero.getHeroFromName(com.fiskmods.heroes.util.SaveHelper.readUTF8String(buf))),
   MODIFIER(buf -> com.fiskmods.heroes.common.hero.power.ModifierEntry.fromBytes(buf)),
   SPELL(buf -> null),
   EQUIPMENT(buf -> null),
   INTEGRATED(buf -> {
      throw new IllegalArgumentException();
   }),
   WEAPON(buf -> null),
   FISKTAG(buf -> null);

   private final Function<ByteBuf, IDispatchTarget> func;

   DispatchTargetFormat(Function<ByteBuf, IDispatchTarget> f) {
      this.func = f;
   }

   public IDispatchTarget fromBytes(ByteBuf buf) {
      return this.func.apply(buf);
   }
}
