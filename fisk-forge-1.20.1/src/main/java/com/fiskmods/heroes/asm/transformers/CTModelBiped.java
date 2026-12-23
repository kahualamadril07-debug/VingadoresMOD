package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTModelBiped extends SHClassTransformer {
   private String varMB;

   public CTModelBiped() {
   }

   @Override
   public void setupMappings() {
      this.varMB = map("bhm", "net/minecraft/client/model/ModelBiped");
      this.visit("net.minecraft.client.model.ModelBiped");
      this.patchMethod("a", "render", "(L" + varEntity + ";FFFFFF)V", this::render);
      this.patchMethod("a", "setRotationAngles", "(FFFFFFL" + varEntity + ";)V", this::setRotationAngles);
   }

   public boolean render(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.name.equals(map("a", "setRotationAngles")) && methodNode.desc.equals("(FFFFFFL" + varEntity + ";)V")) {
               success = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(new VarInsnNode(25, 1));
               out.add(new VarInsnNode(23, 2));
               out.add(new VarInsnNode(23, 3));
               out.add(new VarInsnNode(23, 4));
               out.add(new VarInsnNode(23, 5));
               out.add(new VarInsnNode(23, 6));
               out.add(new VarInsnNode(23, 7));
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/client/model/ModelHelper", "renderBipedPre", "(L" + this.varMB + ";L" + varEntity + ";FFFFFF)V", false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public boolean setRotationAngles(InsnList in, InsnList out) {
      boolean success = false;
      boolean flag = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (!flag) {
            flag = true;
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(23, 1));
            out.add(new VarInsnNode(23, 2));
            out.add(new VarInsnNode(23, 3));
            out.add(new VarInsnNode(23, 4));
            out.add(new VarInsnNode(23, 5));
            out.add(new VarInsnNode(23, 6));
            out.add(new VarInsnNode(25, 7));
            out.add(
               new MethodInsnNode(
                  184, "com/fiskmods/heroes/client/model/ModelHelper", "setRotationAnglesPre", "(L" + this.varMB + ";FFFFFFL" + varEntity + ";)V", false
               )
            );
         } else {
            if (node.getOpcode() == 177) {
               success = true;
               out.add(new VarInsnNode(25, 0));
               out.add(new VarInsnNode(23, 1));
               out.add(new VarInsnNode(23, 2));
               out.add(new VarInsnNode(23, 3));
               out.add(new VarInsnNode(23, 4));
               out.add(new VarInsnNode(23, 5));
               out.add(new VarInsnNode(23, 6));
               out.add(new VarInsnNode(25, 7));
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/client/model/ModelHelper", "setRotationAngles", "(L" + this.varMB + ";FFFFFFL" + varEntity + ";)V", false
                  )
               );
            }

            out.add(node);
         }
      }

      return success && flag;
   }
}
