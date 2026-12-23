package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.common.network.MessageWebRappel;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.util.SHHelper;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import java.util.function.IntConsumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class ModifierWebSwinging extends Modifier {
   public static final String KEY = "WEB_SWINGING";

   public ModifierWebSwinging() {
      this.setIcon(new ModifierIcon(t -> Vars.WEB_SWINGING.get(t), 7, 0));
   }

   @Override
   public IntConsumer onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry) {
      return Vars.WEB_RAPPEL_TIMER.get(player) >= 1.0F ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(EntityPlayer player, Hero hero, ModifierEntry entry, int scroll) {
      Entity e = player.field_70170_p.func_73045_a(Vars.WEB_ROPE_ID.get(player));
      if (e instanceof EntityWebRope && ((EntityWebRope)e).rappel(scroll)) {
         SHNetworkManager.wrapper.sendToServer(new MessageWebRappel(e.func_145782_y(), scroll));
      }
   }

   @Override
   public void onUpdate(EntityLivingBase entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         int id = Vars.WEB_ROPE_ID.get(entity);
         boolean attached = false;
         boolean swinging = false;
         boolean rappelling = false;
         Entity e;
         if (!entity.field_70122_E && id > -1 && (e = entity.field_70170_p.func_73045_a(id)) instanceof EntityWebRope) {
            EntityWebRope rope = (EntityWebRope)e;
            attached = !rope.isDisconnected() && rope.hookedEntity == null;
            if ((swinging = attached && rope.field_70254_i && !rope.isPullWeb) && entity.func_70093_af()) {
               rappelling = Vars.WEB_RAPPEL_TIMER.get(entity) > 0.0F || rope.getShooterVelocity() < 0.05;
            }
         }

         if (!attached && (entity.field_70122_E || Vars.TICKS_SINCE_SWINGING.get(entity) != 0)) {
            Vars.TICKS_SINCE_SWINGING.incr(entity, (short)1);
         } else {
            Vars.TICKS_SINCE_SWINGING.set(entity, (short)0);
         }

         SHHelper.incr(Vars.WEB_SWINGING_TIMER, entity, 6.0F, swinging);
         SHHelper.incr(Vars.WEB_RAPPEL_TIMER, entity, 8.0F, rappelling);
         if (entity.field_70170_p.field_72995_K && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.WEB_SWINGING.set(entity, hero.isKeyPressed(entity, "WEB_SWINGING")).sync();
         }
      }
   }
}
