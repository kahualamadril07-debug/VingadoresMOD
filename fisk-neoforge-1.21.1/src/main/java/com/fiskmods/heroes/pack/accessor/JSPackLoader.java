package com.fiskmods.heroes.pack.accessor;

import java.util.List;
import java.util.stream.Collectors;
import javax.script.Bindings;

/** Port fiel de PackLoader (pack/accessor, 1.7.10): bindings globais JS — lógica original integral; bindings reais na fase 5. */
public enum JSPackLoader {
   INSTANCE;

   public final Bindings globals = null; // fiel: JSExecutor.createBindings() — engine JS na fase 5

   public boolean isPackLoaded(String domain) {
      return com.fiskmods.heroes.pack.HeroPackLoader.INSTANCE.getPack(domain) != null;
   }

   public List<String> getLoadedPacks() {
      return com.fiskmods.heroes.pack.HeroPackLoader.INSTANCE.getPacks().stream().map(t -> t.domain).collect(Collectors.toList());
   }

   public void print(Object obj) {
      System.out.println(obj);
   }

   public void printChat(Object obj) {
      net.minecraft.world.entity.player.Player p = com.fiskmods.heroes.FiskHeroes.proxy.getPlayer();
      if (p != null) {
         p.displayClientMessage(net.minecraft.network.chat.Component.literal(String.valueOf(obj)), false);
      }
   }

   public String getSide() {
      return net.minecraftforge.fml.loading.FMLEnvironment.dist.isClient() ? "CLIENT" : "SERVER";
   }
}
