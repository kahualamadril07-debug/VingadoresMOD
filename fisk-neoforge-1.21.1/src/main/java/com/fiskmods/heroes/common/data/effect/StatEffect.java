package com.fiskmods.heroes.common.data.effect;

import com.fiskmods.heroes.common.data.SHEntityData;
import com.fiskmods.heroes.common.registry.FiskRegistryEntry;
import com.fiskmods.heroes.common.registry.FiskRegistryNumerical;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import com.fiskmods.heroes.common.network.MessageUpdateEffects;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import net.minecraft.world.entity.LivingEntity;

/**
 * Port fiel de StatEffect (1.7.10): registro de efeitos de status — TODOS os efeitos originais
 * (VELOCITY_9/SPEED_SICKNESS/SPEED_DAMPENER/PHASE_SUPPRESSANT/ETERNIUM_WEAKNESS/TUTRIDIUM_POISON/
 * FLASHBANG/STEALTH) e API original (onUpdate/canRemain/onApplied/onRemoved/isNegative/register).
 * Rede (MessageUpdateEffects) na fase 7; ícones de status (render) na fase 4.
 */
public class StatEffect extends FiskRegistryEntry<StatEffect> {
   public static final FiskRegistryNumerical<StatEffect> REGISTRY = new FiskRegistryNumerical<>("fiskheroes", null);
   public static final StatEffect VELOCITY_9 = new StatEffectV9(false).setIconIndex(0, 0);
   public static final StatEffect SPEED_SICKNESS = new StatEffectSpeedSickness(true).setIconIndex(1, 0);
   public static final StatEffect SPEED_DAMPENER = new StatEffect(true).setIconIndex(2, 0);
   public static final StatEffect PHASE_SUPPRESSANT = new StatEffect(true).setIconIndex(3, 0);
   public static final StatEffect ETERNIUM_WEAKNESS = new StatEffect(true).setIconIndex(4, 0);
   public static final StatEffect TUTRIDIUM_POISON = new StatEffect(true).setIconIndex(5, 0);
   public static final StatEffect FLASHBANG = new StatEffect(true).setIconIndex(0, 1);
   public static final StatEffect STEALTH = new StatEffectStealth(false).setIconIndex(1, 1);
   private final boolean negativeEffect;
   private int statusIconIndex = -1;

   public StatEffect(boolean negative) {
      this.negativeEffect = negative;
   }

   protected StatEffect setIconIndex(int x, int y) {
      this.statusIconIndex = x + y * 8;
      return this;
   }

   public boolean hasStatusIcon() {
      return this.statusIconIndex >= 0; // fiel: @SideOnly CLIENT (render fase 4)
   }

   public int getStatusIconIndex() {
      return this.statusIconIndex;
   }

   public boolean isNegative() {
      return this.negativeEffect;
   }

   // fiel: entidade possui o efeito? (lógica original via SHEntityData)
   public static boolean has(LivingEntity entity, StatEffect effect) {
      SHEntityData data = SHEntityData.getData(entity);
      return data.activeEffects.stream().anyMatch(t -> t.effect == effect);
   }

   public static boolean has(Entity entity, StatEffect effect) {
      return entity instanceof LivingEntity && has((LivingEntity)entity, effect);
   }

   // fiel: adiciona efeito de status (lógica original: substitui/renova — rede fase 7)
   public static void add(LivingEntity entity, StatEffect effect, int duration, int amplifier) {
      if (!entity.level().isClientSide()) {
         java.util.List<StatusEffect> list = SHEntityData.getData(entity).activeEffects;
         duration = Math.max(0, Math.min(duration, 32767));

         for (StatusEffect status : list) {
            if (status.effect == effect) {
               int prevDuration = status.duration;
               int prevAmplifier = status.amplifier;
               status.duration = Math.max(status.duration, duration) & 65535;
               status.amplifier = Math.max(status.amplifier, amplifier) & 0xFF;
               if (prevDuration != status.duration || prevAmplifier != status.amplifier) {
                  java.util.Collections.sort(list);
                  SHNetworkManager.wrapper.sendToDimension(new MessageUpdateEffects(entity, list), entity.level().dimension());
               }

               return;
            }
         }

         if (entity instanceof net.minecraft.world.entity.player.Player) {
            boolean flag = true;

            for (StatEffect effect1 : REGISTRY) {
               if (effect1.isNegative() && !has(entity, effect1) && effect != effect1) {
                  flag = false;
                  break;
               }
            }

            if (flag) {
               com.fiskmods.heroes.common.achievement.SHAchievements.ALL_DEBUFFS.award((net.minecraft.world.entity.player.Player)entity); // fiel: func_71029_a(ALL_DEBUFFS)
            }
         }

         StatusEffect status = new StatusEffect(effect, duration, amplifier);
         list.add(status);
         java.util.Collections.sort(list);
         status.effect.onApplied(entity, status);
         SHNetworkManager.wrapper.sendToDimension(new MessageUpdateEffects(entity, list), entity.level().dimension());
      }
   }

   // fiel: registro original dos 8 efeitos (ids/nomes originais)
   public static void register() {
      register(0, "velocity_nine", VELOCITY_9);
      register(1, "speed_sickness", SPEED_SICKNESS);
      register(2, "disable_speed", SPEED_DAMPENER);
      register(3, "disable_phasing", PHASE_SUPPRESSANT);
      register(4, "flashbang", FLASHBANG);
      register(5, "eternium", ETERNIUM_WEAKNESS);
      register(6, "tutridium", TUTRIDIUM_POISON);
      register(7, "stealth", STEALTH);
   }

   public static void register(int id, String key, StatEffect value) {
      REGISTRY.addObject(id, key, value);
   }

   public static StatEffect getEffectFromName(String key) {
      return REGISTRY.getObject(key);
   }

   public static String getNameForEffect(StatEffect value) {
      return REGISTRY.getNameForObject(value);
   }

   public static int getIdFromEffect(StatEffect effect) {
      return effect == null ? 0 : REGISTRY.getIDForObject(effect);
   }

   public static StatEffect getEffectById(int id) {
      return REGISTRY.getObjectById(id);
   }

   public void onUpdate(LivingEntity entity, StatusEffect status) {
   }

   public boolean canRemain(LivingEntity entity, StatusEffect status) {
      return true;
   }

   public void onApplied(LivingEntity entity, StatusEffect status) {
   }

   public void onRemoved(LivingEntity entity, StatusEffect status, boolean expired) {
   }

   public String getUnlocalizedName() {
      return "statusEffect." + this.delegate.name().replace(':', '.');
   }

   public String getLocalizedName() {
      return Component.translatable(this.getUnlocalizedName()).getString();
   }

   public String getFormattedString(StatusEffect effect) {
      String s = this.getLocalizedName();
      if (effect.amplifier > 0 && effect.amplifier < 10) {
         s = s + " " + Component.translatable("enchantment.level." + (effect.amplifier + 1)).getString();
      }

      return s;
   }

   public String getDurationString(StatusEffect effect) {
      return effect.isMaxDuration() ? "**:**" : String.format("%d:%02d", effect.duration / 20 / 60, effect.duration / 20 % 60); // fiel: StringUtils.ticksToElapsedTime
   }
}
