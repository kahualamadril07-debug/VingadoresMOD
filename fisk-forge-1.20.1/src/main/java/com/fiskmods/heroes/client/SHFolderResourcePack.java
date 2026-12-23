package com.fiskmods.heroes.client;

import com.fiskmods.heroes.pack.IHeroResourcePack;
import com.fiskmods.heroes.pack.JSHeroesResources;
import net.minecraftforge.fml.client.FMLFolderResourcePack;
import net.minecraftforge.fml.common.ModContainer;
import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;

public class SHFolderResourcePack extends FMLFolderResourcePack implements IHeroResourcePack {
   private ResourceLocation prevLookup;

   public SHFolderResourcePack(ModContainer container) {
      super(container);
   }

   public InputStream getInputStream(ResourceLocation location) throws IOException {
      this.prevLookup = null;
      return this.getInputStream(location, () -> super.getInputStream(location));
   }

   public boolean resourceExists(ResourceLocation location) {
      boolean flag = IHeroResourcePack.super.resourceExists(location);
      if (flag) {
         this.prevLookup = location;
         return true;
      }

      if (SHResourceHandler.INSTANCE.logWarnings
         && this.prevLookup != null
         && this.prevLookup.toString().equals(location + ".mcmeta")
         && !location.getResourcePath().endsWith("_n.png")
         && !location.getResourcePath().endsWith("_s.png")) {
         JSHeroesResources.warn(SHResourceHandler.getCurrentDomain(location.getResourceDomain()), location);
      }

      this.prevLookup = location;
      return flag || super.resourceExists(location);
   }

   public Set getResourceDomains() {
      return this.getResourceDomains(super.getResourceDomains());
   }
}
