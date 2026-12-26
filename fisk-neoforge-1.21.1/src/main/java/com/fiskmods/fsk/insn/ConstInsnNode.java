// Port fiel do original 1.7.10 (Fase 5a) - pacote com.fiskmods.fsk, Java puro sem dependencias de Minecraft.
package com.fiskmods.fsk.insn;

public class ConstInsnNode extends InsnNode {
   public final double value;

   public ConstInsnNode(double d) {
      super(Instruction.CST);
      this.value = d;
   }

   @Override
   public boolean isValue(int dir) {
      return true;
   }

   @Override
   public String toString() {
      return String.format("%s[%s]", this.instruction, this.value);
   }
}
