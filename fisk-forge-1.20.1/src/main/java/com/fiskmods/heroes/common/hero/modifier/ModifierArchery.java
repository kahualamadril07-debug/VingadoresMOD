package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.ItemCompoundBow;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;

public class ModifierArchery extends Modifier {
   public static final String KEY_HORIZONTAL = "HORIZONTAL_BOW";
   public static final String KEY_QUIVER = "QUIVER_CYCLE";

   public ModifierArchery() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && entity.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof Player) {
         Vars.HORIZONTAL_BOW
            .set(entity, Vars.HORIZONTAL_BOW.get(entity) && ((Player)entity).isUsingItem() || hero.isKeyPressed(entity, "HORIZONTAL_BOW"))
            .sync();
      }
   }

   @Override
   public float damageTaken(
      LivingEntity entity, LivingEntity attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (!entity.worldObj.isRemote && DamageType.SHURIKEN.isPresent(source) && Vars.HORIZONTAL_BOW_TIMER.get(entity) > 0.0F) {
         ItemStack heldItem = entity.getHeldItem();
         if (heldItem != null && heldItem.getItem() == ModItems.compoundBow) {
            ItemCompoundBow.setBroken(heldItem, true);
            entity.worldObj.playSoundAtEntity(entity, "random.break", 0.8F, 0.8F + RAND.nextFloat() * 0.4F);
         }
      }

      return amount;
   }
}
