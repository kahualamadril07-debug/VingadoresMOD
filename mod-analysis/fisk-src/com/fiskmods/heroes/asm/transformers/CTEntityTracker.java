package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityTracker extends SHClassTransformer {
   public CTEntityTracker() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.entity.EntityTracker");
      this.patchMethod("a", "addEntityToTracker", "(L" + varEntity + ";IIZ)V", this::addEntityToTracker);
   }

   public boolean addEntityToTracker(InsnList in, InsnList out) {
      boolean flag = false;
      boolean flag1 = false;
      boolean spigot = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.name.equals("getEntityTrackingRange") && methodNode.owner.equals("org/spigotmc/TrackingRange")) {
               spigot = true;
               break;
            }
         }
      }

      for (AbstractInsnNode node : in.toArray()) {
         if (spigot) {
            if (node instanceof MethodInsnNode) {
               MethodInsnNode methodNode = (MethodInsnNode)node;
               if (methodNode.name.equals("getEntityTrackingRange") && methodNode.owner.equals("org/spigotmc/TrackingRange")) {
                  flag = true;
                  out.add(node);
                  out.add(new VarInsnNode(25, 1));
                  out.add(new VarInsnNode(21, 2));
                  out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getEntityTrackingRange", "(IL" + varEntity + ";I)I", false));
                  continue;
               }
            }
         } else if (!flag) {
            flag = true;
            out.add(new VarInsnNode(21, 2));
            out.add(new VarInsnNode(25, 1));
            out.add(new VarInsnNode(21, 2));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getEntityTrackingRange", "(IL" + varEntity + ";I)I", false));
            out.add(new VarInsnNode(54, 2));
         }

         if (node.getOpcode() == 180 && node instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node;
            if (fieldNode.owner.equals(map("mn", "net/minecraft/entity/EntityTracker"))
               && fieldNode.name.equals(map("e", "entityViewDistance"))
               && fieldNode.desc.equals("I")) {
               flag1 = true;
               out.add(node);
               out.add(new VarInsnNode(25, 1));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getMaxEntityTrackingRange", "(IL" + varEntity + ";)I", false));
               continue;
            }
         }

         out.add(node);
      }

      return flag && flag1;
   }
}
