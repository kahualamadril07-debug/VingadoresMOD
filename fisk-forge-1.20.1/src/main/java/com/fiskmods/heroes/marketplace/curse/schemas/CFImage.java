package com.fiskmods.heroes.marketplace.curse.schemas;

import com.fiskmods.heroes.client.texture.CachedImage;
import com.fiskmods.heroes.client.texture.ThreadCachedImage;
import net.minecraft.resources.ResourceLocation;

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
      return new ResourceLocation(domain, "curse/" + this.modId + "/" + this.id + (thumbnail ? "-thumb.png" : ".png"));
   }

   public CachedImage load(String domain, boolean thumbnail) {
      return ThreadCachedImage.getOrLoad(this.getLocation(domain, thumbnail), thumbnail ? this.thumbnailUrl : this.url);
   }
}
