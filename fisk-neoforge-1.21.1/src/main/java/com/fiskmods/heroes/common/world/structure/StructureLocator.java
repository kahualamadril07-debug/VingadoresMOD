// Port integral de StructureLocator (1.7.10) — thread de busca de estruturas proximas.
// NOTA (1.21.1): CommandBase/ICommandSender -> CommandSourceStack (feedback via CommandSH.feedbackAll,
// sem o campo command); ChunkCoordIntPair -> ChunkPos (getXPos/getZPos -> getMinBlockX/getMinBlockZ);
// o laco de busca usa as coordenadas literais do original (containsStructure(world, i, ±range)) — bug fiel.
package com.fiskmods.heroes.common.world.structure;

import com.fiskmods.heroes.common.command.CommandSH;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class StructureLocator extends Thread {
   public final WeakHashMap<Level, Map<StructureType, List<ChunkPos>>> cachedStructurePos = new WeakHashMap<>();
   private final CommandSourceStack sender;
   private final StructureType structureType;
   private final boolean targetAll;
   private final int maxRange;
   private final int startX;
   private final int startZ;

   public StructureLocator(CommandSourceStack sender, StructureType type, boolean all, int range, int x, int z) {
      this.sender = sender;
      this.structureType = type;
      this.targetAll = all;
      this.maxRange = range;
      this.startX = x;
      this.startZ = z;
   }

   public static void locate(CommandSourceStack sender, StructureType type, boolean all, int range, int x, int z, int millis) {
      Thread t = new StructureLocator(sender, type, all, range, x, z);
      new Thread(() -> {
         t.start();

         try {
            t.join(millis);
         } catch (InterruptedException var3x) {
         }

         if (t.isAlive()) {
            t.interrupt();
         }
      }).start();
   }

   @Override
   public void run() {
      Level world = this.sender.getLevel();
      int x = this.startX >> 4;
      int z = this.startZ >> 4;
      int range = 0;
      if (!this.containsStructure(world, x, z)) {
         search:
         while (++range <= this.maxRange) {
            for (int i = x - range; i <= x + range; i++) {
               if (this.containsStructure(world, i, range) || this.containsStructure(world, i, -range)) {
                  break search;
               }
            }

            for (int i = z - range + 1; i <= z + range - 1; i++) {
               if (this.containsStructure(world, range, i) || this.containsStructure(world, -range, i)) {
                  break search;
               }
            }
         }
      }

      Vec3 vec = new Vec3(x, 0.0, z);
      Comparator<ChunkPos> c = Comparator.comparingDouble(t -> new Vec3(t.x, 0.0, t.z).distanceTo(vec));

      for (StructureType type : StructureType.values()) {
         this.getStructures(world, type).sort(c);
      }

      if (this.targetAll) {
         List<ChunkPos> structures = new ArrayList<>();

         for (StructureType type : StructureType.values()) {
            if (!this.getStructures(world, type).isEmpty()) {
               structures.add(this.getStructures(world, type).get(0));
            }
         }

         if (structures.isEmpty()) {
            Component message = Component.translatable("commands.fiskheroes.structure.locate.failure")
               .withStyle(style -> style.withColor(ChatFormatting.RED));
            this.sender.sendSystemMessage(message);
         } else {
            structures.sort(c);
            ChunkPos chunk = structures.get(0);

            for (StructureType type : StructureType.values()) {
               if (!this.getStructures(world, type).isEmpty() && chunk.equals(this.getStructures(world, type).get(0))) {
                  CommandSH.feedbackAll(
                     this.sender, "commands.fiskheroes.structure.locate.success", type.key, chunk.getMinBlockX(), chunk.getMinBlockZ()
                  );
                  break;
               }
            }
         }
      } else {
         List<ChunkPos> structures = this.getStructures(world, this.structureType);
         if (structures.isEmpty()) {
            Component message = Component.translatable("commands.fiskheroes.structure.locate.failure")
               .withStyle(style -> style.withColor(ChatFormatting.RED));
            this.sender.sendSystemMessage(message);
         } else {
            ChunkPos chunk = structures.get(0);
            CommandSH.feedbackAll(
               this.sender, "commands.fiskheroes.structure.locate.success", this.structureType.key, chunk.getMinBlockX(), chunk.getMinBlockZ()
            );
         }
      }
   }

   public boolean containsStructure(Level world, int chunkX, int chunkZ) {
      ChunkPos chunk = new ChunkPos(chunkX, chunkZ);

      for (StructureType type : StructureType.values()) {
         if (StructureGenerator.canStructureGenerateAtCoords(world, chunk.getMinBlockX(), chunk.getMinBlockZ(), type)) {
            if (!this.getStructures(world, type).contains(chunk)) {
               this.getStructures(world, type).add(chunk);
            }

            if (this.structureType == type || this.targetAll) {
               return true;
            }
         }
      }

      return false;
   }

   public Map<StructureType, List<ChunkPos>> getStructures(Level world) {
      return this.cachedStructurePos.computeIfAbsent(world, t -> new HashMap<>());
   }

   public List<ChunkPos> getStructures(Level world, StructureType type) {
      return this.getStructures(world).computeIfAbsent(type, t -> new ArrayList<>());
   }
}
