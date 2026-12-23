package com.fiskmods.heroes.common.world.structure;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import com.fiskmods.heroes.common.command.CommandBase;
import com.fiskmods.heroes.common.compat.ICommandSender;
import com.fiskmods.heroes.common.compat.ChatComponentTranslation;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ChunkCoordIntPair;
import net.minecraft.world.level.level.Level;

public class StructureLocator extends Thread {
   public final WeakHashMap<Level, Map<StructureType, List<ChunkCoordIntPair>>> cachedStructurePos = new WeakHashMap<>();
   private final CommandBase command;
   private final ICommandSender sender;
   private final StructureType structureType;
   private final boolean targetAll;
   private final int maxRange;
   private final int startX;
   private final int startZ;

   public StructureLocator(CommandBase commandBase, ICommandSender commandSender, StructureType type, boolean all, int range, int x, int z) {
      this.command = commandBase;
      this.sender = commandSender;
      this.structureType = type;
      this.targetAll = all;
      this.maxRange = range;
      this.startX = x;
      this.startZ = z;
   }

   public static void locate(CommandBase commandBase, ICommandSender commandSender, StructureType type, boolean all, int range, int x, int z, int millis) {
      Thread t = new StructureLocator(commandBase, commandSender, type, all, range, x, z);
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
      Level world = this.sender.getEntityWorld();
      int x = this.startX >> 4;
      int z = this.startZ >> 4;
      int range = 0;
      if (!this.containsStructure(world, x, z)) {
         label88:
         while (++range <= this.maxRange) {
            for (int i = x - range; i <= x + range; i++) {
               if (this.containsStructure(world, i, range) || this.containsStructure(world, i, -range)) {
                  break label88;
               }
            }

            for (int i = z - range + 1; i <= z + range - 1; i++) {
               if (this.containsStructure(world, range, i) || this.containsStructure(world, -range, i)) {
                  break label88;
               }
            }
         }
      }

      Vec3 vec = Vec3.createVectorHelper(x, 0.0, z);
      Comparator<ChunkCoordIntPair> c = Comparator.comparingDouble(t -> Vec3.createVectorHelper(t.chunkXPos, 0.0, t.chunkZPos).distanceTo(vec));

      for (StructureType type : StructureType.values()) {
         this.getStructures(world, type).sort(c);
      }

      if (this.targetAll) {
         List<ChunkCoordIntPair> structures = new ArrayList<>();

         for (StructureType type : StructureType.values()) {
            if (!this.getStructures(world, type).isEmpty()) {
               structures.add(this.getStructures(world, type).get(0));
            }
         }

         if (structures.isEmpty()) {
            ChatComponentTranslation message = new ChatComponentTranslation("commands.fiskheroes.structure.locate.failure", new Object[0]);
            message.getChatStyle().setColor(EnumChatFormatting.RED);
            this.sender.addChatMessage(message);
         } else {
            structures.sort(c);
            ChunkCoordIntPair chunk = structures.get(0);

            for (StructureType type : StructureType.values()) {
               if (!this.getStructures(world, type).isEmpty() && chunk.equals(this.getStructures(world, type).get(0))) {
                  CommandBase.notifyOperators(
                     this.sender,
                     this.command,
                     "commands.fiskheroes.structure.locate.success",
                     new Object[]{type.key, chunk.getCenterXPos(), chunk.getCenterZPosition()}
                  );
                  break;
               }
            }
         }
      } else {
         List<ChunkCoordIntPair> structures = this.getStructures(world, this.structureType);
         if (structures.isEmpty()) {
            ChatComponentTranslation message = new ChatComponentTranslation("commands.fiskheroes.structure.locate.failure", new Object[0]);
            message.getChatStyle().setColor(EnumChatFormatting.RED);
            this.sender.addChatMessage(message);
         } else {
            ChunkCoordIntPair chunk = structures.get(0);
            CommandBase.notifyOperators(
               this.sender,
               this.command,
               "commands.fiskheroes.structure.locate.success",
               new Object[]{this.structureType.key, chunk.getCenterXPos(), chunk.getCenterZPosition()}
            );
         }
      }
   }

   public boolean containsStructure(Level world, int chunkX, int chunkZ) {
      ChunkCoordIntPair chunk = new ChunkCoordIntPair(chunkX, chunkZ);

      for (StructureType type : StructureType.values()) {
         if (StructureGenerator.canStructureGenerateAtCoords(world, chunk.getCenterXPos(), chunk.getCenterZPosition(), type)) {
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

   public Map<StructureType, List<ChunkCoordIntPair>> getStructures(Level world) {
      return this.cachedStructurePos.computeIfAbsent(world, t -> new HashMap<>());
   }

   public List<ChunkCoordIntPair> getStructures(Level world, StructureType type) {
      return this.getStructures(world).computeIfAbsent(type, t -> new ArrayList<>());
   }
}
