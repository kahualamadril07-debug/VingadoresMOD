package com.fiskmods.heroes.pack;

import com.fiskmods.heroes.pack.exception.HeroPackException;

import com.fiskmods.heroes.common.damage.type.DamageTypeRegistry;
import com.fiskmods.heroes.util.FileHelper;
import com.fiskmods.heroes.util.function.HandledSupplier;
import io.netty.buffer.ByteBuf;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import net.minecraft.resources.ResourceLocation;

/** Port fiel de HeroPackSerializer (1.7.10): serializador de heropack (rede) — lógica original integral. */
public class HeroPackSerializer extends AbstractHeroPackSerializer implements IAssetSnooper {
   public final HeroPackSnooper snooper;
   private Map<Object, Object>[] data = new Map[9];
   private int nextId = -1;

   public HeroPackSerializer(HeroPackSnooper snooper) {
      this.snooper = snooper;
   }

   public HeroPackSerializer() {
      this(new HeroPackSnooper());
   }

   @Override
   void putData(byte fileType, Object key, Object value) {
      if (this.data[fileType] == null) {
         this.data[fileType] = new HashMap<>();
      }

      if (key == null) {
         key = ++this.nextId;
      }

      this.data[fileType].put(key, value);
   }

   @Override
   void accept(String domain, ZipFile zip, ZipEntry zipentry) throws IOException {
      this.snooper.accept(domain, zip, zipentry);
   }

   @Override
   void accept(String domain, File file) throws IOException {
      this.snooper.accept(domain, file);
   }

   @Override
   public void toBytes(ByteBuf buf) throws IOException {
      this.snooper.toBytes(buf);
      buf.writeBytes(FileHelper.compress(HeroPack.GSON.toJson(this.data), StandardCharsets.UTF_8));
   }

   @Override
   public void fromBytes(ByteBuf buf) throws IOException {
      this.snooper.fromBytes(buf);
      byte[] bytes = new byte[buf.readableBytes()];
      buf.readBytes(bytes);
      this.data = (Map<Object, Object>[])HeroPack.GSON.fromJson(FileHelper.decompress(bytes, StandardCharsets.UTF_8), Map[].class);
   }

   @Override
   public int reload(ReloadContainer reload) throws HeroPackException {
      if (this.data[0] == null) {
         return 0;
      }

      for (Entry e : this.data[0].entrySet()) {
         Map map = (Map)HeroPack.GSON.fromJson(String.valueOf(e.getValue()), Map.class);
         String domain = String.valueOf(map.get("domain"));
         Object obj = map.get("alts");
         if (obj instanceof Map) {
            reload.processIterations((Map<?, ?>)obj, domain);
         }

         obj = map.get("remap");
         if (obj instanceof Map) {
            reload.remaps.putAll((Map<?, ?>)obj);
         }

         obj = map.get("dataVars");
         if (obj instanceof Map) {
            reload.processDataVars((Map<?, ?>)obj, domain);
         }

         obj = map.get("damageTypes");
         if (obj instanceof Map) {
            DamageTypeRegistry.INSTANCE.process((Map<?, ?>)obj);
         }

         obj = map.get("sounds");
         if (obj instanceof Map) {
            reload.sounds.put(domain, new PackSounds(domain, (Map)obj));
         }

         reload.packs
            .put(
               domain,
               new PackReference(
                  null, domain, String.valueOf(map.get("name")), map.containsKey("watermark") ? String.valueOf(map.get("watermark")) : null, false, false
               )
            );
      }

      for (IHeroPackObjectLoader loader : AbstractHeroPackSerializer.LOADERS) {
         if (loader != null && this.data[loader.index()] != null) {
            for (Entry e : this.data[loader.index()].entrySet()) {
               ResourceLocation id = ResourceLocation.parse(String.valueOf(e.getKey()));
               String raw = String.valueOf(e.getValue());
               HeroPackEngine.INSTANCE.currentDomain = id.getNamespace();

               try {
                  loader.load(reload, reload, id, raw);
               } catch (Exception e1) {
                  throw new HeroPackException("Client-side loading " + loader.name() + " " + id + " failed!", e1);
               }
            }
         }
      }

      return this.data[0].size();
   }

   @Override
   public Map<ResourceLocation, HandledSupplier<InputStream, IOException>> getAssets() {
      return this.snooper.getAssets();
   }

   @Override
   public Set<String> getResourceDomains() {
      return this.snooper.getResourceDomains();
   }
}
