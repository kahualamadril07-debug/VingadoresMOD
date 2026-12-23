package com.fiskmods.fsk.insn;

public class ConstInsnNode extends InsnNode {
   public final double value;

   public ConstInsnNode(double d) {
      super(Instruction.CST);
      this.value = d;
   }

   public boolean isValue(int dir) {
      return true;
   }

   public String toString() {
      return String.format("%s[%s]", this.instruction, this.value);
   }
}
