package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.client.particle.SHParticlesClient;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.IincInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.LineNumberNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTEffectRenderer extends SHClassTransformer {
   public CTEffectRenderer() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.client.particle.EffectRenderer");
      this.patchMethod(
         "<init>", "<init>", "(L" + varWorld + ";Lbqf;)V", "(L" + varWorld + ";Lnet/minecraft/client/renderer/texture/TextureManager;)V", this::replaceFXLayers
      );
      this.patchMethod("a", "updateEffects", "()V", this::replaceFXLayers);
      this.patchMethod("a", "clearEffects", "(L" + varWorld + ";)V", this::replaceFXLayers);
      this.patchMethod("a", "renderParticles", "(L" + varEntity + ";F)V", this::renderParticles);
      this.patchMethod("b", "getStatistics", "()Ljava/lang/String;", this::getStatistics);
   }

   public boolean replaceFXLayers(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node.getOpcode() == 7) {
            success = true;
            out.add(new FieldInsnNode(178, Type.getInternalName(SHParticlesClient.class), "FX_LAYERS", "I"));
         } else {
            out.add(node);
         }
      }

      return success;
   }

   public boolean renderParticles(InsnList in, InsnList out) {
      int line = 0;

      for (AbstractInsnNode node : in.toArray()) {
         if (node.getOpcode() != 6 && node.getOpcode() != 7) {
            if (node instanceof LineNumberNode) {
               line = ((LineNumberNode)node).line;
            }

            if (node instanceof MethodInsnNode) {
               MethodInsnNode methodNode = (MethodInsnNode)node;
               if (node.getOpcode() == 182
                  && methodNode.owner.equals(map("bmh", "net/minecraft/client/renderer/Tessellator"))
                  && methodNode.name.equals(map("b", "startDrawingQuads"))
                  && methodNode.desc.equals("()V")) {
                  out.add(node);
                  LabelNode labelNode = new LabelNode();
                  out.add(labelNode);
                  out.add(new LineNumberNode(line + 1, labelNode));
                  out.add(new VarInsnNode(21, 9));
                  out.add(new MethodInsnNode(184, Type.getInternalName(SHParticlesClient.class), "bindParticleTextures", "(I)V", false));
                  continue;
               }
            }

            if (node instanceof IincInsnNode) {
               IincInsnNode iincNode = (IincInsnNode)node;
               if (iincNode.var == 8 && iincNode.incr == 1) {
                  out.add(new VarInsnNode(21, 8));
                  out.add(new MethodInsnNode(184, Type.getInternalName(CTEffectRenderer.class), "plus", "(I)I", false));
                  out.add(new VarInsnNode(54, 8));
                  continue;
               }
            }

            out.add(node);
         } else {
            out.add(new FieldInsnNode(178, Type.getInternalName(SHParticlesClient.class), "FX_LAYERS", "I"));
         }
      }

      return true;
   }

   public boolean getStatistics(InsnList in, InsnList out) {
      boolean success = false;
      boolean open = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node.getOpcode() == 176) {
            open = false;
         }

         if (!open) {
            if (node instanceof TypeInsnNode) {
               TypeInsnNode typeNode = (TypeInsnNode)node;
               if (node.getOpcode() == 187 && typeNode.desc.equals("java/lang/StringBuilder")) {
                  open = true;
                  success = true;
                  out.add(new VarInsnNode(25, 0));
                  out.add(new FieldInsnNode(180, map("bkn", "net/minecraft/client/particle/EffectRenderer"), map("c", "fxLayers"), "[Ljava/util/List;"));
                  out.add(new MethodInsnNode(184, Type.getInternalName(SHParticlesClient.class), "getParticlesInWorld", "([Ljava/util/List;)I", false));
                  out.add(new MethodInsnNode(184, Type.getInternalName(String.class), "valueOf", "(I)Ljava/lang/String;", false));
                  continue;
               }
            }

            out.add(node);
         }
      }

      return success;
   }

   public static int plus(int i) {
      i++;
      return i == 3 ? ++i : i;
   }
}
