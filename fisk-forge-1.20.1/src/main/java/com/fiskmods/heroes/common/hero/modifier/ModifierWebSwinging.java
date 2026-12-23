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
import net.minecraftforge.event.TickEvent.Phase;
import java.util.function.IntConsumer;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;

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
      Entity e = player.worldObj.getEntityByID(Vars.WEB_ROPE_ID.get(player));
      if (e instanceof EntityWebRope && ((EntityWebRope)e).rappel(scroll)) {
         SHNetworkManager.wrapper.sendToServer(new MessageWebRappel(e.getEntityId(), scroll));
      }
   }

   @Override
   public void onUpdate(LivingEntity entity, Hero hero, ModifierEntry entry, Phase phase, boolean enabled) {
      if (phase == Phase.END && enabled) {
         int id = Vars.WEB_ROPE_ID.get(entity);
         boolean attached = false;
         boolean swinging = false;
         boolean rappelling = false;
         Entity e;
         if (!entity.onGround && id > -1 && (e = entity.worldObj.getEntityByID(id)) instanceof EntityWebRope) {
            EntityWebRope rope = (EntityWebRope)e;
            attached = !rope.isDisconnected() && rope.hookedEntity == null;
            if ((swinging = attached && rope.inGround && !rope.isPullWeb) && entity.isSneaking()) {
               rappelling = Vars.WEB_RAPPEL_TIMER.get(entity) > 0.0F || rope.getShooterVelocity() < 0.05;
            }
         }

         if (!attached && (entity.onGround || Vars.TICKS_SINCE_SWINGING.get(entity) != 0)) {
            Vars.TICKS_SINCE_SWINGING.incr(entity, (short)1);
         } else {
            Vars.TICKS_SINCE_SWINGING.set(entity, (short)0);
         }

         SHHelper.incr(Vars.WEB_SWINGING_TIMER, entity, 6.0F, swinging);
         SHHelper.incr(Vars.WEB_RAPPEL_TIMER, entity, 8.0F, rappelling);
         if (entity.worldObj.isRemote && FiskHeroes.proxy.isClientPlayer(entity) && !entry.get(PowerProperty.IS_TOGGLE)) {
            Vars.WEB_SWINGING.set(entity, hero.isKeyPressed(entity, "WEB_SWINGING")).sync();
         }
      }
   }
}
