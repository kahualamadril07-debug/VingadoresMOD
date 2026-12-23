package com.fiskmods.fsk.insn;

public class StringInsnNode extends InsnNode {
   public final String value;

   public StringInsnNode(String s) {
      super(Instruction.STR);
      this.value = s;
   }

   public boolean isValue(int dir) {
      return false;
   }

   public String toString() {
      return String.format("%s[\"%s\"]", this.instruction, this.value);
   }
}
