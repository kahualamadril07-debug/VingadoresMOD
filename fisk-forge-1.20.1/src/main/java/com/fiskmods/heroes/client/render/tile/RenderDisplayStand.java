package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelMannequin;
import com.fiskmods.heroes.common.block.BlockDisplayStand;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import com.fiskmods.heroes.client.compat.ModelBiped;
import com.fiskmods.heroes.client.compat.RenderManager;
import com.fiskmods.heroes.client.compat.TileEntitySpecialRenderer;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.util.Mth;
import net.minecraft.resources.ResourceLocation;
import com.fiskmods.heroes.client.compat.GL11;

public class RenderDisplayStand extends TileEntitySpecialRenderer {
   private final HumanoidModel model1 = new ModelMannequin(0.5F, false);
   private final HumanoidModel model2 = new ModelMannequin(0.5F, true);
   private final HumanoidModel model3 = new ModelMannequin(0.025F, true);
   private final String[] texturePrefixes = new String[]{"", "clay_"};
   private final ResourceLocation[][] textures = new ResourceLocation[this.texturePrefixes.length][ItemDye.dyeIcons.length + 1];
   private final ResourceLocation[] woodTextures = new ResourceLocation[RotatedPillarBlock.field_150096_a.length];
   private final ResourceLocation glassTexture = new ResourceLocation("fiskheroes", "textures/models/tiles/display_stand/glass_display_mannequin.png");

   public RenderDisplayStand() {
      for (int i = 0; i < this.textures.length; i++) {
         for (int j = 0; j < this.textures[i].length; j++) {
            this.textures[i][j] = new ResourceLocation(
               "fiskheroes",
               String.format(
                  "textures/models/tiles/display_stand/%sdisplay_mannequin%s.png",
                  this.texturePrefixes[i],
                  j == 16 ? "" : "_" + ItemDye.dyeIcons[ItemDye.dyeIcons.length - 1 - j]
               )
            );
         }
      }

      for (int i = 0; i < this.woodTextures.length; i++) {
         this.woodTextures[i] = new ResourceLocation(
            "fiskheroes", String.format("textures/models/tiles/display_stand/display_mannequin_%s.png", RotatedPillarBlock.field_150096_a[i])
         );
      }
   }

   public void render(TileEntityDisplayStand tile, double x, double y, double z, float partialTicks) {
      Block block = tile.blockType;
      int metadata = 0;
      if (tile.getWorld() != null) {
         block = tile.getBlockType();
         metadata = tile.getBlockMetadata();
      }

      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y + 1.49F, (float)z + 0.5F);
      GL11.glScalef(1.0F, -1.0F, -1.0F);
      GL11.glRotatef(metadata * 45, 0.0F, 1.0F, 0.0F);
      if (!BlockDisplayStand.isTop(metadata)) {
         if (tile.getCasing().hasBaseplate()) {
            GL11.glTranslatef(0.0F, -0.0625F, 0.0F);
         }

         try {
            HumanoidModel model = tile.hasUsername() ? (tile.fixHatLayer ? this.model3 : this.model2) : this.model1;
            float scale = 0.9375F;
            if (tile.hasUsername()) {
               ResourceLocation location = AbstractClientPlayer.locationStevePng;
               if (tile.getUsername() != null) {
                  Minecraft mc = Minecraft.getMinecraft();
                  Map map = mc.getSkinManager().loadSkinFromCache(tile.getUsername());
                  if (map.containsKey(Type.SKIN)) {
                     location = mc.getSkinManager().loadSkin((MinecraftProfileTexture)map.get(Type.SKIN), Type.SKIN);
                  }
               }

               this.bindTexture(location);
            } else if (block == ModBlocks.woodDisplayStand) {
               this.bindTexture(this.woodTextures[Mth.clamp_int(tile.getColor(), 0, this.woodTextures.length - 1)]);
            } else if (block == ModBlocks.glassDisplayStand) {
               this.bindTexture(this.glassTexture);
            } else {
               int i = block == ModBlocks.clayDisplayStand ? 1 : 0;
               this.bindTexture(this.textures[i][Mth.clamp_int(tile.getColor(), 0, this.textures[i].length - 1)]);
            }

            GL11.glPushMatrix();
            GL11.glScalef(scale, scale, scale);
            GL11.glTranslatef(0.0F, 0.0921875F, 0.0F);
            GL11.glBlendFunc(770, 771);
            GL11.glEnable(3042);
            GL11.glDisable(2884);
            model.isChild = false;
            model.render(tile.fakePlayer, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
            GL11.glEnable(2884);
            GL11.glPopMatrix();
            if (tile.fakePlayer != null && FiskServerUtils.nonNull(tile.getItemStacks()) != null) {
               GL11.glPushMatrix();
               GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
               GL11.glTranslatef(0.0F, -1.5F, 0.0F);
               RenderManager.instance.renderEntityWithPosYaw(tile.fakePlayer, 0.0, 0.0, 0.0, 0.0F, partialTicks);
               GL11.glPopMatrix();
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      GL11.glPopMatrix();
   }

   public void renderTileEntityAt(BlockEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityDisplayStand)tile, x, y, z, partialTicks);
   }
}
