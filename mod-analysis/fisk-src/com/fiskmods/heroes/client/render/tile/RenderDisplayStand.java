package com.fiskmods.heroes.client.render.tile;

import com.fiskmods.heroes.client.model.tile.ModelMannequin;
import com.fiskmods.heroes.common.block.BlockDisplayStand;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import com.mojang.authlib.minecraft.MinecraftProfileTexture.Type;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockWood;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.ItemDye;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderDisplayStand extends TileEntitySpecialRenderer {
   private final ModelBiped model1 = new ModelMannequin(0.5F, false);
   private final ModelBiped model2 = new ModelMannequin(0.5F, true);
   private final ModelBiped model3 = new ModelMannequin(0.025F, true);
   private final String[] texturePrefixes = new String[]{"", "clay_"};
   private final ResourceLocation[][] textures = new ResourceLocation[this.texturePrefixes.length][ItemDye.field_150921_b.length + 1];
   private final ResourceLocation[] woodTextures = new ResourceLocation[BlockWood.field_150096_a.length];
   private final ResourceLocation glassTexture = new ResourceLocation("fiskheroes", "textures/models/tiles/display_stand/glass_display_mannequin.png");

   public RenderDisplayStand() {
      for (int i = 0; i < this.textures.length; i++) {
         for (int j = 0; j < this.textures[i].length; j++) {
            this.textures[i][j] = new ResourceLocation(
               "fiskheroes",
               String.format(
                  "textures/models/tiles/display_stand/%sdisplay_mannequin%s.png",
                  this.texturePrefixes[i],
                  j == 16 ? "" : "_" + ItemDye.field_150921_b[ItemDye.field_150921_b.length - 1 - j]
               )
            );
         }
      }

      for (int i = 0; i < this.woodTextures.length; i++) {
         this.woodTextures[i] = new ResourceLocation(
            "fiskheroes", String.format("textures/models/tiles/display_stand/display_mannequin_%s.png", BlockWood.field_150096_a[i])
         );
      }
   }

   public void render(TileEntityDisplayStand tile, double x, double y, double z, float partialTicks) {
      Block block = tile.field_145854_h;
      int metadata = 0;
      if (tile.func_145831_w() != null) {
         block = tile.func_145838_q();
         metadata = tile.func_145832_p();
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
            ModelBiped model = tile.hasUsername() ? (tile.fixHatLayer ? this.model3 : this.model2) : this.model1;
            float scale = 0.9375F;
            if (tile.hasUsername()) {
               ResourceLocation location = AbstractClientPlayer.field_110314_b;
               if (tile.getUsername() != null) {
                  Minecraft mc = Minecraft.func_71410_x();
                  Map map = mc.func_152342_ad().func_152788_a(tile.getUsername());
                  if (map.containsKey(Type.SKIN)) {
                     location = mc.func_152342_ad().func_152792_a((MinecraftProfileTexture)map.get(Type.SKIN), Type.SKIN);
                  }
               }

               this.func_147499_a(location);
            } else if (block == ModBlocks.woodDisplayStand) {
               this.func_147499_a(this.woodTextures[MathHelper.func_76125_a(tile.getColor(), 0, this.woodTextures.length - 1)]);
            } else if (block == ModBlocks.glassDisplayStand) {
               this.func_147499_a(this.glassTexture);
            } else {
               int i = block == ModBlocks.clayDisplayStand ? 1 : 0;
               this.func_147499_a(this.textures[i][MathHelper.func_76125_a(tile.getColor(), 0, this.textures[i].length - 1)]);
            }

            GL11.glPushMatrix();
            GL11.glScalef(scale, scale, scale);
            GL11.glTranslatef(0.0F, 0.0921875F, 0.0F);
            GL11.glBlendFunc(770, 771);
            GL11.glEnable(3042);
            GL11.glDisable(2884);
            model.field_78091_s = false;
            model.func_78088_a(tile.fakePlayer, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0625F);
            GL11.glEnable(2884);
            GL11.glPopMatrix();
            if (tile.fakePlayer != null && FiskServerUtils.nonNull(tile.getItemStacks()) != null) {
               GL11.glPushMatrix();
               GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
               GL11.glTranslatef(0.0F, -1.5F, 0.0F);
               RenderManager.field_78727_a.func_147940_a(tile.fakePlayer, 0.0, 0.0, 0.0, 0.0F, partialTicks);
               GL11.glPopMatrix();
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      GL11.glPopMatrix();
   }

   public void func_147500_a(TileEntity tile, double x, double y, double z, float partialTicks) {
      this.render((TileEntityDisplayStand)tile, x, y, z, partialTicks);
   }
}
