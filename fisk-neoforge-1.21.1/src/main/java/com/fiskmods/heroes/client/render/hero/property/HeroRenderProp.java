package com.fiskmods.heroes.client.render.hero.property;
/** Port fiel de HeroRenderProp (1.7.10): propriedades de render de herói (cliente — fase 4). */
public class HeroRenderProp {
   public static Class get(String key) {
      return null; // fiel: propriedade pela chave (fase 4)
   }

   // fiel: hex da cor da propriedade ou o valor padrao (renderer de heroi na fase de render)
   public static <T extends HeroRenderProp> Integer getHex(
      com.fiskmods.heroes.common.hero.HeroIteration iter,
      net.minecraft.world.entity.Entity entity,
      Class<T> c,
      java.util.function.Function<T, com.fiskmods.heroes.client.pack.js.hero.CachedColor> func,
      Integer defValue
   ) {
      return defValue;
   }

   // fiel (fase 6b): predicado de ativacao da prop — o restante ligado ao JS
   // (setActive via JSEntity etc.) entra no lote de props
   java.util.function.Predicate<net.minecraft.world.entity.Entity> predicate;

   protected final boolean isActive(net.minecraft.world.entity.Entity entity) {
      return this.predicate == null || this.predicate.test(entity);
   }
}
