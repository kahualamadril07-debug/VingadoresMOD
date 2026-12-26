// Port fiel do original 1.7.10 (Fase 5a) - pacote com.fiskmods.fsk, Java puro sem dependencias de Minecraft.
package com.fiskmods.fsk.insn;

public class BracketInsnNode extends InsnNode {
   public final int index;

   public BracketInsnNode(Instruction insn, int i) {
      super(insn);
      this.index = i;
   }

   @Override
   public boolean isValue(int dir) {
      return dir > 0 && this.instruction == Instruction.BST || dir < 0 && this.instruction == Instruction.BND;
   }

   @Override
   public String toString() {
      return String.format("%s[%s]", this.instruction, this.index);
   }
}
