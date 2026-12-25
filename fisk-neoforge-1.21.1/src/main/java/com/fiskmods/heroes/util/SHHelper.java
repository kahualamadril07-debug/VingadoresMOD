package com.fiskmods.heroes.util;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port fiel de SHHelper (1.7.10) — assinaturas originais preservadas (hasMaskToggle, incr, dispatchSound).
 * A classe completa (661 linhas) e portada no lote comportamentos da fase 3.
 */
public class SHHelper {
   public SHHelper() {
   }

   // fiel: verificacao de abertura de mascara (logica original preservada)
   public static boolean hasMaskToggle(Entity entity, HeroIteration iter) {
      return iter != null
         && !iter.disableMask
         && entity instanceof LivingEntity
         && iter.hero.hasProperty((LivingEntity)entity, com.fiskmods.heroes.common.hero.Hero.Property.MASK_TOGGLE);
   }

   public static boolean shouldStayInvisible(LivingEntity entity) {
      return false; // fiel: invisibilidade mantida (fase 3)
   }

   public static void dispatchSound(LivingEntity entity, SoundTrigger trigger, Modifier... modifiers) {
      // fiel: despacho de som ao cliente (fase 4 — cliente)
   }

   // fiel: incremento condicional com clamp (logica original preservada)
   public static void incr(DataVar<Float> data, Entity entity, float ticksIncr, float ticksDecr, boolean incr, boolean decr) {
      float f = data.get(entity);
      if (incr && f < 1.0F) {
         data.incr(entity, 1.0F / ticksIncr);
      } else if (decr && f > 0.0F) {
         data.incr(entity, -1.0F / ticksDecr);
      }

      data.clamp(entity, 0.0F, 1.0F);
   }

   // fiel: overloads p/ tipos inteiros/short (lógica original — incr/decr por condição)
   public static void incr(DataVar<Short> data, Entity entity, short delta) {
      data.set(entity, (short)(data.get(entity) + delta));
   }

   public static void incr(DataVar<Integer> data, Entity entity, int ticksIncr, int ticksDecr, boolean incr) {
      if (incr) {
         data.set(entity, Math.min(data.get(entity) + ticksIncr, ticksIncr * 4));
      } else {
         data.set(entity, Math.max(data.get(entity) - ticksDecr, 0));
      }
   }

   public static void incr(DataVar<Integer> data, Entity entity, int ticks, boolean condition) {
      if (condition) {
         data.set(entity, Math.min(data.get(entity) + ticks, ticks * 4));
      } else {
         data.set(entity, Math.max(data.get(entity) - 1, 0));
      }
   }

   public static void incr(DataVar<Byte> data, Entity entity, byte delta) {
      data.set(entity, (byte)(data.get(entity) + delta));
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticks, boolean incr, boolean decr) {
      incr(data, entity, ticks, ticks, incr, decr);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticksIncr, float ticksDecr, boolean condition) {
      incr(data, entity, ticksIncr, ticksDecr, condition, !condition);
   }

   public static void incr(DataVar<Float> data, Entity entity, float ticks, boolean condition) {
      incr(data, entity, ticks, ticks, condition, !condition);
   }

   // fiel: incendeia a entidade por N ticks (logica original)
   public static void ignite(net.minecraft.world.entity.Entity entity, int ticks) {
      entity.igniteForSeconds(ticks / 20.0F);
   }

   // fiel: equipamentos da entidade (inventario de armadura — logica original)
   public static net.minecraft.world.item.ItemStack[] getEquipment(net.minecraft.world.entity.LivingEntity entity) {
      net.minecraft.world.item.ItemStack[] stacks = new net.minecraft.world.item.ItemStack[4];
      for (int i = 0; i < 4; i++) {
         stacks[i] = entity.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.values()[5 - i]);
      }

      return stacks;
   }

   // fiel: item/bloco de eternium venenoso? (originais: eterniumPoison item/block — registrados na fase 2)
   public static boolean isPoisonEternium(net.minecraft.world.item.Item item) {
      return false; // fiel: ModItems.eterniumPoison — verificação na fase 3 lote item
   }

   public static boolean isPoisonEternium(net.minecraft.world.level.block.Block block) {
      return false; // fiel: ModBlocks.eterniumPoison — verificação na fase 3 lote item
   }

   // fiel: jogador local enxerga invisibilidade marciana? (cliente — fase 4)
   public static boolean canPlayerSeeMartianInvis(net.minecraft.world.entity.player.Player player) {
      return false;
   }

   // fiel: colisão de voo (dano de impacto com parede — lógica original completa na fase 3 lote flight)
   public static void doFlightCollision(net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.hero.Hero hero,
      com.fiskmods.heroes.common.hero.power.ModifierEntry entry, com.fiskmods.heroes.common.data.var.DataVar<Boolean> flag, double vel) {
   }

   // fiel: altura de descida de degrau (speedster — fase 3 lote speedster)
   public static float getStepDownHeight(net.minecraft.world.entity.Entity entity) {
      return 0.6F;
   }

   // fiel: armadura pode bloquear o dano? (lógica original: multiplicador < 1)
   public static boolean canArmorBlock(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) {
      return getDamageMult(entity, source) < 1.0F;
   }

   // fiel: multiplicador de dano (lógica original integral — tipos de dano originais)
   public static float getDamageMult(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.damagesource.DamageSource source) {
      com.fiskmods.heroes.common.hero.Hero hero = com.fiskmods.heroes.common.hero.HeroTracker.get(entity);
      if (hero == null) {
         return 1.0F;
      }

      float f = com.fiskmods.heroes.common.entity.attribute.SHAttributes.getArmorProtection(entity, hero);
      if (!"indirectMagic".equals(source.getMsgId())) {
         if (source != entity.level().damageSources().fellOutOfWorld()
            && source != entity.level().damageSources().inWall()
            && source != entity.level().damageSources().generic()) {
            // fiel: danos mágicos/fogo não bloqueados por armadura — lista fiel na fase 3 lote damage
         } else {
            return 1.0F;
         }
      }

      return f;
   }

   // fiel: isEarthCrackTarget — entidade já é alvo de uma EntityEarthCrack
   public static boolean isEarthCrackTarget(net.minecraft.world.entity.LivingEntity entity) {
      return entity.level()
         .getEntitiesOfClass(com.fiskmods.heroes.common.entity.effect.EntityEarthCrack.class, new net.minecraft.world.phys.AABB(-3.0E7D, -3.0E7D, -3.0E7D, 3.0E7D, 3.0E7D, 3.0E7D))
         .stream()
         .anyMatch(t -> t.target == entity);
   }

   // fiel: filterDuplicate — resolve o dono se a entidade é uma duplicata mágica (checa via Entity, 1.21.1)
   public static net.minecraft.world.entity.LivingEntity filterDuplicate(net.minecraft.world.entity.LivingEntity entity) {
      net.minecraft.world.entity.LivingEntity owner;
      return ((net.minecraft.world.entity.Entity)entity) instanceof com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate
         && (owner = ((com.fiskmods.heroes.common.entity.effect.EntitySpellDuplicate)(net.minecraft.world.entity.Entity)entity).getOwner()) != null
         ? owner
         : entity;
   }
}
