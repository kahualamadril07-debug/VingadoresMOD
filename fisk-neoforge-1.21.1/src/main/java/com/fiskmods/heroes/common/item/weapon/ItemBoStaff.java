package com.fiskmods.heroes.common.item.weapon;

import com.fiskmods.heroes.common.item.ItemUntextured;
import com.fiskmods.heroes.util.Vectors;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

// fiel: ItemBoStaff original (1.7.10) integral — cajado de varredura: ao acertar, replica a logica de ataque 1.7 (dano/crit/knockback/encantamentos/stats) para TODOS os LivingEntity na area larga; dano +5, durabilidade 800, reparo com graveto
// NOTA (1.21.1): getEnchantmentValue/isValidRepairItem/mineBlock/hurtEnemy fiéis; bonus de dano moderno via niveis SHARPNESS(1.25)/SMITE/BANE por MobType (≈ getDamageBonus 1.7); thorns/arthropod via doPostAttackEffects; onEnchantmentCritical e o advancement overkill (>=18) sem equivalente direto moderno — omitidos; isFull3D (func_77662_d) removido no 1.21.1 e onBlockStartBreak sem hook, omitidos.
public class ItemBoStaff extends ItemUntextured implements IPunchWeapon {
   public ItemBoStaff() {
      super(
         new Item.Properties()
            .durability(800)
            .stacksTo(1)
            .attributes(
               ItemAttributeModifiers.builder()
                  .add(
                     Attributes.ATTACK_DAMAGE,
                     new AttributeModifier(ResourceLocation.fromNamespaceAndPath("fiskheroes", "weapon_modifier"), 5.0, AttributeModifier.Operation.ADD_VALUE),
                     EquipmentSlotGroup.MAINHAND
                  )
                  .build()
            )
      );
   }

   // fiel: func_77644_a (hitEntity) original — varredura com a logica de ataque 1.7 replicada
   @Override
   public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
      float width = attacker.getBbWidth() * 2.0F;
      Vec3 vec3 = Vectors.getOffsetCoords(attacker, 0.0, 0.0, -0.2F);
      AABB aabb = new AABB(vec3.x - width, attacker.getY(), vec3.z - width, vec3.x + width, attacker.getY() + attacker.getBbHeight(), vec3.z + width);
      List<LivingEntity> entities = attacker.level().getEntitiesOfClass(LivingEntity.class, aabb, e -> e.isAlive());

      for (LivingEntity entity : entities) {
         if (entity != attacker) {
            ItemStack heldItem = attacker.getMainHandItem();
            boolean leftClickVetoed = attacker instanceof Player player && !heldItem.isEmpty() && heldItem.getItem().onLeftClickEntity(heldItem, player, entity);
            if (!leftClickVetoed && entity.isAttackable() && !entity.isAlliedTo(attacker)) {
               double attackDamage = attacker.getAttribute(Attributes.ATTACK_DAMAGE) != null ? attacker.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0.0;
               float livingModifier = getDamageBonus(stack, entity);
               int knockback = enchLevel(attacker.level(), Enchantments.KNOCKBACK, stack);
               if (attacker.isSprinting()) {
                  knockback++;
               }

               if (attackDamage > 0.0 || livingModifier > 0.0F) {
                  boolean crit = attacker.fallDistance > 0.0F
                     && !attacker.onGround()
                     && !attacker.isInWater()
                     && !attacker.onClimbable()
                     && !attacker.hasEffect(MobEffects.BLINDNESS)
                     && attacker.getVehicle() == null;
                  if (crit && attackDamage > 0.0) {
                     attackDamage *= 1.5;
                  }

                  attackDamage += livingModifier;
                  boolean onFire = false;
                  int fire = enchLevel(attacker.level(), Enchantments.FIRE_ASPECT, stack);
                  if (fire > 0 && !entity.fireImmune()) {
                     onFire = true;
                     entity.igniteForSeconds(1.0F);
                  }

                  DamageSource source = attacker instanceof Player player
                     ? player.damageSources().playerAttack(player)
                     : attacker.damageSources().mobAttack(attacker);
                  boolean success = entity.hurt(source, (float)attackDamage);
                  if (success) {
                     if (knockback > 0) {
                        double d = knockback * 0.25;
                        double x = attacker.getX() - entity.getX();
                        double z = attacker.getZ() - entity.getZ();

                        while (Math.sqrt(x * x + z * z) > d) {
                           double d1 = 0.95;
                           x *= d1;
                           z *= d1;
                        }

                        while (Math.sqrt(x * x + z * z) < d) {
                           double d1 = 1.05;
                           x *= d1;
                           z *= d1;
                        }

                        entity.push(-x, 0.1, -z);
                        Vec3 am = attacker.getDeltaMovement();
                        attacker.setDeltaMovement(am.x * 0.6, am.y, am.z * 0.6);
                        attacker.setSprinting(false);
                     }

                     if (attacker instanceof Player player) {
                        if (crit) {
                           player.awardStat(ResourceLocation.withDefaultNamespace("crit"), 1);
                        }

                        entity.setLastHurtByMob(attacker);
                        if (attacker.level() instanceof ServerLevel serverLevel) {
                           EnchantmentHelper.doPostAttackEffects(serverLevel, entity, source);
                        }

                        player.awardStat(Stats.DAMAGE_DEALT, (int)Math.round(attackDamage * 10.0));
                        if (fire > 0) {
                           entity.igniteForSeconds(fire * 4.0F);
                        }

                        player.causeFoodExhaustion(0.3F);
                     }
                  } else if (onFire) {
                     entity.setRemainingFireTicks(0);
                  }
               }
            }
         }
      }

      stack.hurtAndBreak(1, attacker, EquipmentSlot.MAINHAND);
      return true;
   }

   // NOTA 1.21.1: sem MobType — undead/arthropod por instanceof dos tipos vanilla comuns (os predicates de encantamento de datapack sao o fiel completo)
   private static boolean isUndead(LivingEntity e) {
      return e instanceof net.minecraft.world.entity.monster.Zombie
         || e instanceof net.minecraft.world.entity.monster.AbstractSkeleton
         || e instanceof net.minecraft.world.entity.monster.Phantom
         || e instanceof net.minecraft.world.entity.monster.Zoglin
         || e instanceof net.minecraft.world.entity.monster.Husk
         || e instanceof net.minecraft.world.entity.boss.wither.WitherBoss;
   }

   private static boolean isArthropod(LivingEntity e) {
      return e instanceof net.minecraft.world.entity.monster.Spider || e instanceof net.minecraft.world.entity.monster.Silverfish || e instanceof net.minecraft.world.entity.animal.Bee;
   }

   private static int enchLevel(Level level, ResourceKey<Enchantment> key, ItemStack stack) {
      Holder<Enchantment> holder = level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
      return EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
   }

   // fiel: getDamageBonus 1.7 moderno — SHARPNESS 1.25/nivel; SMITE/BANE_OF_ARTHROPODS 2.5/nivel por tipo
   private static float getDamageBonus(ItemStack stack, LivingEntity target) {
      float bonus = enchLevel(target.level(), Enchantments.SHARPNESS, stack) * 1.25F;
      if (isUndead(target)) {
         bonus += enchLevel(target.level(), Enchantments.SMITE, stack) * 2.5F;
      } else if (isArthropod(target)) {
         bonus += enchLevel(target.level(), Enchantments.BANE_OF_ARTHROPODS, stack) * 2.5F;
      }

      return bonus;
   }

   @Override
   public int getEnchantmentValue() {
      return 10;
   }

   @Override
   public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
      return repairCandidate.is(Items.STICK) || super.isValidRepairItem(stack, repairCandidate);
   }

   @Override
   public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
      if (state.getDestroySpeed(level, pos) != 0.0F) {
         stack.hurtAndBreak(2, miner, EquipmentSlot.MAINHAND);
      }

      return true;
   }
}
