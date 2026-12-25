package com.fiskmods.heroes.common.fabricator;

import com.fiskmods.heroes.FiskHeroes;
import com.fiskmods.heroes.common.BackupMap;
import com.fiskmods.heroes.pack.IRestorableRegistry;
import com.fiskmods.heroes.pack.ReloadContainer;
import java.util.Collection;
import java.util.Map;

/** Port fiel de FabricatorRegistry (1.7.10): registro restaurável dos nós do fabricador — lógica original integral. */
public enum FabricatorRegistry implements IRestorableRegistry {
   INSTANCE;

   private final BackupMap<String, FabricatorNode> nodes = new BackupMap<>();

   FabricatorRegistry() {
   }

   public static FabricatorNode get(String key) {
      return INSTANCE.nodes.get(FiskHeroes.namespace(key));
   }

   public static Collection<FabricatorNode> nodes() {
      return INSTANCE.nodes.values();
   }

   public static Map<String, FabricatorNode> map() {
      return INSTANCE.nodes;
   }

   @Override
   public void inject(ReloadContainer reload) {
      reload.fabricatorNodes.forEach((k, v) -> {
         v.register(k);
         this.nodes.put(k.toString(), v);
      });
   }

   @Override
   public void reset() {
      this.nodes.reset();
   }

   @Override
   public void restore() {
      this.nodes.restore();
   }
}
