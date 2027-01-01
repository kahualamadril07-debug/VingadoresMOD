package com.fiskmods.heroes.common.config;

import com.fiskmods.heroes.util.SaveHelper;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Port fiel de SyncedConfig (1.7.10): QR Spread + Unphasable Blocks.
 * DEFAULT_UNPHASABLES originais preservados integralmente (nomes fiskheroes:* identicos!).
 * Sincronizacao por rede (fromBytes/toBytes) fiel na fase 7 (payloads NeoForge).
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

   public static ModConfigSpec.IntValue qrSpreadValue;
   public static ModConfigSpec.ConfigValue<List<? extends String>> unphasableValue;

   public SyncedConfig() {
   }

   public void load() {
      qrSpread = qrSpreadValue.get();
      unphasable.clear();
      unphasable.addAll(unphasableValue.get());
   }

   public static void define(ModConfigSpec.Builder builder) {
      builder.push("General");
      qrSpreadValue = builder
         .comment("How large of an area will players be spread out over when they first enter the Quantum Realm? (Values are entered in blocks.)")
         .defineInRange("QR Spread", 8000, -30000000, 30000000);
      unphasableValue = builder
         .comment("Array of blocks that can't be phased through (Format: modid:blockid)")
         .defineListAllowEmpty("Unphasable Blocks", new ArrayList<>(java.util.Arrays.asList(DEFAULT_UNPHASABLES)), o -> o instanceof String);
      builder.pop();
   }

   // fiel a canPhase(Block): lista original de blocos nao-fazeaveis
   public boolean canPhase(Block block) {
      return !this.unphasable.contains(net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block).toString());
   }

   public SyncedConfig fromBytes(ByteBuf buf) {
      this.qrSpread = buf.readInt();
      this.unphasable.clear();
      int i = buf.readInt();

      for (int j = 0; j < i; j++) {
         this.unphasable.add(SaveHelper.readUTF8String(buf));
      }

      return this;
   }

   public void toBytes(ByteBuf buf) {
      buf.writeInt(this.qrSpread);
      buf.writeInt(this.unphasable.size());

      for (String element : this.unphasable) {
         SaveHelper.writeUTF8String(buf, element);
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
}
