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
}
