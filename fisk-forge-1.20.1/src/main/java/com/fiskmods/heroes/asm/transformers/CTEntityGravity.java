package com.fiskmods.heroes.asm.transformers;

import java.util.List;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.LdcInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public abstract class CTEntityGravity extends SHClassTransformer {
   private final String[] classPaths;
   private final double cstValue;
   protected boolean invert;

   public static void register(List<Class<?>> list) {
      list.add(CTEntityGravity.StandardItem.class);
      list.add(CTEntityGravity.Firework.class);
   }

   public CTEntityGravity(double cst, String... classes) {
      this.classPaths = classes;
      this.cstValue = cst;
   }

   @Override
   public void setupMappings() {
      for (String path : this.classPaths) {
         this.visit(path);
         this.patchMethod("h", "onUpdate", "()V", this::onUpdate);
      }
   }

   public boolean onUpdate(InsnList in, InsnList out) {
      boolean success = false;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof LdcInsnNode) {
            LdcInsnNode ldcNode = (LdcInsnNode)node;
            if (ldcNode.cst instanceof Double && (Double)ldcNode.cst == this.cstValue) {
               success = true;
               out.add(node);
               out.add(new VarInsnNode(25, 0));
               out.add(
                  new MethodInsnNode(
                     184, "com/fiskmods/heroes/asm/ASMHooks", this.invert ? "getEntityAcceleration" : "getEntityGravity", "(DL" + varEntity + ";)D", false
                  )
               );
               continue;
            }
         }

         out.add(node);
      }

      return success;
   }

   public static class Firework extends CTEntityGravity {
      public Firework() {
         super(0.04, "net.minecraft.entity.item.EntityFireworkRocket");
         this.invert = true;
      }
   }

   public static class StandardItem extends CTEntityGravity {
      public StandardItem() {
         super(
            0.04F,
            "net.minecraft.entity.item.EntityFallingBlock",
            "net.minecraft.entity.item.EntityItem",
            "net.minecraft.entity.item.EntityMinecart",
            "net.minecraft.entity.item.EntityTNTPrimed"
         );
      }
   }
}
