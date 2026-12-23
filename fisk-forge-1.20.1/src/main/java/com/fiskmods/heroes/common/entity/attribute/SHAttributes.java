package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import com.fiskmods.heroes.common.network.MessageUpdateStepHeight;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.SharedMonsterAttributes;
import net.minecraft.world.level.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class SHAttributes {
   public static final UUID UUID_SPEEDSTER_MOD = UUID.fromString("388b19ef-9685-4881-be63-04bc862dca2d");
   private static final UUID UUID_HEALTH_MOD = UUID.fromString("8c1729f2-e903-4fc7-94d5-7691c4196643");
   private static final UUID UUID_TREADMILL_MOD = UUID.fromString("4534d51c-b886-4911-96aa-5cdb35e03cf4");
   private static final UUID UUID_SCALE_MOD = UUID.fromString("0f8e4b88-608f-4a2c-8371-ab8b4a587fdf");

   public SHAttributes() {
   }

   public static void applyModifiers(LivingEntity entity) {
      IAttributeInstance speedAttribute = entity.getEntityAttribute(Attributes.movementSpeed);
      IAttributeInstance healthAttribute = entity.getEntityAttribute(Attributes.maxHealth);
      IAttributeInstance stepAttribute = entity.getEntityAttribute(ArmorAttribute.STEP_HEIGHT);
      float prevStepHeight = entity.stepHeight;
      float stepHeight = 0.5F;
      float scale;
      if ((scale = Vars.SCALE.get(entity)) > 1.0F) {
         applyModifier(healthAttribute, UUID_HEALTH_MOD, Math.pow(scale, 0.3333333333333333) - 1.0, 1);
         stepHeight = entity.stepHeight = scale * 0.5F;
      } else if (removeModifier(healthAttribute, UUID_HEALTH_MOD)) {
         stepHeight = entity.stepHeight = 0.5F;
      }

      if (Vars.SPEEDING.get(entity)) {
         applyModifier(
            speedAttribute, UUID_SPEEDSTER_MOD, Vars.SPEED.get(entity) < 1 ? 0.0 : 0.0049467960817423 * (SpeedsterHelper.getPlayerTopSpeed(entity) - 20.0F), 0
         );
         stepHeight = entity.stepHeight = 1.0F;
      } else if (removeModifier(speedAttribute, UUID_SPEEDSTER_MOD)) {
         stepHeight = entity.stepHeight = 0.5F;
      }

      if (entity instanceof Player) {
         if (SpeedsterHelper.isOnTreadmill((Player)entity)) {
            applyModifier(speedAttribute, UUID_TREADMILL_MOD, -1.0, 1);
         } else {
            removeModifier(speedAttribute, UUID_TREADMILL_MOD);
         }
      }

      float strengthScale = ASMHooks.getStrengthScale(entity);
      if (strengthScale != 1.0F) {
         applyModifier(speedAttribute, UUID_SCALE_MOD, strengthScale - 1.0F, 1);
      } else {
         removeModifier(speedAttribute, UUID_SCALE_MOD);
      }

      IAttributeInstance[] instances = new IAttributeInstance[]{speedAttribute, speedAttribute, stepAttribute, healthAttribute};
      ArmorAttribute[] attributes = new ArmorAttribute[]{
         ArmorAttribute.BASE_SPEED, ArmorAttribute.SPRINT_SPEED, ArmorAttribute.STEP_HEIGHT, ArmorAttribute.MAX_HEALTH
      };
      Hero hero = HeroTracker.get(entity);

      for (int i = 0; i < attributes.length; i++) {
         ArmorAttribute attribute = attributes[i];
         List<UUID> list = new ArrayList<>();
         if (attribute != ArmorAttribute.SPRINT_SPEED || entity.isSprinting()) {
            AttributeWrapper wrapper = getAttribute(entity, hero, attribute);
            if (wrapper != null) {
               for (AttributePair mod : wrapper.getModifiers()) {
                  UUID uuid = attribute.createUUID(entity, mod);
                  applyModifier(instances[i], uuid, mod.amount, mod.operation);
                  list.add(uuid);
                  if (attribute == ArmorAttribute.STEP_HEIGHT) {
                     entity.stepHeight = wrapper.getValue(stepHeight);
                  }
               }
            }
         }

         attribute.clean(entity, instances[i], list);
      }

      if (entity.stepHeight != prevStepHeight && entity instanceof ServerPlayer) {
         SHNetworkManager.wrapper.sendTo(new MessageUpdateStepHeight(entity, entity.stepHeight), (ServerPlayer)entity);
      }
   }

   public static boolean applyModifier(IAttributeInstance instance, UUID uuid, double amount, int operation) {
      AttributeModifier modifier = instance.getModifier(uuid);
      if (modifier == null) {
         instance.applyModifier(new AttributeModifier(uuid, uuid.toString(), amount, operation).setSaved(false));
         return true;
      } else {
         return (modifier.getAmount() != amount || modifier.getOperation() != operation) && removeModifier(instance, uuid)
            ? applyModifier(instance, uuid, amount, operation)
            : false;
      }
   }

   public static boolean removeModifier(IAttributeInstance instance, UUID uuid) {
      AttributeModifier modifier = instance.getModifier(uuid);
      if (modifier != null) {
         instance.removeModifier(modifier);
         return true;
      } else {
         return false;
      }
   }

   public static AttributeWrapper getAttribute(LivingEntity entity, Hero hero, ArmorAttribute attribute) {
      if (hero != null) {
         AttributeWrapper wrapper = new AttributeWrapper(attribute);
         hero.getAttributeProfile(entity).get(attribute).forEach(wrapper::apply);
         return wrapper.isEmpty() ? null : wrapper;
      } else {
         return null;
      }
   }

   public static float getArmorProtection(LivingEntity entity, Hero hero) {
      if (hero == null) {
         return 0.0F;
      }

      AttributeWrapper wrapper = getAttribute(entity, hero, ArmorAttribute.DAMAGE_REDUCTION);
      if (wrapper == null) {
         return 0.0F;
      }

      float amount = wrapper.getValue(1.0F) - 1.0F;
      if (Rule.DURABILITY_SCALED_PROT.get(entity, hero)) {
         float durability = 0.0F;

         for (int i = 1; i <= 4; i++) {
            ItemStack stack = entity.getEquipmentInSlot(i);
            if (stack != null) {
               durability += (float)(stack.getMaxDurability() - stack.getMetadata()) / stack.getMaxDurability();
            }
         }

         amount *= durability / hero.getPiecesToSet();
      }

      return Math.min(amount, 1.0F);
   }

   public static double getModifier(LivingEntity entity, ArmorAttribute attribute, double baseValue) {
      return getModifier(entity, HeroTracker.get(entity), attribute, baseValue);
   }

   public static double getModifier(LivingEntity entity, Hero hero, ArmorAttribute attribute, double baseValue) {
      AttributeWrapper wrapper = getAttribute(entity, hero, attribute);
      if (wrapper != null) {
         double result = wrapper.getValue(baseValue);
         return attribute.isAdditive() ? result : baseValue * 2.0 - result;
      } else {
         return baseValue;
      }
   }

   public static float getModifier(LivingEntity entity, ArmorAttribute attribute, float baseValue) {
      return getModifier(entity, HeroTracker.get(entity), attribute, baseValue);
   }

   public static float getModifier(LivingEntity entity, Hero hero, ArmorAttribute attribute, float baseValue) {
      return (float)getModifier(entity, hero, attribute, (double)baseValue);
   }
}
