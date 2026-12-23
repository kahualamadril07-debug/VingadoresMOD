package com.fiskmods.heroes.asm.transformers;

import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTRenderPlayer extends SHClassTransformer {
   private String varRenderPlayer;
   private String varACP;

   public CTRenderPlayer() {
   }

   @Override
   public void setupMappings() {
      this.varRenderPlayer = map("bop", "net/minecraft/client/renderer/entity/RenderPlayer");
      this.varACP = map("blg", "net/minecraft/client/entity/AbstractClientPlayer");
      this.visit("net.minecraft.client.renderer.entity.RenderPlayer");
      this.patchMethod("a", "renderLivingAt", "(L" + varLivingBase + ";DDD)V", this::renderLivingAt);
      this.patchMethod("a", "doRender", "(L" + this.varACP + ";DDDFF)V", this::doRender);
      this.patchMethod("a", "rotateCorpse", "(L" + this.varACP + ";FFF)V", this::rotateCorpse);
      this.patchMethod("a", "renderFirstPersonArm", "(L" + varPlayer + ";)V", this::renderFirstPersonArm);
      this.visit("net.ilexiconn.llibrary.server.core.patcher.LLibraryHooks");
      this.patchMethod(
         "renderArm",
         "renderArm",
         "(Lnet/minecraft/client/renderer/entity/RenderPlayer;Lnet/minecraft/entity/player/EntityPlayer;Lnet/ilexiconn/llibrary/server/util/EnumHandSide;)V",
         this::renderFirstPersonArm
      );
   }

   public boolean renderLivingAt(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.getOpcode() == 182 && methodNode.desc.equals("(L" + this.varACP + ";DDD)V")) {
               success = true;
               out.add(
                  new MethodInsnNode(
                     184,
                     "com/fiskmods/heroes/asm/ASMHooksClient",
                     "applyPlayerRenderTranslation",
                     "(L" + this.varRenderPlayer + ";L" + this.varACP + ";DDD)V",
                     false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public boolean doRender(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Double && (Double)ldcNode.cst == 0.125) {
               success = true;
               out.add(new VarInsnNode(25, 1));
               out.add(node);
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getScaledSneakOffset", "(L" + varLivingBase + ";D)D", false));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public boolean rotateCorpse(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (node.getOpcode() == 183 && methodNode.name.equals(map("a", "rotateCorpse")) && methodNode.desc.equals("(L" + varLivingBase + ";FFF)V")) {
               success = true;
               out.add(node);
               out.add(new VarInsnNode(25, 1));
               out.add(new VarInsnNode(23, 4));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/client/model/ModelHelper", "rotateCorpse", "(L" + varPlayer + ";F)V", false));
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public boolean renderFirstPersonArm(InsnList in, InsnList out) {
      LabelNode label = new LabelNode();
      boolean flag = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (!flag) {
            flag = true;
            out.add(node);
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(25, 1));
            out.add(
               new MethodInsnNode(
                  184, "com/fiskmods/heroes/asm/ASMHooksClient", "renderFirstPersonArm", "(L" + this.varRenderPlayer + ";L" + varPlayer + ";)Z", false
               )
            );
            out.add(new JumpInsnNode(153, label));
         } else {
            if (node.getOpcode() == 177) {
               out.add(label);
               out.add(new VarInsnNode(25, 0));
               out.add(new VarInsnNode(25, 1));
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/asm/ASMHooksClient", "renderFirstPersonArmPost", "(L" + this.varRenderPlayer + ";L" + varPlayer + ";)V", false
                  )
               );
            }

            out.add(node);
         }
      }

      return flag;
   }
}
