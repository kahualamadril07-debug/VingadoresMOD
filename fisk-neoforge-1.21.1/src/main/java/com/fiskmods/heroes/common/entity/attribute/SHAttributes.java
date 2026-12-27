package com.fiskmods.heroes.common.entity.attribute;

import com.fiskmods.heroes.asm.ASMHooks;
import com.fiskmods.heroes.common.config.Rule;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

// fiel: SHAttributes original (1.7.10) integral — aplica modificadores de atributo de armadura (escala de saude, velocidade de speedster/treadmill/strength, perfil do heroi) e le protecao/modificadores
// NOTA (1.21.1): stepHeight do campo legado (field_70138_W) vira o atributo vanilla sincronizado Attributes.STEP_HEIGHT — a sincronia ao cliente (MessageUpdateStepHeight) e vanilla, sem mensagem propria; IAttributeInstance→AttributeInstance, AttributeModifier por ResourceLocation (uuid.toString() como chave, como no stub); applyModifier/removeModifier adaptados mantendo a recursao fiel.
public class SHAttributes {
   public static final UUID UUID_SPEEDSTER_MOD = UUID.fromString("388b19ef-9685-4881-be63-04bc862dca2d");
   private static final UUID UUID_HEALTH_MOD = UUID.fromString("8c1729f2-e903-4fc7-94d5-7691c4196643");
   private static final UUID UUID_TREADMILL_MOD = UUID.fromString("4534d51c-b886-4911-96aa-5cdb35e03cf4");
   private static final UUID UUID_SCALE_MOD = UUID.fromString("0f8e4b88-608f-4a2c-8371-ab8b4a587fdf");

   public SHAttributes() {
   }

   public static void applyModifiers(LivingEntity entity) {
      AttributeInstance speedAttribute = entity.getAttribute(Attributes.MOVEMENT_SPEED);
      AttributeInstance healthAttribute = entity.getAttribute(Attributes.MAX_HEALTH);
      AttributeInstance stepAttribute = entity.getAttribute(Attributes.STEP_HEIGHT);
      float stepHeight = 0.5F;
      float scale;
      if ((scale = Vars.SCALE.get(entity)) > 1.0F) {
         applyModifier(healthAttribute, UUID_HEALTH_MOD, Math.pow(scale, 0.3333333333333333) - 1.0, 1);
         stepHeight = scale * 0.5F;
      } else if (removeModifier(healthAttribute, UUID_HEALTH_MOD)) {
         stepHeight = 0.5F;
      }

      if (Vars.SPEEDING.get(entity)) {
         applyModifier(
            speedAttribute,
            UUID_SPEEDSTER_MOD,
            Vars.SPEED.get(entity) < 1 ? 0.0 : 0.0049467960817423 * (SpeedsterHelper.getPlayerTopSpeed(entity) - 20.0F),
            0
         );
         stepHeight = 1.0F;
      } else if (removeModifier(speedAttribute, UUID_SPEEDSTER_MOD)) {
         stepHeight = 0.5F;
      }

      if (entity instanceof Player player) {
         if (SpeedsterHelper.isOnTreadmill(player)) {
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

      AttributeInstance[] instances = new AttributeInstance[]{speedAttribute, speedAttribute, stepAttribute, healthAttribute};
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
               for (AttributeWrapper.AttributePair mod : wrapper.getModifiers()) {
                  // NOTA: o port tem tres AttributePair (top-level morto, ArmorAttribute.AttributePair canonico, AttributeWrapper.AttributePair); conversao por valor para o canonico
                  UUID uuid = attribute.createUUID(entity, new ArmorAttribute.AttributePair(mod.amount, mod.operation));
                  applyModifier(instances[i], uuid, mod.amount, mod.operation);
                  list.add(uuid);
                  if (attribute == ArmorAttribute.STEP_HEIGHT) {
                     stepHeight = (float)wrapper.getValue(stepHeight);
                  }
               }
            }
         }

         attribute.clean(entity, instances[i], list);
      }

      // NOTA: o stepHeight calculado (escala/speedster/perfil) alimentava o campo legado field_70138_W no original;
      // no 1.21.1 o step efetivo vem do atributo STEP_HEIGHT (perfil do heroi acima, sincronizado vanilla) — os
      // ajustes de escala/speedster desse campo nao tem equivalente e ficam omitidos.
   }

   public static boolean applyModifier(AttributeInstance instance, UUID uuid, double amount, int operation) {
      if (instance == null) {
         return false;
      }

      AttributeModifier.Operation op = switch (operation) {
         case 1 -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
         case 2 -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
         default -> AttributeModifier.Operation.ADD_VALUE;
      };
      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("fiskheroes", uuid.toString());
      AttributeModifier modifier = instance.getModifier(id);
      if (modifier == null) {
         instance.addTransientModifier(new AttributeModifier(id, amount, op));
         return true;
      }

      return (modifier.amount() != amount || modifier.operation() != op) && removeModifier(instance, uuid) ? applyModifier(instance, uuid, amount, operation) : false;
   }

   public static boolean removeModifier(AttributeInstance instance, UUID uuid) {
      if (instance == null) {
         return false;
      }

      ResourceLocation id = ResourceLocation.fromNamespaceAndPath("fiskheroes", uuid.toString());
      if (instance.getModifier(id) != null) {
         instance.removeModifier(id);
         return true;
      }

      return false;
   }

   public static AttributeWrapper getAttribute(LivingEntity entity, Hero hero, ArmorAttribute attribute) {
      if (hero != null) {
         AttributeWrapper wrapper = new AttributeWrapper(attribute);
         hero.getAttributeProfile(entity).get(attribute).forEach(wrapper::apply);
         return wrapper.isEmpty() ? null : wrapper;
      }

      return null;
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

         // fiel: func_71124_b(i) 1.7 (1=boots, 2=leggings, 3=chestplate, 4=helmet)
         net.minecraft.world.entity.EquipmentSlot[] armorSlots = {
            net.minecraft.world.entity.EquipmentSlot.FEET,
            net.minecraft.world.entity.EquipmentSlot.LEGS,
            net.minecraft.world.entity.EquipmentSlot.CHEST,
            net.minecraft.world.entity.EquipmentSlot.HEAD
         };

         for (int i = 1; i <= 4; i++) {
            ItemStack stack = entity.getItemBySlot(armorSlots[i - 1]);
            if (!stack.isEmpty()) {
               durability += (float)(stack.getMaxDamage() - stack.getDamageValue()) / stack.getMaxDamage();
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
         double result = wrapper.getValue((float)baseValue);
         return attribute.isAdditive() ? result : baseValue * 2.0 - result;
      }

      return baseValue;
   }

   public static float getModifier(LivingEntity entity, ArmorAttribute attribute, float baseValue) {
      return getModifier(entity, HeroTracker.get(entity), attribute, baseValue);
   }

   public static float getModifier(LivingEntity entity, Hero hero, ArmorAttribute attribute, float baseValue) {
      return (float)getModifier(entity, hero, attribute, (double)baseValue);
   }
}
