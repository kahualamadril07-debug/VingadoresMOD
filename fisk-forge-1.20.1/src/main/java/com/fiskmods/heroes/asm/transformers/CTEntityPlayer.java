package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.common.network.Side;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEntityPlayer extends SHClassTransformer {
   public CTEntityPlayer() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.entity.player.EntityPlayer");
      this.patchMethod("r", "attackTargetEntityWithCurrentItem", "(L" + varEntity + ";)V", this::attackTargetEntityWithCurrentItem);
      this.sideOnly(Side.CLIENT);
      this.patchMethod("b", "getItemIcon", "(L" + varItemStack + ";I)L" + map("rf", "net/minecraft/util/IIcon") + ";", this::getItemIcon);
   }

   public boolean attackTargetEntityWithCurrentItem(InsnList in, InsnList out) {
      boolean flag = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.getOpcode() == 182
               && methodNode.owner.equals(varEntity)
               && methodNode.name.equals(map("a", "attackEntityFrom"))
               && methodNode.desc.equals(map("(Lro;F)Z", "(Lnet/minecraft/util/DamageSource;F)Z"))) {
               flag = true;
               out.add(new VarInsnNode(25, 0));
               out.add(
                  new MethodInsnNode(
                     184,
                     "com/fiskmods/heroes/asm/ASMHooks",
                     "attackEntityFrom",
                     "(L" + varEntity + ";L" + map("ro", "net/minecraft/util/DamageSource") + ";FL" + varPlayer + ";)Z",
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

   public boolean getItemIcon(InsnList in, InsnList out) {
      int success = 0;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof IntInsnNode) {
            IntInsnNode intNode = (IntInsnNode)node;
            if (intNode.operand == 13 || intNode.operand == 18) {
               success++;
               out.add(new VarInsnNode(25, 0));
               out.add(node);
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getBowIconTime", "(L" + varPlayer + ";I)I", false));
               continue;
            }
         }

         out.add(node);
      }

      return success >= 2;
   }
}
