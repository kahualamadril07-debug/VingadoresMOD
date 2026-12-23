package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.entity.ModelCreetle;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.util.SHRenderHelper;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderCreetle extends RenderLiving {
   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/entity/creetle.png");
   private static final ResourceLocation TEXTURE_EYES = new ResourceLocation("fiskheroes", "textures/entity/creetle_eyes.png");
   private final ModelCreetle creetleModel;

   public RenderCreetle() {
      super(new ModelCreetle(), 0.35F);
      this.func_77042_a(this.creetleModel = (ModelCreetle)this.field_77045_g);
   }

   protected void func_77041_b(EntityLivingBase entity, float partialTicks) {
      float scale = ((EntityCreetle)entity).getSize();
      GL11.glScalef(scale, scale, scale);
   }

   protected void func_77029_c(EntityLivingBase entity, float partialTicks) {
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      super.func_77029_c(entity, partialTicks);
      ItemStack held = entity.func_70694_bm();
      if (held != null && held.func_77973_b() != null) {
         Item item = held.func_77973_b();
         GL11.glPushMatrix();
         this.creetleModel.body.func_78794_c(0.0625F);
         this.creetleModel.legR3.func_78794_c(0.0625F);
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(held, ItemRenderType.EQUIPPED);
         boolean is3D = customRenderer != null && customRenderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, held, ItemRendererHelper.BLOCK_3D);
         if (!(item instanceof ItemBlock) || !is3D && !RenderBlocks.func_147739_a(Block.func_149634_a(item).func_149645_b())) {
            if (item == Items.field_151031_f) {
               float f1 = 0.625F;
               GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
               GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(f1, -f1, f1);
               GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (item.func_77662_d()) {
               float f1 = 0.625F;
               if (item.func_77629_n_()) {
                  GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                  GL11.glTranslatef(0.0F, -0.125F, 0.0F);
               }

               this.func_82422_c();
               GL11.glScalef(f1, -f1, f1);
               GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else {
               float f1 = 0.375F;
               GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
               GL11.glScalef(f1, f1, f1);
               GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
               GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
            }
         } else {
            float f1 = 0.5F;
            GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
            f1 *= 0.75F;
            GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(-f1, -f1, f1);
         }

         GL11.glTranslatef(-0.9F, 0.0F, 1.7F);
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-20.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
         SHRenderHooks.renderItemAllPasses(entity, held, this.field_76990_c.field_78721_f, ItemRenderType.EQUIPPED);
         GL11.glPopMatrix();
      }
   }

   protected void func_82422_c() {
      GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
   }

   protected int shouldRenderPass(EntityCreetle entity, int pass, float partialTicks) {
      if (pass == 0 && entity.isAngry()) {
         this.func_110776_a(TEXTURE_EYES);
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glBlendFunc(770, 32772);
         OpenGlHelper.func_148821_a(770, 771, 1, 0);
         GL11.glBlendFunc(770, 1);
         if (entity.func_82150_aj()) {
            GL11.glDepthMask(false);
         } else {
            GL11.glDepthMask(true);
         }

         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         SHRenderHelper.setLighting(15728880);
         return 1;
      } else {
         if (pass == 1 && entity.isAngry()) {
            SHRenderHelper.resetLighting();
         }

         GL11.glEnable(2896);
         GL11.glBlendFunc(770, 771);
         return -1;
      }
   }

   protected float func_77037_a(EntityLivingBase entity) {
      return 180.0F;
   }

   protected ResourceLocation func_110775_a(Entity entity) {
      return TEXTURE;
   }

   protected int func_77032_a(EntityLivingBase entity, int pass, float partialTicks) {
      return this.shouldRenderPass((EntityCreetle)entity, pass, partialTicks);
   }
}
