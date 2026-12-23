package com.fiskmods.heroes.client.render.entity.player;

import com.fiskmods.heroes.client.render.effect.EffectRenderHandler;
import com.fiskmods.heroes.client.texture.TextureHelper;
import com.fiskmods.heroes.common.entity.player.EntityDisplayStandBaseClient;
import com.mojang.authlib.GameProfile;
import com.fiskmods.heroes.common.network.Side;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.world.level.block.Block;
import net.minecraft.client.AbstractClientPlayer;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.tileentity.TileEntitySkullRenderer;
import net.minecraft.world.level.entity.Entity;
import net.minecraft.world.level.entity.LivingEntity;
import net.minecraft.world.level.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.EnumAction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NBTUtil;
import net.minecraft.world.scores.Score;
import net.minecraft.world.scores.ScoreObjective;
import net.minecraft.world.scores.Scoreboard;
import com.fiskmods.heroes.common.compat.EnumChatFormatting;
import org.apache.commons.lang3.StringUtils;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRenderType;
import net.minecraftforge.client.extensions.common.IClientItemExtensions.ItemRendererHelper;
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
         this.modelArmorChestplate.aimedBow = this.modelArmor.aimedBow = this.modelBipedMain.aimedBow = false;
         this.modelArmorChestplate.isSneak = this.modelArmor.isSneak = this.modelBipedMain.isSneak = false;
         this.modelArmorChestplate.heldItemRight = this.modelArmor.heldItemRight = this.modelBipedMain.heldItemRight = 0;
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         this.doRenderSuper(entity, x, y - entity.yOffset, z, f, partialTicks);
         MinecraftForge.EVENT_BUS.post(new Post(entity, this, partialTicks));
      }
   }

   protected void doRenderSuper(EntityDisplayStandBaseClient entity, double x, double y, double z, float f, float partialTicks) {
      if (!MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderLivingEvent.Pre(entity, this, x, y, z))) {
         GL11.glPushMatrix();
         GL11.glDisable(2884);
         this.mainModel.swingProgress = this.getSwingProgress(entity, partialTicks);
         if (this.renderPassModel != null) {
            this.renderPassModel.swingProgress = this.mainModel.swingProgress;
         }

         this.mainModel.isRiding = false;
         if (this.renderPassModel != null) {
            this.renderPassModel.isRiding = this.mainModel.isRiding;
         }

         this.mainModel.isChild = entity.isChild();
         if (this.renderPassModel != null) {
            this.renderPassModel.isChild = this.mainModel.isChild;
         }

         try {
            float ticks = this.handleRotationFloat(entity, partialTicks);
            this.renderLivingAt(entity, x, y, z);
            this.rotateCorpse(entity, ticks, 0.0F, partialTicks);
            GL11.glEnable(3008);
            GL11.glEnable(32826);
            GL11.glScalef(-1.0F, -1.0F, 1.0F);
            this.preRenderCallback(entity, partialTicks);
            GL11.glTranslatef(0.0F, -1.5078125F, 0.0F);
            this.renderModel(entity, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0625F);

            for (int slot = 0; slot < 4; slot++) {
               int pass = this.shouldRenderPass(entity, slot, partialTicks);
               if (pass > 0) {
                  this.renderPassModel.render(entity, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0625F);
                  if ((pass & 240) == 16) {
                     this.func_82408_c(entity, slot, partialTicks);
                     this.renderPassModel.render(entity, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0625F);
                  }

                  if ((pass & 15) == 15) {
                     float scale1 = 0.33333334F;
                     this.bindTexture(TextureHelper.RES_ITEM_GLINT);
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
                        this.renderPassModel.render(entity, 0.0F, 0.0F, ticks, 0.0F, 0.0F, 0.0625F);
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
            GL11.glTranslatef(0.0F, (float)entity.getYOffset() + entity.getEyeHeight(), 0.0F);
            EffectRenderHandler.get(entity).forEach(ex -> ex.effect.doRender(ex, entity, false, false, partialTicks));
            GL11.glPopMatrix();
         } catch (Exception e) {
            LOGGER.error("Couldn't render entity", e);
         }

         GL11.glEnable(2884);
         GL11.glPopMatrix();
         this.passSpecialRender(entity, x, y, z);
         MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderLivingEvent.Post(entity, this, x, y, z));
      }
   }

   protected void renderEquippedItems(EntityDisplayStandBaseClient entity, float partialTicks) {
      net.minecraftforge.client.event.RenderPlayerEvent.Specials.Pre event = new net.minecraftforge.client.event.RenderPlayerEvent.Specials.Pre(
         entity, this, partialTicks
      );
      if (!MinecraftForge.EVENT_BUS.post(event)) {
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         ItemStack helmet = entity.inventory.armorItemInSlot(3);
         if (helmet != null && event.renderHelmet) {
            GL11.glPushMatrix();
            this.modelBipedMain.bipedHead.postRender(0.0625F);
            if (!(helmet.getItem() instanceof BlockItem)) {
               if (helmet.getItem() == Items.skull) {
                  float scale = 1.0625F;
                  GL11.glScalef(scale, -scale, -scale);
                  GameProfile profile = null;
                  if (helmet.hasTagCompound()) {
                     CompoundTag tag = helmet.getTagCompound();
                     if (tag.hasKey("SkullOwner", 10)) {
                        profile = NBTUtil.readGameProfileFromNBT(tag.getCompoundTag("SkullOwner"));
                     } else if (tag.hasKey("SkullOwner", 8) && !StringUtils.isNullOrEmpty(tag.getString("SkullOwner"))) {
                        profile = new GameProfile(null, tag.getString("SkullOwner"));
                     }
                  }

                  TileEntitySkullRenderer.field_147536_b.func_152674_a(-0.5F, 0.0F, -0.5F, 1, 180.0F, helmet.getMetadata(), profile);
               }
            } else {
               IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(helmet, ItemRenderType.EQUIPPED);
               boolean is3D = renderer != null && renderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, helmet, ItemRendererHelper.BLOCK_3D);
               if (is3D || RenderBlocks.renderItemIn3d(Block.getBlockFromItem(helmet.getItem()).getRenderType())) {
                  float scale = 0.625F;
                  GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                  GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                  GL11.glScalef(scale, -scale, -scale);
               }

               this.renderManager.itemRenderer.renderItem(entity, helmet, 0);
            }

            GL11.glPopMatrix();
         }

         ItemStack heldItem = entity.inventory.getCurrentItem();
         if (heldItem != null && event.renderItem) {
            GL11.glPushMatrix();
            this.modelBipedMain.bipedRightArm.postRender(0.0625F);
            GL11.glTranslatef(-0.0625F, 0.4375F, 0.0625F);
            EnumAction action = null;
            if (entity.getItemInUseCount() > 0) {
               action = heldItem.getItemUseAction();
            }

            IItemRenderer renderer = MinecraftForgeClient.getItemRenderer(heldItem, ItemRenderType.EQUIPPED);
            boolean is3D = renderer != null && renderer.shouldUseRenderHelper(ItemRenderType.EQUIPPED, heldItem, ItemRendererHelper.BLOCK_3D);
            if (!is3D
               && (!(heldItem.getItem() instanceof BlockItem) || !RenderBlocks.renderItemIn3d(Block.getBlockFromItem(heldItem.getItem()).getRenderType()))
               )
             {
               if (heldItem.getItem() == Items.bow) {
                  float scale = 0.625F;
                  GL11.glTranslatef(0.0F, 0.125F, 0.3125F);
                  GL11.glRotatef(-20.0F, 0.0F, 1.0F, 0.0F);
                  GL11.glScalef(scale, -scale, scale);
                  GL11.glRotatef(-100.0F, 1.0F, 0.0F, 0.0F);
                  GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
               } else if (heldItem.getItem().isFull3D()) {
                  float scale = 0.625F;
                  if (heldItem.getItem().shouldRotateAroundWhenRendering()) {
                     GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
                     GL11.glTranslatef(0.0F, -0.125F, 0.0F);
                  }

                  if (entity.getItemInUseCount() > 0 && action == EnumAction.block) {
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

            if (heldItem.getItem().requiresMultipleRenderPasses()) {
               for (int pass = 0; pass < heldItem.getItem().getRenderPasses(heldItem.getMetadata()); pass++) {
                  int color = heldItem.getItem().getColorFromItemStack(heldItem, pass);
                  float r = (color >> 16 & 0xFF) / 255;
                  float g = (color >> 8 & 0xFF) / 255;
                  float b = (color & 0xFF) / 255;
                  GL11.glColor4f(r, g, b, 1.0F);
                  this.renderManager.itemRenderer.renderItem(entity, heldItem, pass);
               }
            } else {
               int color = heldItem.getItem().getColorFromItemStack(heldItem, 0);
               float r = (color >> 16 & 0xFF) / 255;
               float g = (color >> 8 & 0xFF) / 255;
               float b = (color & 0xFF) / 255;
               GL11.glColor4f(r, g, b, 1.0F);
               this.renderManager.itemRenderer.renderItem(entity, heldItem, 0);
            }

            GL11.glPopMatrix();
         }

         MinecraftForge.EVENT_BUS.post(new net.minecraftforge.client.event.RenderPlayerEvent.Specials.Post(entity, this, partialTicks));
      }
   }

   protected void renderNametag(EntityDisplayStandBaseClient entity, double x, double y, double z, String text, float yOffset, double dist) {
      if (dist < 100.0) {
         Scoreboard scoreboard = entity.getWorldScoreboard();
         ScoreObjective scoreobjective = scoreboard.getObjectiveInDisplaySlot(2);
         if (scoreobjective != null) {
            Score score = scoreboard.getValueFromObjective(entity.getCommandSenderName(), scoreobjective);
            if (entity.isPlayerSleeping()) {
               this.renderLivingLabel(entity, score.getScorePoints() + " " + scoreobjective.getDisplayName(), x, y - 1.5, z, 64);
            } else {
               this.renderLivingLabel(entity, score.getScorePoints() + " " + scoreobjective.getDisplayName(), x, y, z, 64);
            }

            y += this.getFontRendererFromRenderManager().FONT_HEIGHT * 1.15F * yOffset;
         }
      }

      this.renderLivingLabel(entity, text, x, y, z, 64);
   }

   protected void renderLivingAt(EntityDisplayStandBaseClient entity, double x, double y, double z) {
      GL11.glTranslatef((float)x, (float)y, (float)z);
   }

   protected void rotateCorpse(EntityDisplayStandBaseClient entity, float f, float f1, float partialTicks) {
      GL11.glRotatef(180.0F - f1, 0.0F, 1.0F, 0.0F);
      String s = EnumChatFormatting.getTextWithoutFormattingCodes(entity.getCommandSenderName());
      if ((s.equals("Dinnerbone") || s.equals("Grumm")) && (!(entity instanceof Player) || !entity.getHideCape())) {
         GL11.glTranslatef(0.0F, entity.height + 0.1F, 0.0F);
         GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      }
   }

   protected void renderOffsetLivingLabel(LivingEntity entity, double x, double y, double z, String text, float yOffset, double dist) {
      this.renderNametag((EntityDisplayStandBaseClient)entity, x, y, z, text, yOffset, dist);
   }

   protected void renderEquippedItems(LivingEntity entity, float partialTicks) {
      this.renderEquippedItems((EntityDisplayStandBaseClient)entity, partialTicks);
   }

   protected void rotateCorpse(LivingEntity entity, float f, float f1, float partialTicks) {
      this.rotateCorpse((EntityDisplayStandBaseClient)entity, f, f1, partialTicks);
   }

   protected void renderLivingAt(LivingEntity entity, double x, double y, double z) {
      this.renderLivingAt((EntityDisplayStandBaseClient)entity, x, y, z);
   }

   public void doRender(AbstractClientPlayer player, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityDisplayStandBaseClient)player, x, y, z, f, partialTicks);
   }

   public void doRender(LivingEntity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityDisplayStandBaseClient)entity, x, y, z, f, partialTicks);
   }

   public void doRender(Entity entity, double x, double y, double z, float f, float partialTicks) {
      this.doRender((EntityDisplayStandBaseClient)entity, x, y, z, f, partialTicks);
   }
}
