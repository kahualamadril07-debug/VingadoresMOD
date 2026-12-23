package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.common.network.Side;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.InsnNode;
import org.objectweb.asm.tree.IntInsnNode;
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTWorld extends SHClassTransformer {
   public CTWorld() {
   }

   @Override
   public void setupMappings() {
      this.visit("net.minecraft.world.World");
      this.patchMethod("b", "tick", "()V", this::tick);
      this.patchMethod("d", "setBlock", "(IIIL" + varBlock + ";II)Z", this::setBlock);
      this.patchMethod("b", "getClosestVulnerablePlayerToEntity", "(L" + varEntity + ";D)L" + varPlayer + ";", this::getClosestVulnerablePlayerToEntity);
      this.rerouteReturn("g", "getIndirectPowerLevelTo", "(IIII)I", 172, this::getIndirectPowerLevelTo);
      this.rerouteReturn("v", "isBlockIndirectlyGettingPowered", "(III)Z", 172, this::isBlockIndirectlyGettingPowered);
      this.rerouteReturn("e", "removeEntity", "(L" + varEntity + ";)V", 177, this::removeEntity);
      this.sideOnly(Side.CLIENT);
      this.rerouteReturn("a", "getSkyBlockTypeBrightness", "(L" + varSkyBlock + ";III)I", 172, this::getSkyBlockTypeBrightness);
   }

   public boolean tick(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (!success) {
            success = true;
            out.add(new VarInsnNode(25, 0));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "skipWeatherTick", "(L" + varWorld + ";)Z", false));
            LabelNode l = new LabelNode();
            out.add(new JumpInsnNode(153, l));
            out.add(new InsnNode(177));
            out.add(l);
         }

         out.add(node);
      }

      return success;
   }

   public boolean setBlock(InsnList in, InsnList out) {
      boolean success1 = false;
      boolean success2 = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof IntInsnNode) {
            IntInsnNode intNode = (IntInsnNode)node;
            if (intNode.operand == 256) {
               success1 = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(new VarInsnNode(21, 1));
               out.add(new VarInsnNode(21, 2));
               out.add(new VarInsnNode(21, 3));
               out.add(new VarInsnNode(25, 4));
               out.add(new VarInsnNode(21, 5));
               out.add(new VarInsnNode(21, 6));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "skipSetBlock", "(IL" + varWorld + ";IIIL" + varBlock + ";II)I", false));
               continue;
            }
         }

         if (node instanceof VarInsnNode && ((VarInsnNode)node).var == 4) {
            success2 = true;
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(21, 1));
            out.add(new VarInsnNode(21, 2));
            out.add(new VarInsnNode(21, 3));
            out.add(new VarInsnNode(25, 4));
            out.add(new VarInsnNode(21, 5));
            out.add(new VarInsnNode(21, 6));
            out.add(
               new MethodInsnNode(
                  184, "com/fiskmods/heroes/asm/ASMHooks", "replaceSetBlock", "(L" + varWorld + ";IIIL" + varBlock + ";II)L" + varBlock + ";", false
               )
            );
         } else {
            out.add(node);
         }
      }

      return success1 && success2;
   }

   public boolean getClosestVulnerablePlayerToEntity(InsnList in, InsnList out) {
      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof VarInsnNode && ((VarInsnNode)node).var == 0) {
            out.add(node);
            out.add(new VarInsnNode(25, 1));
         } else if (node instanceof MethodInsnNode) {
            out.add(
               new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getClosestVulnerablePlayer", "(L" + varEntity + ";DDDD)L" + varPlayer + ";", false)
            );
         } else {
            out.add(node);
         }
      }

      return true;
   }

   public void getIndirectPowerLevelTo(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new VarInsnNode(25, 5));
      out.add(new VarInsnNode(21, 1));
      out.add(new VarInsnNode(21, 2));
      out.add(new VarInsnNode(21, 3));
      out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "getIndirectPowerLevelTo", "(IL" + varWorld + ";L" + varBlock + ";III)I", false));
   }

   public void isBlockIndirectlyGettingPowered(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new VarInsnNode(21, 1));
      out.add(new VarInsnNode(21, 2));
      out.add(new VarInsnNode(21, 3));
      out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "isBlockIndirectlyGettingPowered", "(ZL" + varWorld + ";III)Z", false));
   }

   public void getSkyBlockTypeBrightness(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new VarInsnNode(25, 1));
      out.add(new VarInsnNode(21, 2));
      out.add(new VarInsnNode(21, 3));
      out.add(new VarInsnNode(21, 4));
      out.add(
         new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getSkyBlockTypeBrightness", "(IL" + varWorld + ";L" + varSkyBlock + ";III)I", false)
      );
   }

   public void removeEntity(InsnList out) {
      out.add(new VarInsnNode(25, 0));
      out.add(new VarInsnNode(25, 1));
      out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooks", "onEntityRemoved", "(L" + varWorld + ";L" + varEntity + ";)V", false));
   }
}
