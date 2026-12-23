package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.client.sound.ISoundManagerSH;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTSoundManager extends SHClassTransformer {
   private String varSound;

   public CTSoundManager() {
   }

   @Override
   public void setupMappings() {
      this.varSound = map("bst", "net/minecraft/client/audio/ISound");
      this.visit("net.minecraft.client.audio.SoundManager");
      this.addInterface(() -> ISoundManagerSH.class);
      this.addMethod(this.getSoundSystemSH());
      this.patchMethod("c", "playSound", "(L" + this.varSound + ";)V", this::playSound);
   }

   public MethodNode getSoundSystemSH() {
      MethodNode mn = new MethodNode(1, "getSoundSystemSH", "()Lpaulscode/sound/SoundSystem;", null, null);
      mn.visitCode();
      mn.visitVarInsn(25, 0);
      mn.visitFieldInsn(
         180,
         "net/minecraft/client/audio/SoundManager",
         map("field_148620_e", "sndSystem"),
         "L" + map("btn", "net/minecraft/client/audio/SoundManager$SoundSystemStarterThread") + ";"
      );
      mn.visitInsn(176);
      mn.visitMaxs(1, 1);
      mn.visitEnd();
      return mn;
   }

   public boolean playSound(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode && ((LdcInsnNode)node).cst instanceof Float && (Float)((LdcInsnNode)node).cst == 16.0F) {
            success = true;
            out.add(node);
            out.add(new VarInsnNode(25, 1));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getSoundRange", "(FL" + this.varSound + ";)F", false));
         } else {
            out.add(node);
         }
      }

      return success;
   }
}
