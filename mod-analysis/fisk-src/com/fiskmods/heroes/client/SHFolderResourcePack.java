package com.fiskmods.heroes.client;

import com.fiskmods.heroes.pack.IHeroResourcePack;
import com.fiskmods.heroes.pack.JSHeroesResources;
import cpw.mods.fml.client.FMLFolderResourcePack;
import cpw.mods.fml.common.ModContainer;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import net.minecraft.util.ResourceLocation;

public class SHFolderResourcePack extends FMLFolderResourcePack implements IHeroResourcePack {
   private ResourceLocation prevLookup;

   public SHFolderResourcePack(ModContainer container) {
      super(container);
   }

   public InputStream func_110590_a(ResourceLocation location) throws IOException {
      this.prevLookup = null;
      return this.getInputStream(location, () -> super.func_110590_a(location));
   }

   public boolean func_110589_b(ResourceLocation location) {
      boolean flag = IHeroResourcePack.super.resourceExists(location);
      if (flag) {
         this.prevLookup = location;
         return true;
      }

      if (SHResourceHandler.INSTANCE.logWarnings
         && this.prevLookup != null
         && this.prevLookup.toString().equals(location + ".mcmeta")
         && !location.func_110623_a().endsWith("_n.png")
         && !location.func_110623_a().endsWith("_s.png")) {
         JSHeroesResources.warn(SHResourceHandler.getCurrentDomain(location.func_110624_b()), location);
      }

      this.prevLookup = location;
      return flag || super.func_110589_b(location);
   }

   public Set func_110587_b() {
      return this.getResourceDomains(super.func_110587_b());
   }
}
