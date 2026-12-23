package com.fiskmods.heroes.client.gui.heropacks;

import com.google.common.util.concurrent.ThreadFactoryBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

public class PackDiscoveryThread extends Thread {
   private final ExecutorService executor = Executors.newFixedThreadPool(
      2, new ThreadFactoryBuilder().setNameFormat("fiskheroes-heropack-discovery").setDaemon(true).build()
   );
   private final GuiScreenHeroPacks parent;
   private final List<PackSource> sources = new ArrayList<>();
   private final AtomicBoolean needsUpdate = new AtomicBoolean();
   private boolean halted;

   public PackDiscoveryThread(GuiScreenHeroPacks parent) {
      super("heropack-discovery");
      this.parent = parent;
   }

   public void addSource(PackSource source) {
      synchronized (this.sources) {
         this.sources.add(source);
      }
   }

   public void halt() {
      this.halted = true;
   }

   public void markDirty() {
      this.needsUpdate.set(true);
   }

   @Override
   public void run() {
      while (!this.halted) {
         synchronized (this.sources) {
            this.sources.forEach(t -> t.update(this.executor, this::markDirty));
         }

         if (this.needsUpdate.getAndSet(false)) {
            this.updatePacks();
            this.updateDomains();
         }
      }

      this.executor.shutdown();
   }

   private void updatePacks() {
      this.parent.availableList.clear();
      this.parent.selectedList.clear();
      synchronized (this.sources) {
         this.sources.forEach(t -> t.addToList(this.parent));
      }

      this.parent.availableList.sort(null);
      this.parent.selectedList.add(new HeroPackListEntryDefault(this.parent));
   }

   private void updateDomains() {
      synchronized (this.parent.selectedDomains) {
         this.parent.selectedDomains.clear();
         synchronized (this.parent.selectedList) {
            for (HeroPackListEntry e : this.parent.selectedList) {
               String domain = e.packInfo.getDomain();
               if (domain != null && !e.isDisabled()) {
                  this.parent.selectedDomains.add(domain);
               }
            }
         }
      }
   }
}
