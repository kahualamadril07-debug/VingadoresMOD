package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;

public class CTPlayerControllerMP extends SHClassTransformer {
   public CTPlayerControllerMP() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.multiplayer.PlayerControllerMP");
      this.patchMethod("a", "onPlayerDestroyBlock", "(IIII)Z", this::onPlayerDestroyBlock);
   }

   public boolean onPlayerDestroyBlock(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (!success) {
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "disableBlockDestruction", "()Z", false));
            LabelNode l = new LabelNode();
            out.add(new JumpInsnNode(153, l));
            out.add(new InsnNode(3));
            out.add(new InsnNode(172));
            out.add(l);
            success = true;
         }

         out.add(node);
      }

      return success;
   }
}
