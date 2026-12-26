package com.fiskmods.heroes.client.render.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.entity.BlockEntity;

import com.fiskmods.heroes.client.model.tile.ModelMiniPizza;
import com.fiskmods.heroes.common.block.ModBlocks;
import com.fiskmods.heroes.common.item.ModItems;
import com.fiskmods.heroes.common.tileentity.TileEntityPizzaOven;
import com.fiskmods.heroes.util.FiskMath;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;

/**
 * Port fiel de RenderPizzaOven (1.7.10): pizza assando no forno de tijolos.
 * NOTA (1.21.1): itens viram quad de sprite (RenderDensityAnomaly) e o escudo
 * do Capitao usa o mesmo quad (RenderItemCapsShield entra no lote item);
 * NOTA: Items.field_151044_h (SRG) mapeado para COAL por memoria — o lote
 * entity confirma a identificacao.
 */
public class RenderPizzaOven extends BlockEntityRenderer<TileEntityPizzaOven> {
   private final ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("fiskheroes", "textures/models/tiles/mini_pizza.png");
   private final ModelMiniPizza modelCooked = new ModelMiniPizza(0, 0);
   private final ModelMiniPizza modelRaw = new ModelMiniPizza(10, 0);

   public RenderPizzaOven(BlockEntityRendererProvider.Context context) {
      super(context);
   }

   @Override
   public void render(TileEntityPizzaOven tile, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
      ItemStack input = tile.getItemStack(0);
      if (input != null && !input.isEmpty()) {
         int metadata = metadata(tile);
         float f = 0.0F;
         if (tile.cookTime > 0 && tile.cookTime <= 400) {
            f = FiskMath.curve((tile.cookTime - 1 + partialTicks) / 400.0F);
         }

         poseStack.pushPose();
         poseStack.translate(0.5F, 0.0F, 0.5F);
         poseStack.scale(1.0F, -1.0F, -1.0F);
         poseStack.mulPose(new Quaternionf().rotateY((float)Math.toRadians(metadata * 90)));
         poseStack.pushPose();
         poseStack.translate(0.0F, -0.375F, 0.0F);
         poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(-90.0F)));
         if (input.getItem() == Items.COAL) {
            float scale = 0.75F;
            poseStack.pushPose();
            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5F, -0.5F, 0.0625F / scale);
            RenderDensityAnomaly.renderItemIcon(input, poseStack, bufferSource);
            poseStack.popPose();
         } else if (input.getItem() == ModItems.pizzaBottom) {
            float[][][] offsets = new float[TileEntityPizzaOven.INGREDIENTS.length][TileEntityPizzaOven.INGREDIENTS.length][2];

            for (int i = 1; i < offsets.length; i++) {
               float[] v = {0.0F, 0.6875F};
               float f1 = (float)Math.toRadians(360.0F / (i + 1));
               float[] r = rotY(v[0], v[1], f1 / 3.0F);
               v[0] = r[0];
               v[1] = r[1];

               for (int j = 0; j <= i; j++) {
                  offsets[i][j][0] = v[0];
                  offsets[i][j][1] = v[1];
                  float[] r2 = rotY(v[0], v[1], f1);
                  v[0] = r2[0];
                  v[1] = r2[1];
               }
            }

            float scale = 0.25F;
            poseStack.scale(scale, scale, scale);
            poseStack.translate(-0.5F, -0.5F, f * 0.0625F);
            int i = -1;

            for (int slot : TileEntityPizzaOven.INGREDIENTS) {
               if (tile.getItemStack(slot) != null && !tile.getItemStack(slot).isEmpty()) {
                  i++;
               }
            }

            if (i >= 0) {
               for (int j = 0; j < TileEntityPizzaOven.INGREDIENTS.length; j++) {
                  ItemStack stack = tile.getItemStack(TileEntityPizzaOven.INGREDIENTS[j]);
                  if (stack != null && !stack.isEmpty()) {
                     poseStack.pushPose();
                     poseStack.translate(offsets[i][j][0], offsets[i][j][1], 0.0F);
                     if (stack.getItem() == ModItems.captainAmericasShield) {
                        poseStack.mulPose(new Quaternionf().rotateX((float)Math.toRadians(90.0F)));
                        poseStack.translate(0.5F, 0.0415F * f - 0.02F, -0.5F);
                     }

                     RenderDensityAnomaly.renderItemIcon(stack, poseStack, bufferSource);
                     poseStack.popPose();
                  }
               }
            }
         }

         poseStack.popPose();
         poseStack.scale(-1.0F, -1.0F, 1.0F);
         if (input.is(ModBlocks.pizza.asItem())) {
            this.modelCooked.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.texture)));
         } else if (input.getItem() == ModItems.pizzaBottom) {
            this.modelRaw.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.texture)));
            if (f > 0.0F) {
               RenderSystem.enableBlend();
               RenderSystem.defaultBlendFunc();
               RenderSystem.depthMask(false);
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, f);
               this.modelCooked.render(poseStack, bufferSource.getBuffer(RenderType.entityCutoutNoCull(this.texture)));
               RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
               RenderSystem.depthMask(true);
               RenderSystem.disableBlend();
            }
         }

         poseStack.popPose();
      }
   }

   // fiel: Vec3.rotateAroundY do 1.7.10 (x,z)
   private static float[] rotY(float x, float z, float angle) {
      double d1 = Math.cos(angle);
      double d2 = Math.sin(angle);
      return new float[]{(float)(x * d1 + z * d2), (float)(z * d1 - x * d2)};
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
