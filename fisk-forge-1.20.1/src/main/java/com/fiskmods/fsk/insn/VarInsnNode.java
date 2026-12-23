package com.fiskmods.fsk.insn;

public class VarInsnNode extends InsnNode {
   public final int var;

   public VarInsnNode(int i) {
      super(Instruction.VAR);
      this.var = i;
   }

   public boolean isValue(int dir) {
      return true;
   }

   public String toString() {
      return String.format("%s[%s]", this.instruction, this.var);
   }
}
