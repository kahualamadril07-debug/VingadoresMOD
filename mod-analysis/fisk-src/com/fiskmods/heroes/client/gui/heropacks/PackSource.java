package com.fiskmods.heroes.client.gui.heropacks;

import com.fiskmods.heroes.pack.AbstractHeroPackInfo;
import com.fiskmods.heroes.pack.HeroPackInfo;
import com.fiskmods.heroes.pack.HeroPackLoader;
import com.fiskmods.heroes.pack.exception.HeroPackMinVersionException;
import com.fiskmods.heroes.pack.exception.HeroPackVersionException;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.function.BiFunction;

public class PackSource {
   private final Map<File, AbstractHeroPackInfo> packs = Collections.synchronizedMap(new HashMap<>());
   private final BiFunction<GuiScreenHeroPacks, AbstractHeroPackInfo, HeroPackListEntry> factory;
   private final File directory;
   private final boolean selected;
   private final Set<File> threads = Collections.synchronizedSet(new HashSet<>());
   private final List<Runnable> updates = new ArrayList<>();
   private final GuiScreenHeroPacks parent;

   public PackSource(GuiScreenHeroPacks parent, File dir, boolean selected, BiFunction<GuiScreenHeroPacks, AbstractHeroPackInfo, HeroPackListEntry> factory) {
      this.parent = parent;
      this.directory = dir;
      this.selected = selected;
      this.factory = factory;
   }

   public PackSource updateAndThen(Runnable execute) {
      synchronized (this.updates) {
         this.updates.add(execute);
         return this;
      }
   }

   public Map<File, AbstractHeroPackInfo> packs() {
      return this.packs;
   }

   public Set<File> keySet() {
      return this.packs.keySet();
   }

   public Collection<AbstractHeroPackInfo> values() {
      return this.packs.values();
   }

   public List<HeroPackListEntry> getList(GuiScreenHeroPacks screen) {
      return this.selected ? screen.selectedList : screen.availableList;
   }

   public void addToList(GuiScreenHeroPacks screen) {
      List<HeroPackListEntry> list = this.getList(screen);
      this.values().stream().map(t -> this.factory.apply(screen, t)).sorted().forEach(list::add);
   }

   public void update(ExecutorService executor, Runnable markDirty) {
      synchronized (HeroPackLoader.FILE_LOCK) {
         synchronized (this.packs) {
            if (this.packs.entrySet().removeIf(t -> !t.getKey().exists())) {
               markDirty.run();
            }
         }

         this.discover(executor, markDirty);
         if (this.threads.size() == 0) {
            synchronized (this.updates) {
               Iterator<Runnable> iter = this.updates.iterator();

               Runnable r;
               while (iter.hasNext() && (r = iter.next()) != null) {
                  r.run();
                  iter.remove();
               }
            }
         }
      }
   }

   private void discover(ExecutorService executor, Runnable markDirty) {
      if (this.directory.isDirectory() || this.directory.mkdirs()) {
         File[] files = this.directory.listFiles(HeroPackInfo.PACK_FILTER);
         if (files != null) {
            List<File> list = new ArrayList<>(Arrays.asList(files));
            list.sort(null);

            for (File file : files) {
               HeroPackInfo pack = new HeroPackInfo(file, true);
               if (pack.isValid() && !this.packs.containsKey(file) && !this.threads.contains(file)) {
                  this.threads.add(file);
                  executor.submit(() -> this.readPack(pack, file, markDirty));
               }
            }
         }
      }
   }

   private void readPack(HeroPackInfo pack, File file, Runnable markDirty) {
      try {
         synchronized (HeroPackLoader.FILE_LOCK) {
            if (!pack.discover(null)) {
               this.packs.put(file, new HeroPackInvalid(file));
               return;
            }

            this.packs.put(file, pack);
         }
      } catch (HeroPackVersionException e) {
         this.packs.put(file, new HeroPackOutdated(file, e));
         return;
      } catch (HeroPackMinVersionException e) {
         this.packs.put(file, new HeroPackTooNew(file, e));
         return;
      } catch (Exception e) {
         this.packs.put(file, new HeroPackInvalid(file));
         GuiScreenHeroPacks.LOGGER.error("Unable to read HeroPack " + file.getName(), e);
         return;
      } finally {
         markDirty.run();
         this.threads.remove(file);
      }
   }
}
