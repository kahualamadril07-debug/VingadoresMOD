package com.fiskmods.heroes.asm.transformers;

import com.fiskmods.heroes.client.render.IOffhandRender;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.VarInsnNode;

public class CTItemRenderer extends SHClassTransformer {
   private String varItemRenderer;

   public CTItemRenderer() {
   }

   @Override
   public void setupMappings() {
      this.varItemRenderer = map("bly", "net/minecraft/client/renderer/ItemRenderer");
      this.visit("net.minecraft.client.renderer.ItemRenderer");
      this.addInterface(() -> IOffhandRender.class);
      this.addSetter("setItemToRenderSH", map("field_78453_b", "itemToRender"), "L" + varItemStack + ";");
      this.addSetter("setEquippedProgressSH", map("field_78454_c", "equippedProgress"), "F");
      this.addSetter("setPrevEquippedProgressSH", map("field_78451_d", "prevEquippedProgress"), "F");
      this.addGetter("getItemToRenderSH", map("field_78453_b", "itemToRender"), "L" + varItemStack + ";");
      this.addGetter("getEquippedProgressSH", map("field_78454_c", "equippedProgress"), "F");
      this.addGetter("getPrevEquippedProgressSH", map("field_78451_d", "prevEquippedProgress"), "F");
      this.patchMethod("a", "renderItemInFirstPerson", "(F)V", this::renderItemInFirstPerson);
   }

   public boolean renderItemInFirstPerson(InsnList in, InsnList out) {
      boolean flag = false;
      boolean flag1 = false;
      int success = 0;

      for (AbstractInsnNode node : in.toArray()) {
         if (node instanceof MethodInsnNode) {
            MethodInsnNode methodNode = (MethodInsnNode)node;
            if (methodNode.getOpcode() == 182
               && methodNode.owner.equals(map("bjk", "net/minecraft/client/entity/EntityClientPlayerMP"))
               && methodNode.name.equals(map("k", "getSwingProgress"))
               && methodNode.desc.equals("(F)F")) {
               success++;
               out.add(node);
               out.add(new VarInsnNode(25, 3));
               out.add(new VarInsnNode(23, 1));
               out.add(new MethodInsnNode(184, "com/fiskmods/heroes/asm/ASMHooksClient", "getFPSwingProgress", "(FL" + varLivingBase + ";F)F", false));
               continue;
            }
         }

         if (node instanceof FieldInsnNode) {
            FieldInsnNode fieldNode = (FieldInsnNode)node;
            if (fieldNode.getOpcode() == 180
               && fieldNode.owner.equals(this.varItemRenderer)
               && fieldNode.name.equals(map("e", "itemToRender"))
               && fieldNode.desc.equals("L" + varItemStack + ";")) {
               flag1 = true;
               out.add(node);
               out.add(new VarInsnNode(25, 3));
               out.add(
                  new MethodInsnNode(
                     184,
                     "com/fiskmods/heroes/asm/ASMHooksClient",
                     "getFPHeldItem",
                     "(L" + varItemStack + ";L" + varLivingBase + ";)L" + varItemStack + ";",
                     false
                  )
               );
               continue;
            }
         }

         if (node.getOpcode() == 177) {
            flag = true;
            out.add(new VarInsnNode(25, 0));
            out.add(new VarInsnNode(23, 1));
            out.add(new MethodInsnNode(184, "com/fiskmods/heroes/client/SHRenderHooks", "renderItemInFirstPerson", "(L" + this.varItemRenderer + ";F)V", false));
         }

         out.add(node);
      }

      return flag && flag1 && success >= 6;
   }
}
