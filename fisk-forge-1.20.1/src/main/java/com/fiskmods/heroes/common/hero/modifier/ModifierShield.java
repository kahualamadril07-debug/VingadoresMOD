package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.entity.LivingEntity;

public class ModifierShield extends Modifier {
   public static final String KEY = "SHIELD";

   public ModifierShield() {
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END) {
         if (enabled && entity.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(entity)) {
            boolean flag = Minecraft.getMinecraft().gameSettings.keyBindUseItem.getIsKeyPressed();
            if (!entry.get(PowerProperty.IS_TOGGLE)) {
               flag = hero.isKeyPressed(entity, "SHIELD");
               Vars.SHIELD.set(entity, flag).sync();
            }

            Vars.SHIELD_BLOCKING.set(entity, flag).sync();
         }

         SHHelper.incr(Vars.SHIELD_TIMER, entity, 10.0F, Vars.SHIELD.get(entity));
         SHHelper.incr(Vars.SHIELD_BLOCKING_TIMER, entity, 5.0F, Vars.SHIELD_BLOCKING.get(entity));
      }
   }
}
