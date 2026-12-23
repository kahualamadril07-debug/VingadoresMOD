package com.fiskmods.heroes.client.pack.json.sound;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.client.SHResourceHandler;
import com.fiskmods.heroes.common.Pair;
import com.fiskmods.heroes.common.hero.HeroIteration;
import com.fiskmods.heroes.common.hero.HeroTracker;
import com.fiskmods.heroes.pack.SoundRange;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.sounds.SoundHandler;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.level.Level;

@SideOnly(Side.CLIENT)
public class SoundDispatcherClient extends SoundDispatcher {
   private static final Map<String, JsonSound> CACHE = new HashMap<>();
   private final Map<SoundTrigger, SoundDispatcherClient.SoundMap> soundEvents = new EnumMap<>(SoundTrigger.class);

   public SoundDispatcherClient() {
   }

   @Override
   public void addTriggerOverride(String key, SoundTrigger trigger, Set<String> paths) {
      super.addTriggerOverride(key, trigger, paths);
      SoundDispatcherClient.SoundMap map = this.soundEvents.computeIfAbsent(trigger, k -> new SoundDispatcherClient.SoundMap());
      this.addTrigger(map.soundOverrides.computeIfAbsent(key, k -> new HashMap<>()), paths);
   }

   @Override
   protected void addTrigger(SoundTrigger trigger, Set<String> paths) {
      super.addTrigger(trigger, paths);
      SoundDispatcherClient.SoundMap map = this.soundEvents.computeIfAbsent(trigger, k -> new SoundDispatcherClient.SoundMap());
      this.addTrigger(map.sounds, paths);
   }

   private void addTrigger(Map<String, JsonSound> map, Set<String> paths) {
      for (String path : paths) {
         if (CACHE.containsKey(path)) {
            map.put(path, CACHE.get(path));
         }

         SHResourceHandler.listen(Pair.of(new ResourceLocation(path), t -> {
            map.put(path, t);
            CACHE.put(path, t);
         }));
      }
   }

   @Override
   protected void dispatch(Entity entity, SoundDispatchData data) {
      SoundDispatcherClient.SoundMap map = this.soundEvents.get(data.trigger);
      if (map != null) {
         SoundHandler soundHandler = Minecraft.getMinecraft().getSoundHandler();
         Map<String, SoundRange> rangeMap = this.getData(entity).getRangeMap(data.trigger);
         Object context = data.getContext(entity.worldObj);

         for (Entry<String, JsonSound> e : map.get(entity).entrySet()) {
            if (e.getValue().condition.shouldStart(entity, context)) {
               SoundRange range = rangeMap.getOrDefault(e.getKey(), SoundRange.DEFAULT);
               if ((FiskHeroes.proxy.isClientPlayer(entity) ? range.shouldSendToClient() : range.shouldSendToOthers()) && !(range.distance <= 0.0F)) {
                  if (e.getValue().delay > 0) {
                     soundHandler.playDelayedSound(
                        new MovingSoundEvent(entity, e.getValue(), context, range.distance, e.getValue().isStatic.booleanValue(), data.trigger.isBeam),
                        e.getValue().delay
                     );
                  } else {
                     soundHandler.playSound(
                        new MovingSoundEvent(entity, e.getValue(), context, range.distance, e.getValue().isStatic.booleanValue(), data.trigger.isBeam)
                     );
                  }
               }
            }
         }
      }
   }

   @Override
   protected void dispatch(Level world, double x, double y, double z, SoundDispatchData data) {
      SoundDispatcherClient.SoundMap map = this.soundEvents.get(data.trigger);
      if (map != null) {
         SoundHandler soundHandler = Minecraft.getMinecraft().getSoundHandler();
         Map<String, SoundRange> rangeMap = this.soundData.getRangeMap(data.trigger);
         Object context = data.getContext(world);

         for (Entry<String, JsonSound> e : map.sounds.entrySet()) {
            SoundRange range = rangeMap.getOrDefault(e.getKey(), SoundRange.DEFAULT);
            if (!(range.distance <= 0.0F)) {
               if (e.getValue().delay > 0) {
                  soundHandler.playDelayedSound(new MovingSoundEvent(x, y, z, e.getValue(), context, range.distance), e.getValue().delay);
               } else {
                  soundHandler.playSound(new MovingSoundEvent(x, y, z, e.getValue(), context, range.distance));
               }
            }
         }
      }
   }

   protected static class SoundMap {
      private final Map<String, Map<String, JsonSound>> soundOverrides = new HashMap<>();
      private final Map<String, JsonSound> sounds = new HashMap<>();

      protected SoundMap() {
      }

      public Map<String, JsonSound> get(Entity entity) {
         HeroIteration iter = HeroTracker.iter(entity);
         return iter != null && iter.soundProfile != null ? this.soundOverrides.getOrDefault(iter.soundProfile, this.sounds) : this.sounds;
      }
   }
}
