package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;

public class CTMinecraft extends SHClassTransformer {
   private String varGameSettings;
   private String varKeyBinding;

   public CTMinecraft() {
   }

   @Override
   public void setupMappings() {
      this.varGameSettings = map("bbj", "net/minecraft/client/settings/GameSettings");
      this.varKeyBinding = map("bal", "net/minecraft/client/settings/KeyBinding");
      this.visit("net.minecraft.client.Minecraft");
      this.patchMethod("p", "runTick", "()V", this::runTick);
      this.patchMethod("al", "func_147116_af", "()V", this::leftClick);
      this.patchMethod("a", "func_147115_a", "(Z)V", this::leftClick);
      this.patchMethod("am", "func_147121_ag", "()V", this::rightClick);
   }

   public boolean runTick(InsnList in, InsnList out) {
      boolean success = false;
      boolean flag = false;
      boolean flag1 = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.name.equals(map("ao", "func_147112_ai")) && methodNode.desc.equals("()V")) {
               success = true;
               out.add(node);
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "onPickBlock", "()V", false));
               continue;
            }
         }

         if (node.getOpcode() == 180 && node instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node;
            if (fieldNode.owner.equals(this.varGameSettings) && fieldNode.desc.equals("L" + this.varKeyBinding + ";")) {
               if (fieldNode.name.equals(map("ad", "keyBindAttack"))) {
                  flag = true;
                  out.add(node);
                  out.add(
                     new MethodInsnNode(
                        184, "com/fiskmods/heroes/asm/ASMHooksClient", "getLeftClickKey", "(L" + this.varKeyBinding + ";)L" + this.varKeyBinding + ";", false
                     )
                  );
                  continue;
               }

               if (fieldNode.name.equals(map("ab", "keyBindUseItem"))) {
                  flag1 = true;
                  out.add(node);
                  out.add(
                     new MethodInsnNode(
                        184, "com/fiskmods/heroes/asm/ASMHooksClient", "getRightClickKey", "(L" + this.varKeyBinding + ";)L" + this.varKeyBinding + ";", false
                     )
                  );
                  continue;
               }
            }
         }

         out.add(node);
      }

      return success && flag && flag1;
   }

   public boolean leftClick(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (!success) {
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "disableLeftClick", "()Z", false));
            LabelNode l = new LabelNode();
            out.add(new JumpInsnNode(153, l));
            out.add(new InsnNode(177));
            out.add(l);
            success = true;
         }

         out.add(node);
      }

      return success;
   }

   public boolean rightClick(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         out.add(node);
         if (!success && node.getOpcode() == 7) {
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getRightClickDelay", "(I)I", false));
            success = true;
         }
      }

      return success;
   }
}
