package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FrameNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTBlockPane extends SHClassTransformer {
   public CTBlockPane() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.block.BlockPane");
      this.patchMethod(
         "a", "addCollisionBoxesToList", "(L" + varWorld + ";IIIL" + varAABB + ";Ljava/util/List;L" + varEntity + ";)V", this::addCollisionBoxesToList
      );
   }

   public boolean addCollisionBoxesToList(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (!success && node instanceof LineNumberNode) {
            LabelNode label = new LabelNode();
            out.add(node);
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(25, 7));
            out.add(
               new MethodInsnNode(
                  184,
                  "com/fiskmods/heroes/asm/ASMHooks",
                  "ignorePaneCollisionBox",
                  "(L" + map("aoa", "net/minecraft/block/BlockPane") + ";L" + varEntity + ";)Z",
                  false
               )
            );
            out.add(new JumpInsnNode(153, label));
            out.add(new InsnNode(177));
            out.add(label);
            out.add(new FrameNode(3, 0, null, 0, null));
            success = true;
         } else {
            out.add(node);
         }
      }

      return success;
   }
}
