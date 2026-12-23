package com.fiskmods.heroes.client.render.entity.player;

import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.mojang.authlib.GameProfile;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.scoreboard.Score;
import net.minecraft.scoreboard.ScoreObjective;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StringUtils;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import net.minecraftforge.client.event.RenderPlayerEvent.Post;
import net.minecraftforge.client.event.RenderPlayerEvent.Pre;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class RenderDisplayMannequin extends RenderPlayer {
   private static final Logger LOGGER = LogManager.getLogger();
   public static final int PASS_ENCHANT_GLINT = 15;
   public static final int PASS_OVERLAY = 16;

   public RenderDisplayMannequin() {
   }

   protected void doRender(EntityDisplayStandBaseClient entity, double x, double y, double z, float f, float partialTicks) {
      if (!MinecraftForge.EVENT_BUS.post(new Pre(entity, this, partialTicks))) {
         this.field_77108_b.field_78118_o = this.field_77111_i.field_78118_o = this.field_77109_a.field_78118_o = false;
         this.field_77108_b.field_78117_n = this.field_77111_i.field_78117_n = this.field_77109_a.field_78117_n = false;
         this.field_77108_b.field_78120_m = this.field_77111_i.field_78120_m = this.field_77109_a.field_78120_m = 0;
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         this.doRenderSuper(entity, x, y - entity.field_70129_M, z, f, partialTicks);
         MinecraftForge.EVENT_BUS.post(new Post(entity, this, partialTicks));
      }
   }

   protected void doRenderSuper(EntityDisplayStandBaseClient entity, double x, double y, double z, float f, float partialTicks) {
      if (!MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderLivingEvent.Pre(entity, this, x, y, z))) {
         GL11.glPushMatrix();
         GL11.glDisable(2884);
         this.field_77045_g.field_78095_p = this.func_77040_d(entity, partialTicks);
         if (this.field_77046_h != null) {
            this.field_77046_h.field_78095_p = this.field_77045_g.field_78095_p;
         }

         this.field_77045_g.field_78093_q = false;
         if (this.field_77046_h != null) {
            this.field_77046_h.field_78093_q = this.field_77045_g.field_78093_q;
         }

         this.field_77045_g.field_78091_s = entity.func_70631_g_();
         if (this.field_77046_h != null) {
            this.field_77046_h.field_78091_s = this.field_77045_g.field_78091_s;
         }

         try {
            float ticks = this.func_77044_a(entity, partialTicks);
            this.renderLivingAt(entity, x, y, z);
            this.rotateCorpse(entity, ticks, 0.0F, partialTicks);
            GL11.glEnable(3008);
            GL11.glEnable(32826);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            this.func_77041_b(entity, partialTicks);
            GL11.glTranslatef(0.0F, -1.5078125F, 0.0F);
            this.func_77036_a(entity, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0625F);

            for (int slot = 0; slot < 4; slot++) {
               int pass = this.func_77032_a(entity, slot, partialTicks);
               if (pass > 0) {
                  this.field_77046_h.func_78088_a(entity, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0625F);
                  if ((pass & 240) == 16) {
                     this.func_82408_c(entity, slot, partialTicks);
                     this.field_77046_h.func_78088_a(entity, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0625F);
                  }

                  if ((pass & 15) == 15) {
                     float scale1 = 0.33333334F;
                     this.func_110776_a(TextureHelper.RES_ITEM_GLINT);
                     GL11.glEnable(3042);
                     GL11.glDepthFunc(514);
                     GL11.glDepthMask(false);

                     for (int layer = 0; layer < 2; layer++) {
                        GL11.glDisable(2896);
                        GL11.glBlendFunc(768, 1);
                        GL11.glMatrixMode(5890);
                        GL11.glLoadIdentity();
                        GL11.glScalef(scale1, scale1, scale1);
                        GL11.glRotatef(30 - layer * 60, 0.0F, 0.0F, 1.0F);
                        GL11.glTranslatef(0.0F, ticks * (0.001F + layer * 0.003F) * 20.0F, 0.0F);
                        GL11.glMatrixMode(5888);
                        GL11.glColor4f(0.38F, 0.19F, 0.608F, 1.0F);
                        this.field_77046_h.func_78088_a(entity, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0625F);
                     }

                     GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
                     GL11.glMatrixMode(5890);
                     GL11.glDepthMask(true);
                     GL11.glLoadIdentity();
                     GL11.glMatrixMode(5888);
                     GL11.glEnable(2896);
                     GL11.glDepthFunc(515);
                  }

                  GL11.glDisable(3042);
                  GL11.glEnable(3008);
               }
            }

            GL11.glDepthMask(true);
            this.renderEquippedItems(entity, partialTicks);
            GL11.glDisable(32826);
            GL11.glPushMatrix();
            GL11.glTranslatef(0.0F, (float)entity.func_70033_W() + entity.func_70047_e(), 0.0F);
            EffectRenderHandler.get(entity).forEach(ex -> ex.effect.doRender(ex, entity, false, false, partialTicks));
            GL11.glPopMatrix();
         } catch (Exception e) {
            LOGGER.error("Couldn't render entity", e);
         }

         GL11.glEnable(2884);
         GL11.glPopMatrix();
         this.func_77033_b(entity, x, y, z);
         MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderLivingEvent.Post(entity, this, x, y, z));
      }
   }

   protected void renderEquippedItems(EntityDisplayStandBaseClient entity, float partialTicks) {
      net.minecraftforge.client.event.RenderPlayerEvent.Specials.Pre event = new net.minecraftforge.client.event.RenderPlayerEvent.Specials.Pre(
         entity, this, partialTicks
      );
      if (!MinecraftForge.EVENT_BUS.post(event)) {
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         ItemStack helmet = entity.field_71071_by.func_70440_f(3);
         if (helmet != null && event.renderHelmet) {
            GL11.glPushMatrix();
            this.field_77109_a.field_78116_c.func_78794_c(0.0625F);
            if (!(helmet.func_77973_b() instanceof ItemBlock)) {
               if (helmet.func_77973_b() == Items.field_151144_bL) {
                  float scale = 1.0625F;
                  GL11.glScalef(scale, -scale, -scale);
                  GameProfile profile = null;
                  if (helmet.func_77942_o()) {
                     NBTTagCompound tag = helmet.func_77978_p();
                     if (tag.func_150297_b("SkullOwner", 10)) {
                        profile = NBTUtil.func_152459_a(tag.func_74775_l("SkullOwner"));
                     } else if (tag.func_150297_b("SkullOwner", 8) && !StringUtils.func_151246_b(tag.func_74779_i("SkullOwner"))) {
                        profile = new GameProfile(null, tag.func_74779_i("SkullOwner"));
                     }
                  }

                  TileEntitySkullRenderer.field_147536_b.func_152674_a(-0.5F, 0.0F, -0.5F, 1, 180.0F, helmet.func_77960_j(), profile);
               }
            } else {
               IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(helmet, ItemRenderType.EQUIPPED);
               boolean is3D = renderer != null && renderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, helmet, ItemRendererHelper.BLOCK_3D);
               if (is3D || RenderBlocks.func_147739_a(Block.func_149634_a(helmet.func_77973_b()).func_149645_b())) {
                  float scale = 0.625F;
                  GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                  GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                  GL11.glScalef(scale, -scale, -scale);
               }

               this.field_76990_c.field_78721_f.func_78443_a(entity, helmet, 0);
            }

            GL11.glPopMatrix();
         }

         ItemStack heldItem = entity.field_71071_by.func_70448_g();
         if (heldItem != null && event.renderItem) {
            GL11.glPushMatrix();
            this.field_77109_a.field_78112_f.func_78794_c(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            EnumAction action = null;
            if (entity.func_71052_bv() > 0) {
               action = heldItem.func_77975_n();
            }

            IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(heldItem, ItemRenderType.EQUIPPED);
            boolean is3D = renderer != null && renderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, heldItem, ItemRendererHelper.BLOCK_3D);
            if (!is3D
               && (!(heldItem.func_77973_b() instanceof ItemBlock) || !RenderBlocks.func_147739_a(Block.func_149634_a(heldItem.func_77973_b()).func_149645_b()))
               )
             {
               if (heldItem.func_77973_b() == Items.field_151031_f) {
                  float scale = 0.625F;
                  GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                  GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                  GL11.glScalef(scale, -scale, scale);
                  GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
               } else if (heldItem.func_77973_b().func_77662_d()) {
                  float scale = 0.625F;
                  if (heldItem.func_77973_b().func_77629_n_()) {
                     GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                     GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                  }

                  if (entity.func_71052_bv() > 0 && action == EnumAction.block) {
                     GL11.glTranslatef(0.05F, 0.0F, -0.1F);
                     GL11.glRotatef(-50.0F, 0.0F, 1.0F, 0.0F);
                     GL11.glRotatef(-10.0F, 1.0F, 0.0F, 0.0F);
                     GL11.glRotatef(-60.0F, 0.0F, 0.0F, 1.0F);
                  }

                  GL11.glTranslatef(0.0F, 0.1875F, 0.0F);
                  GL11.glScalef(scale, -scale, scale);
                  GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
               } else {
                  float scale = 0.375F;
                  GL11.glTranslatef(0.25F, 0.1875F, -0.1875F);
                  GL11.glScalef(scale, scale, scale);
                  GL11.glRotatef(60.0F, 0.0F, 0.0F, 1.0F);
                  GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(20.0F, 0.0F, 0.0F, 1.0F);
               }
            } else {
               float scale = 0.5F;
               GL11.glTranslatef(0.0F, 0.1875F, -0.3125F);
               scale *= 0.75F;
               GL11.glRotatef(20.0F, 1.0F, 0.0F, 0.0F);
               GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
               GL11.glScalef(-scale, -scale, scale);
            }

            if (heldItem.func_77973_b().func_77623_v()) {
               for (int pass = 0; pass < heldItem.func_77973_b().getRenderPasses(heldItem.func_77960_j()); pass++) {
                  int color = heldItem.func_77973_b().func_82790_a(heldItem, pass);
                  float r = (color >> 16 & 0xFF) / 255;
                  float g = (color >> 8 & 0xFF) / 255;
                  float b = (color & 0xFF) / 255;
                  GL11.glColor4f(r, g, b, 1.0F);
                  this.field_76990_c.field_78721_f.func_78443_a(entity, heldItem, pass);
               }
            } else {
               int color = heldItem.func_77973_b().func_82790_a(heldItem, 0);
               float r = (color >> 16 & 0xFF) / 255;
               float g = (color >> 8 & 0xFF) / 255;
               float b = (color & 0xFF) / 255;
               GL11.glColor4f(r, g, b, 1.0F);
               this.field_76990_c.field_78721_f.func_78443_a(entity, heldItem, 0);
            }

            GL11.glPopMatrix();
         }

         MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderPlayerEvent.Specials.Post(entity, this, partialTicks));
      }
   }

   protected void renderNametag(EntityDisplayStandBaseClient entity, double x, double y, double z, String text, float yOffset, double dist) {
      if (dist < 100.0) {
         Scoreboard scoreboard = entity.func_96123_co();
         ScoreObjective scoreobjective = scoreboard.func_96539_a(2);
         if (scoreobjective != null) {
            Score score = scoreboard.func_96529_a(entity.func_70005_c_(), scoreobjective);
            if (entity.func_70608_bn()) {
               this.func_147906_a(entity, score.func_96652_c() + " " + scoreobjective.func_96678_d(), x, y - 1.5, z, 64);
            } else {
               this.func_147906_a(entity, score.func_96652_c() + " " + scoreobjective.func_96678_d(), x, y, z, 64);
            }

            y += this.func_76983_a().field_78288_b * 1.15F * yOffset;
         }
      }

      this.func_147906_a(entity, text, x, y, z, 64);
   }

   protected void renderLivingAt(EntityDisplayStandBaseClient entity, double x, double y, double z) {
      GL11.glTranslatef((float)x, (float)y, (float)z);
   }

   protected void rotateCorpse(EntityDisplayStandBaseClient entity, float f, float f1, float partialTicks) {
      GL11.glRotatef(180.0F - f1, 0.0F, 1.0F, 0.0F);
      String s = EnumChatFormatting.func_110646_a(entity.func_70005_c_());
      if ((s.equals("Dinnerbone") || s.equals("Grumm")) && (!(entity instanceof EntityPlayer) || !entity.func_82238_cc())) {
         GL11.glTranslatef(0.0F, entity.field_70131_O + 0.1F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      }
   }

   protected void func_96449_a(EntityLivingBase entity, double x, double y, double z, String text, float yOffset, double dist) {
      this.renderNametag((EntityDisplayStandBaseClient)entity, x, y, z, text, yOffset, dist);
   }

   protected void func_77029_c(EntityLivingBase entity, float partialTicks) {
      this.renderEquippedItems((EntityDisplayStandBaseClient)entity, partialTicks);
   }

   protected void func_77043_a(EntityLivingBase entity, float f, float f1, float partialTicks) {
      this.rotateCorpse((EntityDisplayStandBaseClient)entity, f, f1, partialTicks);
   }

   protected void func_77039_a(EntityLivingBase entity, double x, double y, double z) {
      this.renderLivingAt((EntityDisplayStandBaseClient)entity, x, y, z);
   }

   public void func_76986_a(AbstractClientPlayer player, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityDisplayStandBaseClient)player, x, y, z, f, partialTicks);
   }

   public void func_76986_a(EntityLivingBase entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityDisplayStandBaseClient)entity, x, y, z, f, partialTicks);
   }

   public void func_76986_a(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityDisplayStandBaseClient)entity, x, y, z, f, partialTicks);
   }
}
