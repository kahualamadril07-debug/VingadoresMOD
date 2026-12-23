package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTFoodStats extends SHClassTransformer {
   public CTFoodStats() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.util.FoodStats");
      this.patchMethod("a", "onUpdate", "(L" + varPlayer + ";)V", this::onUpdate);
   }

   public boolean onUpdate(InsnList in, InsnList out) {
      int success = 0;
      boolean healed = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node.getNext() instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node.getNext();
            if (methodNode.getOpcode() == 182
               && methodNode.owner.equals(map("zr", "net/minecraft/util/FoodStats"))
               && methodNode.name.equals(map("a", "addExhaustion"))
               && methodNode.desc.equals("(F)V")) {
               success++;
               out.add(node);
               out.add(new LdcInsnNode(80.0F));
               out.add(new VarInsnNode(25, 1));
               out.add(new IntInsnNode(16, 80));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getHealRate", "(L" + varPlayer + ";I)I", false));
               out.add(new InsnNode(134));
               out.add(new InsnNode(110));
               out.add(new InsnNode(110));
               continue;
            }
         }

         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.getOpcode() == 182
               && methodNode.owner.equals(varPlayer)
               && methodNode.name.equals(map("f", "heal"))
               && methodNode.desc.equals("(F)V")) {
               healed = true;
            }
         }

         if (!healed && node instanceof IntInsnNode) {
            IntInsnNode intNode = (IntInsnNode)node;
            if (intNode.getOpcode() == 16 && intNode.operand == 80) {
               success++;
               out.add(new VarInsnNode(25, 1));
               out.add(intNode);
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getHealRate", "(L" + varPlayer + ";I)I", false));
               continue;
            }
         }

         out.add(node);
      }

      return success >= 2;
   }
}
