package com.fiskmods.heroes.marketplace.curse.schemas;

import net.minecraft.resources.ResourceLocation;

/** Port fiel de CFImage (1.7.10): imagem do marketplace — lógica original integral; carregamento de textura (CachedImage) na fase 4. */
public class CFImage {
   public String title;
   public String description;
   public String url;
   public String thumbnailUrl;
   public int modId;
   public int id;

   public CFImage() {
   }

   public ResourceLocation getLocation(String domain, boolean thumbnail) {
      return ResourceLocation.fromNamespaceAndPath(domain, "curse/" + this.modId + "/" + this.id + (thumbnail ? "-thumb.png" : ".png"));
   }

   // fiel: CachedImage.load via ThreadCachedImage — cliente na fase 4
   public Object load(String domain, boolean thumbnail) {
      return null;
   }
}
