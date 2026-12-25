package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.network.MessageData;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.fiskmods.heroes.common.compat.SubscribeEvent;
import com.fiskmods.heroes.common.compat.event.TickEvent.Phase;
import com.fiskmods.heroes.common.compat.event.TickEvent.WorldTickEvent;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map.Entry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import com.fiskmods.heroes.common.compat.living.LivingDeathEvent;
import com.fiskmods.heroes.common.compat.event.LivingEvent.LivingUpdateEvent;
import com.fiskmods.heroes.common.compat.player.PlayerEvent.StartTracking;

public enum DataEventHandler {
   INSTANCE;

   private Multimap<ServerPlayer, Entity> tracking = HashMultimap.create();

   DataEventHandler() {
   }

   @SubscribeEvent
   public void onStartTracking(StartTracking event) {
      if (event.entityPlayer != null && !event.entityPlayer.level.isClientSide && event.target instanceof IDataHolder) {
         this.tracking.put((ServerPlayer)event.entityPlayer, event.target);
      }
   }

   @SubscribeEvent
   public void onWorldTick(WorldTickEvent event) {
      if (event.phase == Phase.END && event.side.isServer() && !this.tracking.isEmpty()) {
         for (Entry<ServerPlayer, Collection<Entity>> e : new HashSet(this.tracking.asMap().entrySet())) {
            e.getValue().forEach(t -> SHNetworkManager.wrapper.sendTo(new MessageData.Broadcast(t), e.getKey()));
            this.tracking.removeAll(e.getKey());
         }
      }
   }

   @SubscribeEvent
   public void onLivingDeath(LivingDeathEvent event) {
      if (DataVar.isTracking(event.entity)) {
         DataVar.onDeath(event.entity);
      }
   }

   @SubscribeEvent
   public void aiStep(LivingUpdateEvent event) {
      if (DataVar.isTracking(event.entity) && !(event.entity instanceof Player)) {
         DataVar.onUpdate(event.entity);
      }
   }
}
