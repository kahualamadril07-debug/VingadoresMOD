package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTBlockFence extends SHClassTransformer {
   public CTBlockFence() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.block.BlockFence");
      this.patchMethod(
         "a", "addCollisionBoxesToList", "(L" + varWorld + ";IIIL" + varAABB + ";Ljava/util/List;L" + varEntity + ";)V", this::addCollisionBoxesToList
      );
   }

   public boolean addCollisionBoxesToList(InsnList in, InsnList out) {
      boolean success = false;

      for (int i = 0; i < in.size(); i++) {
         AbstractInsnNode node = in.get(i);
         if (!success) {
            success = true;
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(25, 1));
            out.add(new VarInsnNode(21, 2));
            out.add(new VarInsnNode(21, 3));
            out.add(new VarInsnNode(21, 4));
            out.add(new VarInsnNode(25, 5));
            out.add(new VarInsnNode(25, 6));
            out.add(new VarInsnNode(25, 7));
            out.add(
               new MethodInsnNode(
                  184,
                  "com/fiskmods/heroes/asm/ASMHooks",
                  "addFenceCollisionBoxesToList",
                  "(L" + map("akz", "net/minecraft/block/BlockFence") + ";L" + varWorld + ";IIIL" + varAABB + ";Ljava/util/List;L" + varEntity + ";)Z",
                  false
               )
            );
            LabelNode l = new LabelNode();
            out.add(new JumpInsnNode(153, l));
            out.add(new InsnNode(177));
            out.add(l);
         }

         out.add(node);
      }

      return success;
   }
}
