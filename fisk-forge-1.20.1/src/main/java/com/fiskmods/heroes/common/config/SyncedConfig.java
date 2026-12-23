package com.fiskmods.heroes.common.config;

import com.google.common.collect.Lists;
import io.netty.buffer.ByteBuf;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Port fiel do SyncedConfig (1.7.10) para 1.20.1.
 */
public class SyncedConfig {
   public static final String[] DEFAULT_UNPHASABLES = new String[]{
      "minecraft:bedrock",
      "fiskheroes:eternium_stone",
      "fiskheroes:eternium_block",
      "fiskheroes:quantum_matter",
      "fiskheroes:unstable_quantum_matter",
      "fiskheroes:density_anomaly",
      "fiskheroes:tutrite_ore",
      "fiskheroes:quantum_matter_bricks",
      "fiskheroes:quantum_matter_brick_stairs",
      "fiskheroes:quantum_matter_brick_slab",
      "fiskheroes:quantum_matter_brick_double_slab",
      "fiskheroes:unstable_quantum_matter_bricks"
   };
   private static final int VERSION = 3;
   public int qrSpread;
   public List<String> unphasable = new LinkedList<>();

   public SyncedConfig() {
   }

   public void load(Configuration config) {
      Property qrSpreadProp = this.getQrSpread(config);
      this.qrSpread = qrSpreadProp.getInt();
      List<String> list = Lists.newArrayList(
         config.getStringList("Unphasable Blocks", "General", DEFAULT_UNPHASABLES, "Array of blocks that can't be phased through (Format: modid:blockid)")
      );
      int i = config.hasKey("_", "version") ? config.getInt("version", "_", 3, 1, 3, "_") : 0;
      if (i < 1 && !list.contains("fiskheroes:eternium_stone")) {
         list.add("fiskheroes:eternium_stone");
         list.add("fiskheroes:eternium_block");
         config.get("General", "Unphasable Blocks", DEFAULT_UNPHASABLES).set(list.toArray(new String[0]));
      }

      if (i < 2 && !list.contains("fiskheroes:quantum_matter")) {
         list.remove("fiskheroes:subatomic_particle_shell");
         list.remove("fiskheroes:subatomic_particle_core");
         list.add("fiskheroes:quantum_matter");
         list.add("fiskheroes:unstable_quantum_matter");
         list.add("fiskheroes:density_anomaly");
         list.add("fiskheroes:tutrite_ore");
         config.get("General", "Unphasable Blocks", DEFAULT_UNPHASABLES).set(list.toArray(new String[0]));
      }

      if (i < 3) {
         if (this.qrSpread == 3000000 || this.qrSpread == 30000000) {
            qrSpreadProp.set(Integer.toString(this.qrSpread = 8000));
         }

         list.add("fiskheroes:quantum_matter_bricks");
         list.add("fiskheroes:quantum_matter_brick_stairs");
         list.add("fiskheroes:quantum_matter_brick_slab");
         list.add("fiskheroes:quantum_matter_brick_double_slab");
         list.add("fiskheroes:unstable_quantum_matter_bricks");
         config.get("General", "Unphasable Blocks", DEFAULT_UNPHASABLES).set(list.toArray(new String[0]));
      }

      config.get("_", "version", 3).set("3");
      this.unphasable.clear();
      this.unphasable.addAll(list);
   }

   private Property getQrSpread(Configuration config) {
      return config.get(
         "General",
         "QR Spread",
         8000,
         "How large of an area will players be spread out over when they first enter the Quantum Realm? (Values are entered in blocks.)",
         -30000000,
         30000000
      );
   }

   public SyncedConfig fromBytes(FriendlyByteBuf buf) {
      this.qrSpread = buf.readInt();
      this.unphasable.clear();
      int i = buf.readInt();

      for (int j = 0; j < i; j++) {
         this.unphasable.add(buf.readUtf());
      }

      return this;
   }

   public void toBytes(FriendlyByteBuf buf) {
      buf.writeInt(this.qrSpread);
      buf.writeInt(this.unphasable.size());

      for (String element : this.unphasable) {
         buf.writeUtf(element);
      }
   }

   public SyncedConfig set(SyncedConfig config) {
      this.qrSpread = config.qrSpread;
      this.unphasable.clear();
      this.unphasable.addAll(config.unphasable);
      return this;
   }

   public SyncedConfig copy() {
      return new SyncedConfig().set(this);
   }

   public boolean canPhase(Block block) {
      return !this.unphasable.contains(String.valueOf(ForgeRegistries.BLOCKS.getKey(block)));
   }
}
