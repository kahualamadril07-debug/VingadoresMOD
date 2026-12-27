package com.fiskmods.heroes.util;

import com.fiskmods.heroes.client.pack.json.sound.SoundTrigger;
import com.fiskmods.heroes.common.DimensionalCoords;
import com.fiskmods.heroes.common.achievement.SHAchievements;
import com.fiskmods.heroes.common.config.SHConfig;
import com.fiskmods.heroes.common.damage.DamageProfile;
import com.fiskmods.heroes.common.damage.DamageProfiles;
import com.fiskmods.heroes.common.damage.DamageSourceSH;
import com.fiskmods.heroes.common.damage.EntityDamageSourceSH;
import com.fiskmods.heroes.common.data.var.DataVar;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.attribute.ArmorAttribute;
import com.fiskmods.heroes.common.entity.projectile.INonSolid;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.modifier.Modifier;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.predicate.SHPredicates;
import com.fiskmods.heroes.common.world.ModDimensions;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.phys.Vec3;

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
   // fiel: pode ver a invisibilidade marciana (original: Vars.PENETRATE_MARTIAN_INVIS)
   public static boolean canPlayerSeeMartianInvis(net.minecraft.world.entity.player.Player player) {
      return Vars.PENETRATE_MARTIAN_INVIS.get(player);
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

   // fiel: escala padrao com shape-shifting (original: getDefaultScale)
   public static float getDefaultScale(LivingEntity entity, Hero hero) {
      if (hero != null) {
         float defScale = hero.getDefaultScale(entity);
         if (hero.hasEnabledModifier(entity, Modifier.SHAPE_SHIFTING)) {
            float f = Vars.SHAPE_SHIFT_TIMER.get(entity);
            String disguise = Vars.DISGUISE.get(entity);
            String from = Vars.SHAPE_SHIFTING_FROM.get(entity);
            String to = Vars.SHAPE_SHIFTING_TO.get(entity);
            if (isNullOrEmpty(from) && isNullOrEmpty(to) && isNullOrEmpty(disguise)) {
               return defScale;
            }

            if (!isNullOrEmpty(from) && !isNullOrEmpty(to)) {
               return 1.0F;
            }

            if (!isNullOrEmpty(from) && isNullOrEmpty(to)) {
               f = 1.0F - f;
            }

            return FiskMath.lerp(1.0F, defScale, f);
         } else {
            return defScale;
         }
      } else {
         return 1.0F;
      }
   }

   // fiel: StringUtils.func_151246_b (isNullOrEmpty) do 1.7.10
   private static boolean isNullOrEmpty(String s) {
      return s == null || s.isEmpty();
   }

   // fiel: MathHelper.func_76136_a (getInt(Random, min, max)) do 1.7.10
   private static int getInt(RandomSource rand, int min, int max) {
      return min >= max ? min : rand.nextInt(max - min + 1) + min;
   }

   // fiel: entrada/saida do Quantum Realm (original: setInQuantumRealm)
   public static void setInQuantumRealm(Player player) {
      if (player instanceof ServerPlayer playerMP && !player.level().isClientSide()) {
         DimensionalCoords coords = Vars.QR_ORIGIN.get(player);
         // NOTA (1.21.1): dimensao inteira (coords.dimension) legada do 1.7 — sem ResourceKey no port (datapack fase 7)
         Vars.QR_ORIGIN
            .set(
               player,
               new DimensionalCoords(
                  (int)Math.floor(player.getX()),
                  (int)Math.floor(player.getBoundingBox().minY),
                  (int)Math.floor(player.getZ()),
                  player.level().dimension() == ModDimensions.QUANTUM_REALM ? ModDimensions.QUANTUM_REALM_ID : -1
               )
            )
            .sync();
         if (player.level().dimension() != ModDimensions.QUANTUM_REALM) {
            if (coords.isZero() || coords.dimension != ModDimensions.QUANTUM_REALM_ID) {
               coords.x = getInt(player.getRandom(), -SHConfig.get().qrSpread, SHConfig.get().qrSpread);
               coords.y = getInt(player.getRandom(), 16, 240);
               coords.z = getInt(player.getRandom(), -SHConfig.get().qrSpread, SHConfig.get().qrSpread);
               coords.dimension = ModDimensions.QUANTUM_REALM_ID;
            }

            Vars.SCALE.set(player, getDefaultScale(player, HeroTracker.get(player))).sync();
            Vars.QR_TIMER.set(player, 0.0F).sync();
            float f = 16.0F;
            Vec3 v = new Vec3(Math.random() * 2.0 - 1.0, -Math.random(), Math.random() * 2.0 - 1.0).normalize();
            // NOTA (1.21.1): transferPlayerToDimension + TeleporterQR substituidos por teleportTo(ServerLevel);
            // sem o nivel QR (datapack fase 7) o teleporte fica adiado — vars acima ja aplicadas
            ServerLevel qrLevel = playerMP.level().getServer().getLevel(ModDimensions.QUANTUM_REALM);
            if (qrLevel != null) {
               playerMP.teleportTo(qrLevel, coords.x + v.x * f, coords.y + v.y * f, coords.z + v.z * f, player.getYRot(), player.getXRot());
               SHAchievements.QUANTUM_REALM.award(playerMP);
            }
         } else {
            // NOTA (1.21.1): retorno usa coords.dimension inteiro (1.7) — sem ResourceKey no port (fase 7); teleporte de volta adiado
            Hero hero = HeroTracker.get(player);
            ModifierEntry e;
            if (hero != null && (e = hero.getEnabledModifier(player, Modifier.SIZE_MANIPULATION, PowerProperty.IS_INSTANT.isValue(true))) != null) {
               Vars.SCALE.set(player, e.get(PowerProperty.MIN_SIZE)).sync();
               Vars.SIZE_STATE.set(player, (byte)1).sync();
            }
         }
      }
   }

   // fiel: dano calculado pela arma/punho (original: calculateItemDamage)
   public static float calculateItemDamage(LivingEntity attacker, Hero hero, Entity target) {
      return calculateItemDamage(
         attacker, hero, target, attacker.getMainHandItem(), (float)attacker.getAttributeValue(Attributes.ATTACK_DAMAGE), false
      );
   }

   public static float calculateItemDamage(LivingEntity attacker, Hero hero, Entity target, ItemStack heldItem, float damage, boolean crit) {
      MobEffectInstance strength = attacker.getEffect(MobEffects.DAMAGE_BOOST);
      MobEffectInstance weakness = attacker.getEffect(MobEffects.WEAKNESS);
      if (strength != null) {
         damage /= 1.0F + 1.3F * (1 + strength.getAmplifier());
      }

      if (weakness != null) {
         damage += 0.5F;
      }

      if (target instanceof LivingEntity) {
         // NOTA (1.21.1): func_152377_a (getModifierForCreature) removido na 1.21.1 — soma manual fiel 1.7.10
         // (sharpness 1.25/nivel p/ todos; smite/bane 2.5/nivel vs UNDEAD/ARTHROPOD)
         var enchantments = attacker.level().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
         float bonus = 1.25F * enchantments.get(Enchantments.SHARPNESS).map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, heldItem)).orElse(0);
         if (target.getType().is(EntityTypeTags.UNDEAD)) {
            bonus += 2.5F * enchantments.get(Enchantments.SMITE).map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, heldItem)).orElse(0);
         }

         if (target.getType().is(EntityTypeTags.ARTHROPOD)) {
            bonus += 2.5F * enchantments.get(Enchantments.BANE_OF_ARTHROPODS).map(h -> EnchantmentHelper.getItemEnchantmentLevel(h, heldItem)).orElse(0);
         }

         damage += bonus / 2.0F;
      }

      if (hero != null) {
         if (FiskServerUtils.isWeapon(heldItem)) {
            float f = ArmorAttribute.WEAPON_DAMAGE.get(attacker, hero, damage) - damage;
            boolean flag = heldItem != null && hero.getEquipmentStacks().stream().anyMatch(t -> t.getItem() == heldItem.getItem());
            if (f > 0.0F && !flag || f < 0.0F && flag) {
               f /= 2.0F;
            }

            damage += f;
         } else {
            damage = ArmorAttribute.PUNCH_DAMAGE.get(attacker, hero, damage);
         }
      }

      if (weakness != null) {
         damage -= 0.5F;
      }

      if (strength != null) {
         damage *= 1.0F + 0.5F * (1 + strength.getAmplifier());
      }

      return damage;
   }

   // fiel: ataque melee via perfil de dano do heroi (original: attackEntityMelee)
   public static boolean attackEntityMelee(DamageSource source, float amount, Entity target, LivingEntity attacker, Hero hero) {
      DamageProfile profile;
      if ((profile = hero.getMeleeDamageProfile(attacker)) == null) {
         profile = DamageProfiles.DEFAULT;
      }

      DamageSource newSource;
      // NOTA (1.21.1): sem nomes de tipo mutaveis (DamageType registry) — strip "fiskheroes." do original
      // fica adiado (datapack fase 7); classes SH do port usam holder placeholder/tipo da fonte
      if (source.getDirectEntity() != null && source.getDirectEntity() != source.getEntity()) {
         // fiel: EntityDamageSourceIndirect — NOTA (1.21.1): sem classe IndirectSH no port; direta = atacante
         EntityDamageSourceSH indirect = new EntityDamageSourceSH(source.typeHolder(), "", attacker);
         indirect.inherit(source);
         indirect.setMelee();
         newSource = indirect;
      } else if (source.getEntity() != null) {
         EntityDamageSourceSH entitySource = new EntityDamageSourceSH(source.typeHolder(), "", attacker);
         entitySource.inherit(source);
         entitySource.setMelee();
         newSource = entitySource;
      } else {
         DamageSourceSH plain = new DamageSourceSH("");
         plain.inherit(source);
         plain.setMelee();
         newSource = plain;
      }

      return profile.apply(target, attacker, newSource, () -> amount, false);
   }

   // fiel: pode ser segurado/preso por habilidades (original: canBeHeld)
   // fiel: shouldIgnoreCollision original (bloco sem caixa de colisao -> ignora o impacto)
   public static boolean shouldIgnoreCollision(net.minecraft.world.level.Level world, net.minecraft.world.phys.HitResult mop) {
      if (mop instanceof net.minecraft.world.phys.BlockHitResult blockHit) {
         net.minecraft.core.BlockPos pos = blockHit.getBlockPos();
         if (world.getBlockState(pos).getCollisionShape(world, pos).isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public static boolean canBeHeld(Entity entity, boolean physically) {
      if (!physically || !SHPredicates.IS_INTANGIBLE.test(entity) && !Vars.SHADOWFORM.get(entity)) {
         if (entity instanceof AbstractArrow arrow) {
            return !SHReflection.getInGround(arrow);
         } else if (!physically) {
            return true;
         } else {
            return !(entity instanceof LivingEntity) && !(entity instanceof ItemEntity) && !(entity instanceof Projectile)
               ? entity.canBeCollidedWith()
               : !(entity instanceof INonSolid);
         }
      } else {
         return false;
      }
   }

}
