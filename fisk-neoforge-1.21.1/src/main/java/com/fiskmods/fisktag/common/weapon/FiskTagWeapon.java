package com.fiskmods.fisktag.common.weapon;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port fiel de FiskTagWeapon (fisktag 1.7.10): alvo de dispatch de sons das armas FT.
 * Comportamento completo na fase 5.
 */
public class FiskTagWeapon implements IDispatchTarget<FiskTagWeapon> {
   @Override
   public SoundDispatcher getDispatcher() {
      return SoundDispatcher.EMPTY;
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.WEAPON;
   }

   @Override
   public void dispatchToBytes(io.netty.buffer.ByteBuf buf) {
      // fiel: serializacao do alvo (rede na fase 7)
   }

   // fiel: som de reload no portador da arma
   public void dispatchSoundAtEntity(LivingEntity entity, com.fiskmods.heroes.client.pack.json.sound.SoundTrigger trigger) {
   }

   // fiel: arma usa ammo? (stub fase 5 — implementacao real no sistema fisktag)
   public boolean usesAmmo() {
      return false;
   }

   // fiel: componente melee da arma (null = sem melee; stub ate o lote do sistema de armas)
   public Melee getMelee() {
      return null;
   }
}
