package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTNetHandlerPlayServer extends SHClassTransformer {
   public CTNetHandlerPlayServer() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.network.NetHandlerPlayServer");
      this.patchMethod("a", "processUseEntity", "(Lja;)V", "(Lnet/minecraft/network/play/client/C02PacketUseEntity;)V", this::processUseEntity);
   }

   public boolean processUseEntity(InsnList in, InsnList out) {
      int success = 0;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof VarInsnNode && ((VarInsnNode)node).var == 5 && node.getOpcode() == 24) {
            success++;
            out.add(new VarInsnNode(25, 0));
            out.add(node);
            out.add(
               new MethodInsnNode(
                  184, "com/fiskmods/heroes/asm/ASMHooks", "getReachDistanceSq", "(L" + map("nh", "net/minecraft/network/NetHandlerPlayServer") + ";D)D", false
               )
            );
         } else if (node instanceof TypeInsnNode
            && node.getOpcode() == 193
            && ((TypeInsnNode)node).desc.equals(map("zc", "net/minecraft/entity/projectile/EntityArrow"))) {
            success++;
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "isArrow", "(L" + varEntity + ";)Z", false));
         } else {
            out.add(node);
         }
      }

      return success >= 2;
   }

   public boolean processPlayer(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Double && (Double)ldcNode.cst == 1.65) {
               success = true;
               out.add(new VarInsnNode(25, 0));
               out.add(node);
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/asm/ASMHooks", "getMaxYOffset", "(L" + map("nh", "net/minecraft/network/NetHandlerPlayServer") + ";D)D", false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }
}
