package com.fiskmods.heroes.common.hero.modifier;

import com.fiskmods.heroes.common.TickPhase;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.entity.projectile.EntityWebRope;
import com.fiskmods.heroes.common.hero.Hero;
import com.fiskmods.heroes.common.hero.power.ModifierEntry;
import com.fiskmods.heroes.common.hero.power.PowerProperty;
import com.fiskmods.heroes.util.SHHelper;
import java.util.function.IntConsumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/** Port fiel de ModifierWebSwinging (1.7.10): balançar de teia (Homem-Aranha) — lógica original integral (rede na fase 7). */
public class ModifierWebSwinging extends Modifier {
   public static final String KEY = "WEB_SWINGING";

   public ModifierWebSwinging() {
      this.setIcon(new ModifierIcon(t -> Vars.WEB_SWINGING.get(t), 7, 0));
   }

   @Override
   public IntConsumer onScrollWheel(Player player, Hero hero, ModifierEntry entry) {
      return Vars.WEB_RAPPEL_TIMER.get(player) >= 1.0F ? i -> this.onScrollWheel(player, hero, entry, i) : null;
   }

   public void onScrollWheel(Player player, Hero hero, ModifierEntry entry, int scroll) {
      Entity e = player.level().getEntity(Vars.WEB_ROPE_ID.get(player));
      if (e instanceof EntityWebRope rope && rope.rappel(scroll)) {
         com.fiskmods.heroes.common.network.SHNetworkManager.wrapper.sendToServer(new com.fiskmods.heroes.common.network.MessageWebRappel(e.getId(), scroll));
      }
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, TickPhase phase, boolean enabled) {
      if (phase == TickPhase.END && enabled) {
         int id = Vars.WEB_ROPE_ID.get(entity);
         boolean attached = false;
         boolean swinging = false;
         boolean rappelling = false;
         Entity e;
         if (!entity.onGround() && id > -1 && (e = entity.level().getEntity(id)) instanceof EntityWebRope rope) {
            attached = !rope.isDisconnected() && rope.hookedEntity == null;
            if ((swinging = attached && rope.horizontalCollision && !rope.isPullWeb) && entity.isCrouching()) {
               rappelling = Vars.WEB_RAPPEL_TIMER.get(entity) > 0.0F || rope.getShooterVelocity() < 0.05;
            }
         }

         if (!attached && (entity.onGround() || Vars.TICKS_SINCE_SWINGING.get(entity) != 0)) {
            Vars.TICKS_SINCE_SWINGING.incr(entity, (short)1);
         } else {
            Vars.TICKS_SINCE_SWINGING.set(entity, (short)0);
         }

         SHHelper.incr(Vars.WEB_SWINGING_TIMER, entity, 6.0F, swinging);
         SHHelper.incr(Vars.WEB_RAPPEL_TIMER, entity, 8.0F, rappelling);
         if (entity.level().isClientSide() && !entry.get(PowerProperty.IS_TOGGLE)) {
            // fiel: tecla WEB_SWINGING do jogador local — cliente na fase 4
         }
      }
   }
}
