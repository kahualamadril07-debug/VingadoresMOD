package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTItemStack extends SHClassTransformer {
   private String varNBT;

   public CTItemStack() {
   }

   @Override
   public void setupMappings() {
      this.varNBT = map("dh", "net/minecraft/nbt/NBTTagCompound");
      this.visit("net.minecraft.item.ItemStack");
      this.rerouteReturn("c", "readFromNBT", "(L" + this.varNBT + ";)V", 177, this::readFromNBT);
   }

   public void readFromNBT(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new VarInsnNode(25, 1));
      out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "readFromNBT", "(L" + varItemStack + ";L" + this.varNBT + ";)V", false));
   }
}
