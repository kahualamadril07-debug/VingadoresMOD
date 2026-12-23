package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.damage.type.DamageType;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.item.weapon.ItemCompoundBow;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public class ModifierArchery extends Modifier {
   public static final String KEY_HORIZONTAL = "HORIZONTAL_BOW";
   public static final String KEY_QUIVER = "QUIVER_CYCLE";

   public ModifierArchery() {
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && entity instanceof EntityPlayer) {
         Vars.HORIZONTAL_BOW
            .set(entity, Vars.HORIZONTAL_BOW.get(entity) && ((EntityPlayer)entity).func_71039_bw() || hero.isKeyPressed(entity, "HORIZONTAL_BOW"))
            .sync();
      }
   }

   @Override
   public float damageTaken(
      EntityLivingBase entity, EntityLivingBase attacker, Hero hero, ModifierEntry entry, DamageSource source, float amount, float originalAmount
   ) {
      if (!entity.field_70170_p.field_72995_K && DamageType.SHURIKEN.isPresent(source) && Vars.HORIZONTAL_BOW_TIMER.get(entity) > 0.0F) {
         ItemStack heldItem = entity.func_70694_bm();
         if (heldItem != null && heldItem.func_77973_b() == ModItems.compoundBow) {
            ItemCompoundBow.setBroken(heldItem, true);
            entity.field_70170_p.func_72956_a(entity, "random.break", 0.8F, 0.8F + RAND.nextFloat() * 0.4F);
         }
      }

      return amount;
   }
}
