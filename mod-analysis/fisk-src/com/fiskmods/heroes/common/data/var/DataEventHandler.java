package com.fiskmods.heroes.common.data.var;

import com.fiskmods.heroes.common.data.IDataHolder;
import com.fiskmods.heroes.common.network.MessageData;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.common.gameevent.TickEvent.WorldTickEvent;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent.LivingUpdateEvent;
import net.minecraftforge.event.entity.player.PlayerEvent.StartTracking;

public enum DataEventHandler {
   INSTANCE;

   private Multimap<EntityPlayerMP, Entity> tracking = HashMultimap.create();

   DataEventHandler() {
   }

   @SubscribeEvent
   public void onStartTracking(StartTracking event) {
      if (event.entityPlayer != null && !event.entityPlayer.field_70170_p.field_72995_K && event.target instanceof IDataHolder) {
         this.tracking.put((EntityPlayerMP)event.entityPlayer, event.target);
      }
   }

   @SubscribeEvent
   public void onWorldTick(WorldTickEvent event) {
      if (event.phase == Phase.END && event.side.isServer() && !this.tracking.isEmpty()) {
         for (Entry<EntityPlayerMP, Collection<Entity>> e : new HashSet(this.tracking.asMap().entrySet())) {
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
      if (DataVar.isTracking(event.entity) && !(event.entity instanceof EntityPlayer)) {
         DataVar.onUpdate(event.entity);
      }
   }
}
