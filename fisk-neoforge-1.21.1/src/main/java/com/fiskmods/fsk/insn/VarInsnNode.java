// Port fiel do original 1.7.10 (Fase 5a) - pacote com.fiskmods.fsk, Java puro sem dependencias de Minecraft.
package com.fiskmods.fsk.insn;

public class VarInsnNode extends InsnNode {
   public final int var;

   public VarInsnNode(int i) {
      super(Instruction.VAR);
      this.var = i;
   }

   @Override
   public boolean isValue(int dir) {
      return true;
   }

   @Override
   public String toString() {
      return String.format("%s[%s]", this.instruction, this.var);
   }
}
