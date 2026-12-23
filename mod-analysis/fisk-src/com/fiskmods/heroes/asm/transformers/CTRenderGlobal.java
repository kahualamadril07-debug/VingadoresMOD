package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.LocalVariableNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTRenderGlobal extends SHClassTransformer {
   private String varEntityFX;

   public CTRenderGlobal() {
   }

   @Override
   public void setupMappings() {
      this.varEntityFX = map("bkm", "net/minecraft/client/particle/EntityFX");
      this.visit("net.minecraft.client.renderer.RenderGlobal");
      this.patchMethod2("b", "doSpawnParticle", "(Ljava/lang/String;DDDDDD)L" + this.varEntityFX + ";", this::doSpawnParticle);
   }

   public boolean doSpawnParticle(MethodNode m, InsnList out) {
      int success0 = 0;
      int success1 = 0;
      int success2 = 0;
      int particleType = 0;
      int blockVar = -1;

      for (LocalVariableNode local : m.localVariables) {
         if (local.desc.equals("L" + varBlock + ";")) {
            blockVar = local.index;
            break;
         }
      }

      for (int i = 0; i < m.instructions.size(); i++) {
         AbstractInsnNode node = m.instructions.get(i);
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof String) {
               if (ldcNode.cst.equals("mobSpell") || ldcNode.cst.equals("mobSpellAmbient")) {
                  i++;
                  success0++;
                  out.add(new LdcInsnNode("^" + ldcNode.cst + "_(\\d*\\.\\d+|\\d+)$"));
                  out.add(new MethodInsnNode(182, "java/lang/String", "matches", "(Ljava/lang/String;)Z", false));
                  continue;
               }

               if (ldcNode.cst.equals("blockcrack_")) {
                  particleType = 1;
               } else if (ldcNode.cst.equals("blockdust_")) {
                  particleType = 2;
               }
            }
         }

         if (blockVar >= 0 && particleType > 0 && node.getOpcode() == 54 && node instanceof VarInsnNode) {
            success2++;
            particleType = 0;
            out.add(node);
            out.add(new VarInsnNode(25, blockVar));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "hasStepParticles", "(L" + varBlock + ";)Z", false));
            LabelNode l = new LabelNode();
            out.add(new JumpInsnNode(154, l));
            out.add(new InsnNode(1));
            out.add(new InsnNode(176));
            out.add(l);
         } else {
            if (node.getOpcode() == 183 && node instanceof MethodInsnNode) {
               MethodInsnNode methodNode = (MethodInsnNode)node;
               if (methodNode.owner.equals(map("bkx", "net/minecraft/client/particle/EntitySpellParticleFX"))
                  && methodNode.name.equals("<init>")
                  && methodNode.desc.equals("(L" + varWorld + ";DDDDDD)V")) {
                  success1++;
                  out.add(node);
                  out.add(new VarInsnNode(25, 1));
                  out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getPotionParticleScale", "(Ljava/lang/String;)F", false));
                  out.add(new MethodInsnNode(182, this.varEntityFX, map("f", "multipleParticleScaleBy"), "(F)L" + this.varEntityFX + ";", false));
                  continue;
               }
            }

            out.add(node);
         }
      }

      return success0 >= 2 && success1 >= 2 && success2 >= 2;
   }
}
