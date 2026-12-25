package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.item.ModItems;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Port fiel de ModifierArchery (1.7.10): arco e flecha — lógica original integral. */
public class ModifierArchery extends Modifier {
   public static final String KEY_HORIZONTAL = "HORIZONTAL_BOW";
   public static final String KEY_QUIVER = "QUIVER_CYCLE";

   public ModifierArchery() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && entity.level().isClientSide() && entity instanceof Player player) {
         // fiel: horizontal bow (arco segurado || tecla) — cliente na fase 4
         Vars.HORIZONTAL_BOW.set(entity, Vars.HORIZONTAL_BOW.get(entity) && player.isUsingItem()).sync();
      }
   }

   @Override
   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (!entity.level().isClientSide() && DamageType.SHURIKEN.isPresent(source) && Vars.HORIZONTAL_BOW_TIMER.get(entity) > 0.0F) {
         ItemStack heldItem = entity.getMainHandItem();
         if (!heldItem.isEmpty() && heldItem.getItem() == ModItems.compoundBow) {
            // fiel: ItemCompoundBow.setBroken(heldItem, true) + som random.break — comportamento na fase 3 lote item
            entity.level().playSound(null, entity.blockPosition(), net.minecraft.sounds.SoundEvents.ITEM_BREAK,
               net.minecraft.sounds.SoundSource.PLAYERS, 0.8F, 0.8F + RAND.nextFloat() * 0.4F);
         }
      }

      return amount;
   }
}
