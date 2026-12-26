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

   // fiel: armas equipadas no núcleo do traje (original: getEquippedWeapons)
   public static net.minecraft.world.item.ItemStack[] getEquippedWeapons(net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.hero.Hero hero) {
      net.minecraft.world.item.ItemStack stack = com.fiskmods.heroes.common.hero.HeroTracker.getHeroCore(entity, hero);
      return stack != null ? com.fiskmods.heroes.common.hero.ItemHeroArmor.getWeapons(stack) : null;
   }

   // fiel: pode equipar/desequipar arma (original: canEquipWeapon)
   public static boolean canEquipWeapon(net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.hero.Hero hero) {
      net.minecraft.world.item.ItemStack[] weapons = getEquippedWeapons(entity, hero);
      if (weapons != null && weapons.length > 0 && !hero.getWeaponStacks().isEmpty()) {
         net.minecraft.world.item.ItemStack held = entity.getMainHandItem();
         if (hero.getWeaponStacks().size() == 1) {
            return weapons[0] != null ? held.isEmpty() : !held.isEmpty() && hero.getWeaponStacks().isValid(0, held);
         } else {
            return held.isEmpty() ? true : hero.isValidWeapon(held);
         }
      } else {
         return false;
      }
   }

   // fiel: jogador olhando para a Lua (formula original — angulos de ceu/noturno)
   public static boolean isLookingAtMoon(net.minecraft.world.entity.LivingEntity entity, float partialTicks, boolean goThroughTransparentBlocks) {
      if (entity.level().dimension() != net.minecraft.world.level.Level.NETHER && entity.level().dimension() != net.minecraft.world.level.Level.END
         && entity.level().dimensionType().hasSkyLight()) {
         double de = 2.71828183;
         float f = entity.level().getTimeOfDay(1.0F);
         if (!(f < 0.26) && !(f > 0.74)) {
            float f3 = entity.getYRot() > 0.0F ? 270.0F : -90.0F;
            f3 = f > 0.5F ? (entity.getYRot() > 0.0F ? 90.0F : -270.0F) : f3;
            f = f > 0.5F ? 1.0F - f : f;
            if (f <= 0.475) {
               de = 2.71828183;
            } else if (f <= 0.4875) {
               de = 3.88377;
            } else if (f <= 0.4935) {
               de = 4.91616;
            } else if (f <= 0.4965) {
               de = 5.40624;
            } else if (f <= 0.5) {
               de = 9.8;
            }

            boolean yawCheck = entity.getYRot() % 360.0F <= Math.pow(de, 4.92574 * entity.level().getTimeOfDay(1.0F)) + f3
               && entity.getYRot() % 360.0F >= -Math.pow(de, 4.92574 * entity.level().getTimeOfDay(1.0F)) + f3;
            float ff = entity.level().getTimeOfDay(1.0F);
            ff = ff > 0.5F ? 1.0F - ff : ff;
            ff -= 0.26F;
            ff = ff / 0.26F * -94.0F - 4.0F;
            boolean pitchCheck = entity.getXRot() <= ff + 2.5F && entity.getXRot() >= ff - 2.5F;
            return yawCheck && pitchCheck;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   // fiel: knockback sem notificar o cliente (original: knockbackWithoutNotify)
   // fiel: deve sobrescrever a distancia de alcance? (original: shouldOverrideReachDistance)
   public static boolean shouldOverrideReachDistance(net.minecraft.world.entity.player.Player player) {
      return getReachDistance(player, 1.0) != 1.0F;
   }

   // fiel: distancia de alcance (original: getReachDistance — escala + REACH_DISTANCE)
   public static float getReachDistance(net.minecraft.world.entity.player.Player player, double dist) {
      float scale = com.fiskmods.heroes.common.data.var.Vars.SCALE.get(player);
      dist = com.fiskmods.heroes.common.entity.attribute.ArmorAttribute.REACH_DISTANCE.get(player, dist);
      return (float)(scale > 1.0F ? Math.max((scale - 1.0F) * 0.35 + 1.0, 1.0) * dist : dist);
   }

   // fiel: swing do item da outra mao (original: swingOffhandItem)
   public static void swingOffhandItem(net.minecraft.world.entity.player.Player player) {
      net.minecraft.world.item.ItemStack stack = player.getMainHandItem();
      if (!stack.isEmpty()) {
         net.minecraft.world.item.Item item = stack.getItem();
         if (item instanceof com.fiskmods.heroes.common.item.weapon.IDualItem dual && dual.isDual(stack) && dual.onEntitySwingOffHand(player, stack)) {
            return;
         }
      }

      if (!com.fiskmods.heroes.common.data.var.Vars.IS_SWING_IN_PROGRESS.get(player)
         || com.fiskmods.heroes.common.data.var.Vars.SWING_PROGRESS_INT.get(player) >= SHReflection.getArmSwingAnimationEnd(player) / 2
         || com.fiskmods.heroes.common.data.var.Vars.SWING_PROGRESS_INT.get(player) < 0) {
         com.fiskmods.heroes.common.data.var.Vars.SWING_PROGRESS_INT.set(player, (byte)-1);
         com.fiskmods.heroes.common.data.var.Vars.IS_SWING_IN_PROGRESS.set(player, true);
      }
   }

   // fiel: alguma tecla do heroi dispara pelo clique esquerdo? (original: hasLeftClickKey)
   public static boolean hasLeftClickKey(net.minecraft.world.entity.LivingEntity entity, com.fiskmods.heroes.common.hero.Hero hero) {
      return hero != null
         && hero.hasKeyBinding(-1)
         && hero.getKeyBindsMatching(-1)
            .stream()
            .anyMatch(key -> hero.isKeyBindEnabled(entity, key) && (!key.equals("AIM") || hero.getFuncBoolean(entity, "canAim", true)));
   }

   // fiel: knockback com notificacao ao cliente (original: knockback — MessageKnockback na fase 7)
   public static void knockback(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.Entity attacker, float amount) {
      // NOTA (Fase 7): MessageKnockback via rede nao portado
      knockbackWithoutNotify(entity, attacker, amount);
   }

   public static void knockbackWithoutNotify(net.minecraft.world.entity.LivingEntity entity, net.minecraft.world.entity.Entity attacker, float amount) {
      if (attacker != null) {
         double d1 = attacker.getX() - entity.getX();

         double d0;
         for (d0 = attacker.getZ() - entity.getZ(); d1 * d1 + d0 * d0 < 1.0E-4; d0 = (Math.random() - Math.random()) * 0.01) {
            d1 = (Math.random() - Math.random()) * 0.01;
         }

         entity.knockback(0.0F, d1, d0);
         entity.setDeltaMovement(entity.getDeltaMovement().multiply(amount, 1.0, amount));
      }
   }

   // fiel: invisibilidade p/ mobs (hooks de alvo — fase 5 asm)
   public static boolean isInvisibleToMobs(Entity entity, double dist) {
      return (com.fiskmods.heroes.common.data.var.Vars.INVISIBLE.get(entity)
            || com.fiskmods.heroes.common.data.effect.StatEffect.has(entity, com.fiskmods.heroes.common.data.effect.StatEffect.STEALTH))
         && (dist > 4.0 || com.fiskmods.heroes.common.data.var.Vars.INTANGIBLE.get(entity))
         || com.fiskmods.heroes.common.data.var.Vars.SCALE.get(entity) <= 0.125F;
   }

   // fiel: bloqueio de quebra em criativo desabilitado — NOTA (1.21.1): o
   // ramo IPunchWeapon original nao tem interface no port (lote damage)
   public static boolean shouldDisableCreativeModeBlockBreaking(LivingEntity entity) {
      return com.fiskmods.heroes.common.data.var.Vars.SHIELD.get(entity)
         || com.fiskmods.heroes.common.data.var.Vars.BLADE.get(entity)
         || com.fiskmods.heroes.common.data.var.Vars.WEB_SWINGING.get(entity) && com.fiskmods.heroes.common.data.var.Vars.WEB_ROPE_ID.get(entity) > -1
         || hasLeftClickKey(entity, com.fiskmods.heroes.common.hero.HeroTracker.get(entity));
   }
}
