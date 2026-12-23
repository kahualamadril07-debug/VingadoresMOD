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
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

public class SHAttributes {
   public static final UUID UUID_SPEEDSTER_MOD = UUID.fromString("388b19ef-9685-4881-be63-04bc862dca2d");
   private static final UUID UUID_HEALTH_MOD = UUID.fromString("8c1729f2-e903-4fc7-94d5-7691c4196643");
   private static final UUID UUID_TREADMILL_MOD = UUID.fromString("4534d51c-b886-4911-96aa-5cdb35e03cf4");
   private static final UUID UUID_SCALE_MOD = UUID.fromString("0f8e4b88-608f-4a2c-8371-ab8b4a587fdf");

   public SHAttributes() {
   }

   public static void applyModifiers(EntityLivingBase entity) {
      IAttributeInstance speedAttribute = entity.func_110148_a(SharedMonsterAttributes.field_111263_d);
      IAttributeInstance healthAttribute = entity.func_110148_a(SharedMonsterAttributes.field_111267_a);
      IAttributeInstance stepAttribute = entity.func_110148_a(ArmorAttribute.STEP_HEIGHT);
      float prevStepHeight = entity.field_70138_W;
      float stepHeight = 0.5F;
      float scale;
      if ((scale = Vars.SCALE.get(entity)) > 1.0F) {
         applyModifier(healthAttribute, UUID_HEALTH_MOD, Math.pow(scale, 0.3333333333333333) - 1.0, 1);
         stepHeight = entity.field_70138_W = scale * 0.5F;
      } else if (removeModifier(healthAttribute, UUID_HEALTH_MOD)) {
         stepHeight = entity.field_70138_W = 0.5F;
      }

      if (Vars.SPEEDING.get(entity)) {
         applyModifier(
            speedAttribute, UUID_SPEEDSTER_MOD, Vars.SPEED.get(entity) < 1 ? 0.0 : 0.0049467960817423 * (SpeedsterHelper.getPlayerTopSpeed(entity) - 20.0F), 0
         );
         stepHeight = entity.field_70138_W = 1.0F;
      } else if (removeModifier(speedAttribute, UUID_SPEEDSTER_MOD)) {
         stepHeight = entity.field_70138_W = 0.5F;
      }

      if (entity instanceof EntityPlayer) {
         if (SpeedsterHelper.isOnTreadmill((EntityPlayer)entity)) {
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
         if (attribute != ArmorAttribute.SPRINT_SPEED || entity.func_70051_ag()) {
            AttributeWrapper wrapper = getAttribute(entity, hero, attribute);
            if (wrapper != null) {
               for (AttributePair mod : wrapper.getModifiers()) {
                  UUID uuid = attribute.createUUID(entity, mod);
                  applyModifier(instances[i], uuid, mod.amount, mod.operation);
                  list.add(uuid);
                  if (attribute == ArmorAttribute.STEP_HEIGHT) {
                     entity.field_70138_W = wrapper.getValue(stepHeight);
                  }
               }
            }
         }

         attribute.clean(entity, instances[i], list);
      }

      if (entity.field_70138_W != prevStepHeight && entity instanceof EntityPlayerMP) {
         SHNetworkManager.wrapper.sendTo(new MessageUpdateStepHeight(entity, entity.field_70138_W), (EntityPlayerMP)entity);
      }
   }

   public static boolean applyModifier(IAttributeInstance instance, UUID uuid, double amount, int operation) {
      AttributeModifier modifier = instance.func_111127_a(uuid);
      if (modifier == null) {
         instance.func_111121_a(new AttributeModifier(uuid, uuid.toString(), amount, operation).func_111168_a(false));
         return true;
      } else {
         return (modifier.func_111164_d() != amount || modifier.func_111169_c() != operation) && removeModifier(instance, uuid)
            ? applyModifier(instance, uuid, amount, operation)
            : false;
      }
   }

   public static boolean removeModifier(IAttributeInstance instance, UUID uuid) {
      AttributeModifier modifier = instance.func_111127_a(uuid);
      if (modifier != null) {
         instance.func_111124_b(modifier);
         return true;
      } else {
         return false;
      }
   }

   public static AttributeWrapper getAttribute(EntityLivingBase entity, Hero hero, ArmorAttribute attribute) {
      if (hero != null) {
         AttributeWrapper wrapper = new AttributeWrapper(attribute);
         hero.getAttributeProfile(entity).get(attribute).forEach(wrapper::apply);
         return wrapper.isEmpty() ? null : wrapper;
      } else {
         return null;
      }
   }

   public static float getArmorProtection(EntityLivingBase entity, Hero hero) {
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
            ItemStack stack = entity.func_71124_b(i);
            if (stack != null) {
               durability += (float)(stack.func_77958_k() - stack.func_77960_j()) / stack.func_77958_k();
            }
         }

         amount *= durability / hero.getPiecesToSet();
      }

      return Math.min(amount, 1.0F);
   }

   public static double getModifier(EntityLivingBase entity, ArmorAttribute attribute, double baseValue) {
      return getModifier(entity, HeroTracker.get(entity), attribute, baseValue);
   }

   public static double getModifier(EntityLivingBase entity, Hero hero, ArmorAttribute attribute, double baseValue) {
      AttributeWrapper wrapper = getAttribute(entity, hero, attribute);
      if (wrapper != null) {
         double result = wrapper.getValue(baseValue);
         return attribute.isAdditive() ? result : baseValue * 2.0 - result;
      } else {
         return baseValue;
      }
   }

   public static float getModifier(EntityLivingBase entity, ArmorAttribute attribute, float baseValue) {
      return getModifier(entity, HeroTracker.get(entity), attribute, baseValue);
   }

   public static float getModifier(EntityLivingBase entity, Hero hero, ArmorAttribute attribute, float baseValue) {
      return (float)getModifier(entity, hero, attribute, (double)baseValue);
   }
}
