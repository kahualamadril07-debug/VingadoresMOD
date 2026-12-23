package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.network.MessageData;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.event.TickEvent.WorldTickEvent;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map.Entry;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.StartTracking;

public enum DataEventHandler {
   INSTANCE;

   private Multimap<ServerPlayer, Entity> tracking = HashMultimap.create();

   DataEventHandler() {
   }

   @SubscribeEvent
   public void onStartTracking(StartTracking event) {
      if (event.entityPlayer != null && !event.entityPlayer.worldObj.isRemote && event.target instanceof IDataHolder) {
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
   public void onLivingUpdate(LivingUpdateEvent event) {
      if (DataVar.isTracking(event.entity) && !(event.entity instanceof Player)) {
         DataVar.onUpdate(event.entity);
      }
   }
}
