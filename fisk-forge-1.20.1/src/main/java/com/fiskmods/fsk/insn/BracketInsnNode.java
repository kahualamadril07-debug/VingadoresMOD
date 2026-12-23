package com.fiskmods.fsk.insn;

public class BracketInsnNode extends InsnNode {
   public final int index;

   public BracketInsnNode(Instruction insn, int i) {
      super(insn);
      this.index = i;
   }

   public boolean isValue(int dir) {
      return dir > 0 && this.instruction == Instruction.BST || dir < 0 && this.instruction == Instruction.BND;
   }

   public String toString() {
      return String.format("%s[%s]", this.instruction, this.index);
   }
}
