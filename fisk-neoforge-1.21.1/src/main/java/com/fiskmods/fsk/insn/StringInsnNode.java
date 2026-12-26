// Port fiel do original 1.7.10 (Fase 5a) - pacote com.fiskmods.fsk, Java puro sem dependencias de Minecraft.
package com.fiskmods.fsk.insn;

public class StringInsnNode extends InsnNode {
   public final String value;

   public StringInsnNode(String s) {
      super(Instruction.STR);
      this.value = s;
   }

   @Override
   public boolean isValue(int dir) {
      return false;
   }

   @Override
   public String toString() {
      return String.format("%s[\"%s\"]", this.instruction, this.value);
   }
}
