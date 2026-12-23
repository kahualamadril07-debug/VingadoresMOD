package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTGuiInventory extends SHClassTransformer {
   public CTGuiInventory() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.gui.inventory.GuiInventory");
      this.patchMethod("a", "func_147046_a", "(IIIFFL" + varLivingBase + ";)V", this::drawEntityOnScreen);
   }

   public boolean drawEntityOnScreen(InsnList in, InsnList out) {
      for (AbstractInsnNode node : in.toArray()) {
         if (node.getOpcode() != 134
            || (!(node.getPrevious() instanceof VarInsnNode) || ((VarInsnNode)node.getPrevious()).var != 2 || node.getPrevious().getOpcode() != 21)
               && (
                  node.getPrevious() == null
                     || !(node.getPrevious().getPrevious() instanceof VarInsnNode)
                     || ((VarInsnNode)node.getPrevious().getPrevious()).var != 2
                     || node.getPrevious().getPrevious().getOpcode() != 21
               )) {
            if (node.getOpcode() == 134
               && node.getPrevious() instanceof VarInsnNode
               && ((VarInsnNode)node.getPrevious()).var == 1
               && node.getPrevious().getOpcode() == 21) {
               out.add(new VarInsnNode(21, 2));
               out.add(new VarInsnNode(25, 5));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getInventoryPlayerOffset", "(IIL" + varLivingBase + ";)F", false));
            } else {
               if (node instanceof MethodInsnNode) {
                  MethodInsnNode methodNode = (MethodInsnNode)node;
                  if (methodNode.owner.equals("org/lwjgl/opengl/GL11") && methodNode.name.equals("glScalef") && methodNode.desc.equals("(FFF)V")) {
                     out.add(node);
                     out.add(new InsnNode(11));
                     out.add(new VarInsnNode(21, 1));
                     out.add(new VarInsnNode(21, 2));
                     out.add(new VarInsnNode(25, 5));
                     out.add(
                        new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getInventoryPlayerOffsetPost", "(IIL" + varLivingBase + ";)F", false)
                     );
                     out.add(new InsnNode(11));
                     out.add(new MethodInsnNode(184, "org/lwjgl/opengl/GL11", "glTranslatef", "(FFF)V", false));
                     continue;
                  }
               }

               out.add(node);
            }
         } else {
            out.add(new VarInsnNode(25, 5));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getInventoryPlayerScale", "(IL" + varLivingBase + ";)F", false));
         }
      }

      return true;
   }
}
