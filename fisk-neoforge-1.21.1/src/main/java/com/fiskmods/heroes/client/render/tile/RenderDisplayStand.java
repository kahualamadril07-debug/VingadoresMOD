package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.client.model.tile.ModelMannequin;
import com.fiskmods.heroes.common.block.BlockDisplayStand;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.tileentity.TileEntityDisplayStand;
import com.fiskmods.heroes.util.FiskServerUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderDisplayStand (1.7.10): manequim da vitrine.
 * NOTA (1.21.1): o jogador fantasma vestido (dispatch do fakePlayer) fica
 * adiado para o lote entity; a textura de pele usa o SkinManager do 1.21.1.
 * NOTA: nomes de corantes/cores de madeira 1.7 hardcodados (ItemDye/BlockWood).
 */
public class RenderDisplayStand implements BlockEntityRenderer<TileEntityDisplayStand> {
   private final ModelMannequin model1 = new ModelMannequin(ModelMannequin.createBodyLayer(0.5F, false).bakeRoot());
   private final ModelMannequin model2 = new ModelMannequin(ModelMannequin.createBodyLayer(0.5F, true).bakeRoot());
   private final ModelMannequin model3 = new ModelMannequin(ModelMannequin.createBodyLayer(0.025F, true).bakeRoot());
   private final String[] texturePrefixes = new String[]{"", "clay_"};
   private static final String[] DYE_NAMES = {"white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "silver", "cyan", "purple", "blue", "brown", "green", "red", "black"};
   private static final String[] WOOD_NAMES = {"oak", "spruce", "birch", "jungle"};
   private final ResourceLocation[][] textures = new ResourceLocation[this.texturePrefixes.length][DYE_NAMES.length + 1];
   private final ResourceLocation[] woodTextures = new ResourceLocation[WOOD_NAMES.length];
   private final ResourceLocation glassTexture = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/display_stand/glass_display_mannequin.png");

   public RenderDisplayStand(BlockEntityRendererProvider.Context context) {
      for (int i = 0; i < this.textures.length; i++) {
         for (int j = 0; j < this.textures[i].length; j++) {
            this.textures[i][j] = ResourceLocation.fromNamespaceAndPath(
               "fiskheroes",
               String.format(
                  "textures/models/tiles/display_stand/%sdisplay_mannequin%s.png",
                  this.texturePrefixes[i],
                  j == DYE_NAMES.length ? "" : "_" + DYE_NAMES[DYE_NAMES.length - 1 - j]
               )
            );
         }
      }

      for (int i = 0; i < this.woodTextures.length; i++) {
         this.woodTextures[i] = ResourceLocation.fromNamespaceAndPath(
            "fiskheroes", String.format("textures/models/tiles/display_stand/display_mannequin_%s.png", WOOD_NAMES[i])
         );
      }
   }

   @Override
   public void render(TileEntityDisplayStand tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      net.minecraft.world.level.block.Block block = tile.getBlockState().getBlock();
      int metadata = metadata(tile);
      poseStack.pushPose();
      poseStack.translate(0.5F, 1.49F, 0.5F);
      poseStack.scale(1.0F, -1.0F, -1.0F);
      poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(metadata * 45)));
      if (!BlockDisplayStand.isTop(metadata)) {
         if (tile.getCasing().hasBaseplate()) {
            poseStack.translate(0.0F, -0.0625F, 0.0F);
         }

         try {
            ModelMannequin model = tile.hasUsername() ? (tile.fixHatLayer ? this.model3 : this.model2) : this.model1;
            float scale = 0.9375F;
            ResourceLocation texture;
            if (tile.hasUsername()) {
               texture = ResourceLocation.fromNamespaceAndPath("minecraft", "textures/entity/steve.png");
               if (tile.getUsername() != null) {
                  texture = Minecraft.getInstance().getSkinManager().getInsecureSkin(tile.getUsername()).texture();
               }
            } else if (block == ModBlocks.woodDisplayStand) {
               texture = this.woodTextures[Mth.clamp(tile.getColor(), 0, this.woodTextures.length - 1)];
            } else if (block == ModBlocks.glassDisplayStand) {
               texture = this.glassTexture;
            } else {
               int i = block == ModBlocks.clayDisplayStand ? 1 : 0;
               texture = this.textures[i][Mth.clamp(tile.getColor(), 0, this.textures[i].length - 1)];
            }

            poseStack.pushPose();
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0.0F, 0.0921875F, 0.0F);
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableCull();
            model.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(texture)), packedLight, packedOverlay, -1);
            RenderSystem.enableCull();
            poseStack.popPose();
            // fiel: secao do fakePlayer vestido (RenderManager.func_147940_a original)
            // NOTA: a pose do manequim com o fakePlayer (model.render(entity) 1.7) fica p/ lote de render
            if (tile.fakePlayer != null && FiskServerUtils.nonNull(tile.getItemStacks()) != null) {
               poseStack.pushPose();
               poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(180.0F)));
               poseStack.translate(0.0F, -1.5F, 0.0F);
               Minecraft.getInstance().getEntityRenderDispatcher().render(tile.fakePlayer, 0.0, 0.0, 0.0, 0.0F, partialTicks, poseStack, bufferSource, packedLight);
               poseStack.popPose();
            }
         } catch (Exception e) {
            e.printStackTrace();
         }
      }

      poseStack.popPose();
   }

   // NOTA (1.21.1): metadata 1.7 vira a propriedade FACING do bloco quando
   // existe (0=down,1=up,2=north,3=south,4=west,5=east); blocos sem FACING
   // no port ficam com metadata 0 (lote block completa as propriedades)
   private static int metadata(BlockEntity tile) {
      net.minecraft.world.level.block.state.BlockState state = tile.getBlockState();
      if (state.hasProperty(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)) {
         return switch (state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING)) {
            case DOWN -> 0;
            case UP -> 1;
            case NORTH -> 2;
            case SOUTH -> 3;
            case WEST -> 4;
            case EAST -> 5;
         };
      }

      return 0;
   }

}
