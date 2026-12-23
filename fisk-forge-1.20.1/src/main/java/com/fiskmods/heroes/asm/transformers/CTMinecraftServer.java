package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;

public class CTMinecraftServer extends SHClassTransformer {
   public CTMinecraftServer() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.server.MinecraftServer");
      this.patchMethod("run", "run", "()V", this::run);
   }

   public boolean run(InsnList in, InsnList out) {
      boolean success = false;
      boolean flag = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (shouldReplace(node)) {
            success = true;
            out.add(node);
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/common/event/TickrateHandler", "getModifiedTickRate", "(J)J", false));
         } else {
            if (node instanceof MethodInsnNode) {
               MethodInsnNode methodNode = (MethodInsnNode)node;
               if (methodNode.name.equals("getTickTime") && methodNode.desc.equals("()I")) {
                  success = true;
                  out.add(node);
                  out.add(new MethodInsnNode(184, "com/fiskmods/heroes/common/event/TickrateHandler", "getModifiedTickRate", "(I)I", false));
                  continue;
               }
            }

            out.add(node);
         }
      }

      return success;
   }

   public static boolean shouldReplace(AbstractInsnNode node) {
      if (node instanceof LdcInsnNode) {
         LdcInsnNode ldcNode = (LdcInsnNode)node;
         if (ldcNode.cst instanceof Long) {
            long l = (Long)ldcNode.cst;
            return l == 50L || l == 50000000L;
         }
      } else if (node instanceof MethodInsnNode) {
         MethodInsnNode methodNode = (MethodInsnNode)node;
         if (!methodNode.desc.endsWith("J")) {
            return false;
         }

         if (methodNode.name.equalsIgnoreCase("getMiliSecondsPerTick") || methodNode.name.equalsIgnoreCase("getMilliSecondsPerTick")) {
            return true;
         }
      }

      return false;
   }
}
