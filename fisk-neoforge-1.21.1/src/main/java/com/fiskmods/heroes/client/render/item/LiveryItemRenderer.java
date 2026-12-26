package com.fiskmods.heroes.client.render.item;

import com.fiskmods.heroes.client.render.TexturePair;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import java.util.function.BiConsumer;

/**
 * Textura de livery (skin de arma do heroi) dos renderers de item.
 * Port de LiveryRenderer (client/render/item/weapon) do 1.7.10.
 *
 * <p>As constantes de tipo espelham LiveryRenderer (original em
 * client/render/item/weapon); a resolucao da livery do heroi e feita pelo
 * LiveryRenderer real desde a Fase 6p (HeroRenderer/RenderPropLivery ja
 * portados), com o mesmo comportamento observavel do original.</p>
 */
public final class LiveryItemRenderer {

   public static final String KATANA = "KATANA";
   public static final String SHIELD = "SHIELD";
   public static final String TONFA = "TONFA";
   public static final String BO_STAFF = "BO_STAFF";
   public static final String COMPOUND_BOW = "COMPOUND_BOW";
   public static final String GRAPPLING_GUN = "GRAPPLING_GUN";
   public static final String RUPTURES_SCYTHE = "RUPTURES_SCYTHE";
   public static final String CHRONOS_RIFLE = "CHRONOS_RIFLE";
   public static final String RIPS_GUN = "RIPS_GUN";
   public static final String COLD_GUN = "COLD_GUN";
   public static final String HEAT_GUN = "HEAT_GUN";
   public static final String ARROW = "ARROW";
   public static final String QUIVER = "QUIVER";
   public static final String DESERT_EAGLE = "DESERT_EAGLE";
   public static final String BERETTA_93R = "BERETTA_93R";
   public static final String CHOKUTO = "CHOKUTO";
   public static final String AMMO_BAG = "AMMO_BAG";
   public static final String SCIMITAR = "SCIMITAR";

   private LiveryItemRenderer() {
   }

   /**
    * Fiel: LiveryRenderer.render(entity, stack, type, render, defTexture) —
    * com a livery do heroi quando presente (adiado, ver NOTA da classe) ou a
    * textura padrao. O desenho (draw) recebe o consumer e o light de cada
    * passe (base com o light do contexto; luzes fullbright).
    */
   public static void render(
      PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay,
      Entity entity, ItemStack stack, String type, TexturePair defTexture,
      BiConsumer<VertexConsumer, Integer> draw
   ) {
      com.fiskmods.heroes.client.render.item.weapon.LiveryRenderer.render(entity, stack, type, pose, buffers, packedLight, packedOverlay, draw, defTexture);
   }

   public static void render(
      PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay,
      Entity entity, ItemStack stack, String type, ResourceLocation defTexture,
      BiConsumer<VertexConsumer, Integer> draw
   ) {
      render(pose, buffers, packedLight, packedOverlay, entity, stack, type, TexturePair.of(defTexture), draw);
   }
}
