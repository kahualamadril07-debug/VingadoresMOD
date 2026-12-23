package com.fiskmods.heroes.client.render.entity;

import com.fiskmods.heroes.client.SHRenderHooks;
import com.fiskmods.heroes.client.model.entity.ModelCreetle;
import com.fiskmods.heroes.common.entity.EntityCreetle;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderCreetle extends RenderLiving {
   private static final ResourceLocation TEXTURE = new ResourceLocation("fiskheroes", "textures/entity/creetle.png");
   private static final ResourceLocation TEXTURE_EYES = new ResourceLocation("fiskheroes", "textures/entity/creetle_eyes.png");
   private final ModelCreetle creetleModel;

   public RenderCreetle() {
      super(new ModelCreetle(), 0.35F);
      this.setRenderPassModel(this.creetleModel = (ModelCreetle)this.mainModel);
   }

   protected void preRenderCallback(LivingEntity entity, float partialTicks) {
      float scale = ((EntityCreetle)entity).getSize();
      GL11.glScalef(scale, scale, scale);
   }

   protected void renderEquippedItems(LivingEntity entity, float partialTicks) {
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      super.renderEquippedItems(entity, partialTicks);
      ItemStack held = entity.getHeldItem();
      if (held != null && held.getItem() != null) {
         Item item = held.getItem();
         GL11.glPushMatrix();
         this.creetleModel.body.postRender(0.0625F);
         this.creetleModel.legR3.postRender(0.0625F);
         IItemRenderer customRenderer = MinecraftForgeClient.getItemRenderer(held, ItemRenderType.EQUIPPED);
         boolean is3D = customRenderer != null && customRenderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, held, ItemRendererHelper.BLOCK_3D);
         if (!(item instanceof BlockItem) || !is3D && !RenderBlocks.renderItemIn3d(Block.getBlockFromItem(item).getRenderType())) {
            if (item == Items.bow) {
               float f1 = 0.625F;
               GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
               GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(f1, -f1, f1);
               GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
            } else if (item.isFull3D()) {
               float f1 = 0.625F;
               if (item.shouldRotateAroundWhenRendering()) {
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
         SHRenderHooks.renderItemAllPasses(entity, held, this.renderManager.itemRenderer, ItemRenderType.EQUIPPED);
         GL11.glPopMatrix();
      }
   }

   protected void func_82422_c() {
      GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
   }

   protected int shouldRenderPass(EntityCreetle entity, int pass, float partialTicks) {
      if (pass == 0 && entity.isAngry()) {
         this.bindTexture(TEXTURE_EYES);
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glBlendFunc(770, 32772);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glBlendFunc(770, 1);
         if (entity.isInvisible()) {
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

   protected float getDeathMaxRotation(LivingEntity entity) {
      return 180.0F;
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return TEXTURE;
   }

   protected int shouldRenderPass(LivingEntity entity, int pass, float partialTicks) {
      return this.shouldRenderPass((EntityCreetle)entity, pass, partialTicks);
   }
}
