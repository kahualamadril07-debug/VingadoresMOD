package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.util.function.HandledSupplier;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de IHeroResourcePack (1.7.10): recursos de heropack — lógica original integral. */
public interface IHeroResourcePack {
   default InputStream getInputStream(ResourceLocation location, HandledSupplier<InputStream, IOException> supplier) throws IOException {
      if (HeroPackEngine.INSTANCE.packResources != null && HeroPackEngine.INSTANCE.packResources.getAssets().containsKey(location)) {
         return HeroPackEngine.INSTANCE.packResources.getAssets().get(location).get();
      } else {
         return HeroPackEngine.INSTANCE.soundIndexMap != null && HeroPackEngine.INSTANCE.soundIndexMap.resourceExists(location)
            ? HeroPackEngine.INSTANCE.soundIndexMap.getInputStream(location)
            : supplier.get();
      }
   }

   default boolean resourceExists(ResourceLocation location) {
      return HeroPackEngine.INSTANCE.packResources != null && HeroPackEngine.INSTANCE.packResources.getAssets().containsKey(location)
         || HeroPackEngine.INSTANCE.soundIndexMap != null && HeroPackEngine.INSTANCE.soundIndexMap.resourceExists(location);
   }

   default Set getResourceDomains(Set domains) {
      if (HeroPackEngine.INSTANCE.packResources != null) {
         Set set = new HashSet<>(HeroPackEngine.INSTANCE.packResources.getResourceDomains());
         if (HeroPackEngine.INSTANCE.soundIndexMap != null) {
            set.addAll(HeroPackEngine.INSTANCE.soundIndexMap.getResourceDomains());
         }

         if (domains != null) {
            set.addAll(domains);
         }

         return set;
      } else {
         return domains;
      }
   }
}
