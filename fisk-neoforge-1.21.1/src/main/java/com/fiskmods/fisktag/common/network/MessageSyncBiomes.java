package com.fiskmods.fisktag.common.network;

import com.fiskmods.heroes.common.network.AbstractMessage;
import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;

/** Port fiel de MessageSyncBiomes (fisktag 1.7.10): força o bioma dos chunks do mapa.
 *  NOTA (1.21.1): o biomeID byte do 1.7 vira ResourceKey<Biome> (namespace:path na rede);
 *  o biomeArray por byte vira o preenchimento das seções (PalettedContainer.fill) e o
 *  func_76630_e (markDirty) vira setUnsaved(true). */
public class MessageSyncBiomes extends AbstractMessage<MessageSyncBiomes> {
   private int minX;
   private int minZ;
   private int maxX;
   private int maxZ;
   private ResourceKey<Biome> biome;

   public MessageSyncBiomes() {
   }

   public MessageSyncBiomes(int minX, int minZ, int maxX, int maxZ, ResourceKey<Biome> biome) {
      this.minX = minX;
      this.minZ = minZ;
      this.maxX = maxX;
      this.maxZ = maxZ;
      this.biome = biome;
   }

   public void fromBytes(ByteBuf buf) {
      this.minX = buf.readInt();
      this.minZ = buf.readInt();
      this.maxX = buf.readInt();
      this.maxZ = buf.readInt();
      this.biome = ResourceKey.create(Registries.BIOME, ResourceLocation.parse(SaveHelper.readUTF8String(buf)));
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.minX);
      buf.writeInt(this.minZ);
      buf.writeInt(this.maxX);
      buf.writeInt(this.maxZ);
      SaveHelper.writeUTF8String(buf, this.biome.location().toString());
   }

   @Override
   public void receive() {
      set(this.getWorld(), this.minX, this.minZ, this.maxX, this.maxZ, this.biome);
   }

   public static void set(Level world, int minX, int minZ, int maxX, int maxZ, ResourceKey<Biome> biome) {
      Holder<Biome> holder = world.registryAccess().registryOrThrow(Registries.BIOME).getHolder(biome).orElse(null);
      if (holder == null) {
         return;
      }

      for (int i = minX; i <= maxX; i++) {
         for (int j = minZ; j <= maxZ; j++) {
            LevelChunk c = world.getChunk(i, j);
            if (c != null) {
               for (LevelChunkSection section : c.getSections()) {
                  // NOTA (1.21.1): getBiomes() expoe a visao RO; a classe concreta PalettedContainer
                  // nao tem fill no 1.21.1 — preenche por coordenada via set (paleta unica apos o 1o set)
                  net.minecraft.world.level.chunk.PalettedContainer<Holder<Biome>> biomes =
                     (net.minecraft.world.level.chunk.PalettedContainer<Holder<Biome>>)section.getBiomes();
                  for (int x = 0; x < 16; x++) {
                     for (int y = 0; y < 16; y++) {
                        for (int z = 0; z < 16; z++) {
                           biomes.set(x, y, z, holder);
                        }
                     }
                  }
               }

               c.setUnsaved(true);
            }
         }
      }
   }
}
