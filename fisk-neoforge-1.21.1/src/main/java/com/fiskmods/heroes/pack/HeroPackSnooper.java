package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.pack.exception.HeroPackException;

import com.fiskmods.heroes.util.SaveHelper;
import com.fiskmods.heroes.util.function.HandledSupplier;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.io.IOUtils;

/** Port fiel de HeroPackSnooper (1.7.10): farejador de assets de heropack — lógica original integral. */
public class HeroPackSnooper extends AbstractHeroPackSerializer implements IAssetSnooper {
   private final Map<ResourceLocation, HandledSupplier<InputStream, IOException>> assets = new HashMap<>();
   private final Set<String> domains = new HashSet<>();

   public HeroPackSnooper() {
   }

   @Override
   public Map<ResourceLocation, HandledSupplier<InputStream, IOException>> getAssets() {
      return this.assets;
   }

   @Override
   public Set<String> getResourceDomains() {
      return this.domains;
   }

   @Override
   void putData(byte fileType, Object key, Object value) {
   }

   @Override
   void accept(String domain, ZipFile zip, ZipEntry zipentry) throws IOException {
      this.storeData(this.toLocation(domain, zipentry), zip.getInputStream(zipentry));
   }

   @Override
   void accept(String domain, File file) throws IOException {
      this.explore(domain, file, new File(file, "renderers/"));
      this.explore(domain, file, new File(file, "models/"));
      this.explore(domain, file, new File(file, "textures/"));
      this.explore(domain, file, new File(file, "events/sounds/"));
   }

   private void explore(String domain, File root, File file) throws IOException {
      if (file.isDirectory()) {
         File[] files = file.listFiles();
         if (files != null) {
            for (File file1 : files) {
               this.explore(domain, root, file1);
            }
         }
      } else if (file.isFile()) {
         String s = file.getPath().substring(root.getPath().length() + 1);
         s = s.replace(File.separatorChar, '/');
         this.storeData(ResourceLocation.fromNamespaceAndPath(domain, s), new FileInputStream(file));
      }
   }

   @Override
   public void toBytes(ByteBuf buf) throws IOException {
      buf.writeShort(this.assets.size());

      for (Entry<ResourceLocation, HandledSupplier<InputStream, IOException>> e : this.assets.entrySet()) {
         InputStream in = e.getValue().get();
         byte[] bytes = IOUtils.toByteArray(in);
         SaveHelper.writeUTF8String(buf, e.getKey().toString());
         buf.writeInt(bytes.length);
         buf.writeBytes(bytes);
         in.close();
      }
   }

   @Override
   public void fromBytes(ByteBuf buf) throws IOException {
      int size = buf.readShort();

      for (int i = 0; i < size; i++) {
         ResourceLocation location = ResourceLocation.parse(SaveHelper.readUTF8String(buf));
         this.storeData(location, buf.readBytes(buf.readInt()).array());
      }
   }

   @Override
   public int reload(ReloadContainer reload) throws HeroPackException {
      return 0;
   }
}
