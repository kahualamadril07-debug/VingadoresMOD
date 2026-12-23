package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.pack.json.JsonHelper;
import com.fiskmods.heroes.common.data.var.Vars;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.common.network.MessageSoundDispatch;
import com.fiskmods.heroes.common.network.SHNetworkManager;
import com.fiskmods.heroes.pack.HeroPackEngine;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.PackSounds;
import com.fiskmods.heroes.pack.SoundRange;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.io.IOException;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class SoundDispatcher {
   public static final SoundDispatcher EMPTY = new SoundDispatcher.Empty();
   protected final Map<String, SoundDispatcher.SoundData> dataOverrides = new HashMap<>();
   protected final SoundDispatcher.SoundData soundData = new SoundDispatcher.SoundData();
   private final Set<SoundTrigger> triggers = EnumSet.noneOf(SoundTrigger.class);

   public SoundDispatcher() {
   }

   public SoundDispatcher load(Map<String, Set<String>> map) {
      for (Entry<String, Set<String>> e : map.entrySet()) {
         SoundTrigger trigger;
         try {
            trigger = SoundTrigger.valueOf(e.getKey());
         } catch (IllegalArgumentException e1) {
            HeroPackEngine.warnWithPath("Unknown sound event trigger '{}'", e.getKey());
            continue;
         }

         this.addTrigger(trigger, e.getValue());
      }

      return this;
   }

   public void addTriggerOverride(String key, SoundTrigger trigger, Set<String> paths) {
      SoundDispatcher.SoundData data = this.dataOverrides.computeIfAbsent(key, k -> new SoundDispatcher.SoundData());
      this.populateData(data, trigger, paths);
   }

   protected void addTrigger(SoundTrigger trigger, Set<String> paths) {
      this.triggers.add(trigger);
      this.populateData(this.soundData, trigger, paths);
   }

   private void populateData(SoundDispatcher.SoundData data, SoundTrigger trigger, Set<String> paths) {
      HeroPackLoader.INSTANCE.postInit(() -> {
         Map<String, SoundRange> map = data.getRangeMap(trigger);
         if (paths.isEmpty()) {
            data.syncRange.put(trigger, SoundRange.ZERO);
         } else {
            SoundRange range = null;

            for (String path : paths) {
               ResourceLocation location = new ResourceLocation(path);
               PackSounds sounds = HeroPackLoader.INSTANCE.getSounds(location.func_110624_b());
               SoundRange r;
               if (sounds != null && (r = sounds.range.get(location)) != null) {
                  range = range == null ? r : r.add(range);
                  map.put(path, r);
               } else {
                  range = range == null ? SoundRange.DEFAULT : SoundRange.DEFAULT.add(range);
               }
            }

            if (range != null) {
               data.syncRange.put(trigger, range);
            }
         }
      });
   }

   public boolean hasTrigger(SoundTrigger trigger) {
      return this.triggers.contains(trigger);
   }

   protected void dispatch(Entity entity, SoundDispatchData data) {
   }

   protected void dispatch(World world, double x, double y, double z, SoundDispatchData data) {
   }

   public void dispatchAtEntity(Entity entity, SoundTrigger trigger, IDispatchTarget target, boolean includeSender) {
      this.dispatchAtEntity(entity, new SoundDispatchData(includeSender, trigger, target));
   }

   public void dispatchAtEntity(Entity entity, SoundDispatchData data) {
      if (entity.field_70170_p.field_72995_K) {
         SoundRange range = this.getData(entity).getSyncRange(data.trigger);
         if (range.distance <= 0.0F) {
            return;
         }

         if (FiskHeroes.proxy.isClientPlayer(entity) ? range.shouldSendToClient() : range.shouldSendToOthers()) {
            this.dispatch(entity, data);
         }
      } else if (this.hasTrigger(data.trigger)) {
         SoundRange range = this.getData(entity).getSyncRange(data.trigger);
         if (range.distance <= 0.0F) {
            return;
         }

         boolean includeSender = data.shouldIncludeSender();
         boolean var7;
         MessageSoundDispatch message = new MessageSoundDispatch.AtEntity(entity, data.trigger, data.target, var7 = includeSender & range.shouldSendToClient());
         if (var7 && !range.shouldSendToOthers()) {
            if (entity instanceof EntityPlayerMP) {
               SHNetworkManager.wrapper.sendTo(message, (EntityPlayerMP)entity);
            }
         } else if (range.shouldIgnoreRange()) {
            SHNetworkManager.wrapper.sendToDimension(message, entity.field_71093_bK);
         } else {
            SHNetworkManager.wrapper
               .sendToAllAround(
                  message,
                  new TargetPoint(
                     entity.field_71093_bK, entity.field_70165_t, entity.field_70163_u, entity.field_70161_v, range.distance * Vars.SCALE.get(entity)
                  )
               );
         }
      }
   }

   public void dispatchAt(World world, double x, double y, double z, SoundTrigger trigger, IDispatchTarget target) {
      this.dispatchAt(world, x, y, z, target.dispatchData(trigger));
   }

   public void dispatchAt(World world, double x, double y, double z, SoundDispatchData data) {
      if (world.field_72995_K) {
         SoundRange range = this.soundData.getSyncRange(data.trigger);
         if (range.distance <= 0.0F) {
            return;
         }

         this.dispatch(world, x, y, z, data);
      } else if (this.hasTrigger(data.trigger)) {
         SoundRange range = this.soundData.getSyncRange(data.trigger);
         if (range.distance <= 0.0F) {
            return;
         }

         MessageSoundDispatch message = new MessageSoundDispatch.AtPos(x, y, z, data);
         SHNetworkManager.wrapper.sendToAllAround(message, new TargetPoint(world.field_73011_w.field_76574_g, x, y, z, range.distance));
      }
   }

   public void broadcastAtEntity(Entity entity, SoundTrigger trigger, IDispatchTarget target) {
      this.broadcastAtEntity(entity, target.dispatchData(trigger));
   }

   public void broadcastAtEntity(Entity entity, SoundDispatchData data) {
      if (entity.field_70170_p.field_72995_K && this.hasTrigger(data.trigger)) {
         SoundRange range = this.getData(entity).getSyncRange(data.trigger);
         if (range.distance <= 0.0F) {
            return;
         }

         if (range.shouldSendToClient()) {
            this.dispatch(entity, data);
         }

         if (range.shouldSendToOthers()) {
            SHNetworkManager.wrapper.sendToServer(new MessageSoundDispatch.AtEntity(entity, data.excludeSender()));
         }
      }
   }

   protected SoundDispatcher.SoundData getData(Entity entity) {
      HeroIteration iter = HeroTracker.iter(entity);
      return iter != null && iter.soundProfile != null ? this.dataOverrides.getOrDefault(iter.soundProfile, this.soundData) : this.soundData;
   }

   public static SoundDispatcher read(JsonReader in) throws IOException {
      if (in.peek() != JsonToken.BEGIN_OBJECT) {
         in.skipValue();
         return EMPTY;
      }

      Map<String, Set<String>> map = new HashMap<>();
      in.beginObject();

      while (in.hasNext()) {
         if (in.peek() == JsonToken.NAME) {
            String name = in.nextName();
            Set<String> set = JsonHelper.readStringSet(in, true);
            if (set != null) {
               map.put(name, set);
               continue;
            }
         }

         in.skipValue();
      }

      in.endObject();
      return FiskHeroes.proxy.createSoundDispatcher(map);
   }

   private static class Empty extends SoundDispatcher {
      private Empty() {
      }

      @Override
      public SoundDispatcher load(Map<String, Set<String>> map) {
         return this;
      }

      @Override
      protected void addTrigger(SoundTrigger trigger, Set<String> paths) {
      }

      @Override
      public boolean hasTrigger(SoundTrigger trigger) {
         return false;
      }

      @Override
      public void dispatch(Entity entity, SoundDispatchData data) {
      }

      @Override
      protected void dispatch(World world, double x, double y, double z, SoundDispatchData data) {
      }

      @Override
      public void dispatchAtEntity(Entity entity, SoundTrigger trigger, IDispatchTarget target, boolean includeSender) {
      }

      @Override
      public void dispatchAtEntity(Entity entity, SoundDispatchData data) {
      }

      @Override
      public void dispatchAt(World world, double x, double y, double z, SoundTrigger trigger, IDispatchTarget target) {
      }

      @Override
      public void dispatchAt(World world, double x, double y, double z, SoundDispatchData data) {
      }

      @Override
      public void broadcastAtEntity(Entity entity, SoundTrigger trigger, IDispatchTarget target) {
      }

      @Override
      public void broadcastAtEntity(Entity entity, SoundDispatchData data) {
      }
   }

   protected static class SoundData {
      protected final Map<SoundTrigger, Map<String, SoundRange>> soundRange = new EnumMap<>(SoundTrigger.class);
      protected final Map<SoundTrigger, SoundRange> syncRange = new EnumMap<>(SoundTrigger.class);

      protected SoundData() {
      }

      protected Map<String, SoundRange> getRangeMap(SoundTrigger trigger) {
         return this.soundRange.computeIfAbsent(trigger, k -> new HashMap<>());
      }

      protected SoundRange getSyncRange(SoundTrigger trigger) {
         return this.syncRange.getOrDefault(trigger, SoundRange.DEFAULT);
      }
   }
}
