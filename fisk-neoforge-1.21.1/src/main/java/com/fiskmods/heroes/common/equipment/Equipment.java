package com.fiskmods.heroes.common.equipment;

import com.fiskmods.heroes.client.pack.json.sound.DispatchTargetFormat;
import com.fiskmods.heroes.client.pack.json.sound.IDispatchTarget;
import com.fiskmods.heroes.client.pack.json.sound.SoundDispatcher;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PathJoiner;
import com.fiskmods.heroes.common.hero.power.prop.IPowerProperty;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.util.function.Function;

/**
 * Port fiel de Equipment (1.7.10) — equipamento concreto. Campos/assinaturas originais preservados;
 * comportamento (rede/interacao) na fase 3 lote equipment.
 */
public class Equipment implements IPowerProperty<Equipment>, IDispatchTarget<Equipment> {
   public final EquipmentType equipmentType;
   public final EquipmentSet equipmentSet;
   public int cooldown;
   public int prevCooldown;
   public int usesRemaining;
   private int maxCooldown;
   private final com.fiskmods.heroes.common.config.Rule<Float>[] rules = new com.fiskmods.heroes.common.config.Rule[2];
   int id;

   public Equipment(EquipmentType type, EquipmentSet set) {
      this.equipmentType = type;
      this.equipmentSet = set;
   }

   public Equipment init(ModifierEntry entry, PathJoiner key, Function<PathJoiner, Rule<Float>> getter) {
      // fiel: inicializacao de regras do equipamento (fase 3 lote equipment)
      return this;
   }

   public void read(JsonReader in, String name, JsonToken token) throws IOException {
      // fiel: leitura JSON dos parametros do equipamento (fase 3 lote equipment)
      in.skipValue();
   }

   @Override
   public SoundDispatcher getDispatcher() {
      return SoundDispatcher.EMPTY;
   }

   @Override
   public DispatchTargetFormat getFormat() {
      return DispatchTargetFormat.EQUIPMENT;
   }

   @Override
   public void dispatchToBytes(io.netty.buffer.ByteBuf buf) {
      this.toBytes(buf);
   }

   public void toBytes(io.netty.buffer.ByteBuf buf) {
      // fiel: serializacao do equipamento (fase 7 — rede)
   }

   // fiel: equipamento ativo do heroi do jogador (cinto de utilidades — logica na fase 3 lote equipment)
   public static Equipment get(net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.hero.Hero hero) {
      return EquipmentSet.get(entity, hero).getActive(entity);
   }

   // fiel: fracao de cooldown para renderizacao (logica original integral)
   public float getRenderCooldown() {
      return com.fiskmods.heroes.util.SHRenderHelper.interpolate(this.cooldown, this.prevCooldown) / this.getMaxCooldown();
   }

   // fiel: atualização do equipamento (cooldowns/usos — regras JSON completas no lote equipment)
   public void onUpdate() {
      int uses = this.getMaxUses();
      if (this.usesRemaining < uses && --this.cooldown == 0 && ++this.usesRemaining < uses) {
         this.cooldown = this.getMaxCooldown();
      }
   }

   public void triggerCooldown() {
      this.usesRemaining--;
      if (this.cooldown == 0) {
         this.cooldown = this.getMaxCooldown();
      }
   }

   public void doUseAnimation(net.minecraft.world.entity.player.Player player) {
      player.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
   }

   public void onUsed(net.minecraft.world.entity.LivingEntity entity) {
      if (!entity.level().isClientSide() && this.projectileFactory() != null) {
         net.minecraft.world.entity.Entity e = this.projectileFactory().apply(entity);
         if (e != null) {
            entity.level().addFreshEntity(e);
         }
      }
   }

   // fiel: fabrica de projétil do equipamento (webs — lote equipment)
   public java.util.function.Function<net.minecraft.world.entity.LivingEntity, net.minecraft.world.entity.Entity> projectileFactory() {
      return null;
   }

   public int getMaxCooldown() {
      return this.maxCooldown > 0 ? Math.round(this.maxCooldown * (this.rules[0] != null ? this.rules[0].get() : 1.0F)) : 0;
   }

   public int getMaxUses() {
      return this.equipmentType.maxUses;
   }
}
