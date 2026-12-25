package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.util.function.HandledSupplier;
import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de IAssetSnooper (1.7.10): farejador de assets de heropack — lógica original integral. */
public interface IAssetSnooper {
   Pattern PATTERN = Pattern.compile("^assets\\/([a-z_0-9]+)\\/.+\\..+$");

   Map<ResourceLocation, HandledSupplier<InputStream, IOException>> getAssets();

   Set<String> getResourceDomains();

   default void storeData(ResourceLocation location, InputStream in) throws IOException {
      ByteArrayOutputStream out = new ByteArrayOutputStream();
      byte[] buffer = new byte[2048];
      int b = 0;
      while ((b = in.read(buffer)) > 0) {
         out.write(buffer, 0, b);
      }

      this.storeData(location, out.toByteArray());
   }

   default void storeData(ResourceLocation location, byte[] bytes) throws IOException {
      this.getAssets().put(location, () -> new BufferedInputStream(new ByteArrayInputStream(bytes)));
      this.getResourceDomains().add(location.getNamespace());
      HeroPackEngine.LOGGER.debug("Detecting HeroPack assets: {}", location);
   }

   default ResourceLocation toLocation(String domain, ZipEntry zipentry) {
      return ResourceLocation.fromNamespaceAndPath(domain, zipentry.getName().substring(("assets/" + domain).length() + 1));
   }
}
