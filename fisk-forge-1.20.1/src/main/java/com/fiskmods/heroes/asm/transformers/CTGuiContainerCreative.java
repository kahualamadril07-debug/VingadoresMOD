package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTGuiContainerCreative extends SHClassTransformer {
   public CTGuiContainerCreative() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.gui.inventory.GuiContainerCreative");
      this.patchMethod("k", "handleMouseInput", "()V", this::handleMouseInput);
      this.patchMethod("b", "setCurrentCreativeTab", map("(Labt;)V", "(Lnet/minecraft/creativetab/CreativeTabs;)V"), this::setCurrentCreativeTab);
   }

   public boolean handleMouseInput(InsnList in, InsnList out) {
      boolean flag = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.owner.equals("org/lwjgl/input/Mouse") && methodNode.name.equals("getEventDWheel") && methodNode.desc.equals("()I")) {
               flag = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(
                  new MethodInsnNode(
                     184,
                     "com/fiskmods/heroes/asm/ASMHooksClient",
                     "handleCreativeTabScroll",
                     "(IL" + map("bfl", "net/minecraft/client/gui/inventory/GuiContainerCreative") + ";)I",
                     false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return flag;
   }

   public boolean setCurrentCreativeTab(InsnList in, InsnList out) {
      boolean flag = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node.getOpcode() == 181 && node instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node;
            if (fieldNode.owner.equals(map("bfl", "net/minecraft/client/gui/inventory/GuiContainerCreative"))
               && fieldNode.name.equals(map("x", "currentScroll"))
               && fieldNode.desc.equals("F")) {
               out.add(node);
               out.add(new FieldInsnNode(178, "com/fiskmods/heroes/asm/ASMHooksClient", "creativeScrollOverride", "F"));
               out.add(new InsnNode(11));
               out.add(new InsnNode(149));
               LabelNode l = new LabelNode();
               out.add(new JumpInsnNode(155, l));
               out.add(new VarInsnNode(25, 0));
               out.add(new FieldInsnNode(178, "com/fiskmods/heroes/asm/ASMHooksClient", "creativeScrollOverride", "F"));
               out.add(new FieldInsnNode(181, map("bfl", "net/minecraft/client/gui/inventory/GuiContainerCreative"), map("x", "currentScroll"), "F"));
               out.add(new VarInsnNode(25, 3));
               out.add(new FieldInsnNode(178, "com/fiskmods/heroes/asm/ASMHooksClient", "creativeScrollOverride", "F"));
               out.add(
                  new MethodInsnNode(
                     182, map("bfm", "net/minecraft/client/gui/inventory/GuiContainerCreative$ContainerCreative"), map("a", "scrollTo"), "(F)V", false
                  )
               );
               out.add(new InsnNode(177));
               out.add(l);
               flag = true;
               continue;
            }
         }

         out.add(node);
      }

      return flag;
   }
}
