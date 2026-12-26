package com.fiskmods.heroes.client.model.entity;

import com.fiskmods.heroes.client.render.item.BuiltinItemRenderer;
import com.fiskmods.heroes.client.render.item.MuzzleFlash;
import com.fiskmods.heroes.common.entity.EntityIllusionDrone;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;

/**
 * Port fiel de ModelIllusionDrone (1.7.10): as 148 partes EffectModelRenderer
 * viram ModelPart via LayerDefinition (128x64, hierarquia/mirror fiéis).
 * O model original e estatico (sem setRotationAngles): a pose vem das
 * rotacoes fixas de construcao.
 *
 * <p>NOTA (1.21.1): o EffectModelRenderer original alternava entre renderizar
 * as caixas (passe normal) e apenas os consumidores de efeito (passe do
 * muzzle flash, via flag estatica global). Aqui os dois modos sao metodos
 * separados: o passe normal usa renderToBuffer do EntityModel; o passe de
 * efeitos usa renderMuzzleFlashes, que percorre as cadeias de ancestrais de
 * cada parte de flash (lHalf64/lHalf67/rHalf64/rHalf67) aplicando os
 * translateAndRotate equivalentes ao render hierarquico do 1.7.10.</p>
 */
public class ModelIllusionDrone extends EntityModel<EntityIllusionDrone> {
   /** Fiel: campo estatico muzzleFlash do original (progresso do flash 0..1). */
   public static float muzzleFlash;

   private final ModelPart root;
   private final ModelPart[][] muzzleChains;

   public ModelIllusionDrone(ModelPart root) {
      super(net.minecraft.client.renderer.RenderType::entityCutoutNoCull);
      this.root = root;
      this.muzzleChains = new ModelPart[][] {
         {root.getChild("lHalf1"), root.getChild("lHalf1").getChild("lHalf62"), root.getChild("lHalf1").getChild("lHalf62").getChild("lHalf63"), root.getChild("lHalf1").getChild("lHalf62").getChild("lHalf63").getChild("lHalf64")},
         {root.getChild("lHalf1"), root.getChild("lHalf1").getChild("lHalf62"), root.getChild("lHalf1").getChild("lHalf62").getChild("lHalf66"), root.getChild("lHalf1").getChild("lHalf62").getChild("lHalf66").getChild("lHalf67")},
         {root.getChild("rHalf1"), root.getChild("rHalf1").getChild("rHalf62"), root.getChild("rHalf1").getChild("rHalf62").getChild("rHalf63"), root.getChild("rHalf1").getChild("rHalf62").getChild("rHalf63").getChild("rHalf64")},
         {root.getChild("rHalf1"), root.getChild("rHalf1").getChild("rHalf62"), root.getChild("rHalf1").getChild("rHalf62").getChild("rHalf66"), root.getChild("rHalf1").getChild("rHalf62").getChild("rHalf66").getChild("rHalf67")}
      };
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
       var lHalf1 = meshRoot.addOrReplaceChild("lHalf1", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, -3.02F, -2.2F, 2, 6, 14), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
          var lHalf20 = lHalf1.addOrReplaceChild("lHalf20", CubeListBuilder.create().texOffs(60, 0).addBox(0.0F, 0.0F, 0.0F, 1, 5, 4), PartPose.offsetAndRotation(7.0F, -2.5F, 4.0F, 0.0F, 0.0F, 0.0F));
             var lHalf21 = lHalf20.addOrReplaceChild("lHalf21", CubeListBuilder.create().texOffs(70, 0).addBox(-1.0F, 0.0F, -4.0F, 1, 5, 4), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.2617994F, 0.0F));
                var lHalf22 = lHalf21.addOrReplaceChild("lHalf22", CubeListBuilder.create().texOffs(80, 0).addBox(-1.0F, 0.0F, -4.0F, 1, 5, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.2617994F, 0.0F));
                   var lHalf23 = lHalf22.addOrReplaceChild("lHalf23", CubeListBuilder.create().texOffs(50, 9).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 3), PartPose.offsetAndRotation(0.0F, 1.0F, -4.0F, 0.0F, 0.2268928F, 0.0F));
                      var lHalf24 = lHalf23.addOrReplaceChild("lHalf24", CubeListBuilder.create().texOffs(58, 9).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, -0.2268928F, 0.0F));
                         var lHalf25 = lHalf24.addOrReplaceChild("lHalf25", CubeListBuilder.create().texOffs(64, 9).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, -0.1570796F, 0.0F));
                            var lHalf26 = lHalf25.addOrReplaceChild("lHalf26", CubeListBuilder.create().texOffs(70, 9).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, -0.1745329F, 0.0F));
             var lHalf40 = lHalf20.addOrReplaceChild("lHalf40", CubeListBuilder.create().mirror().texOffs(50, 0).addBox(0.0F, 0.0F, -4.0F, 1, 5, 4), PartPose.offsetAndRotation(1.0F, 0.0F, 4.0F, 0.0F, 2.8797933F, 0.0F));
                var lHalf41 = lHalf40.addOrReplaceChild("lHalf41", CubeListBuilder.create().mirror().texOffs(40, 1).addBox(0.0F, 0.0F, -4.0F, 1, 5, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, -0.2617994F, 0.0F));
                   var lHalf42 = lHalf41.addOrReplaceChild("lHalf42", CubeListBuilder.create().mirror().texOffs(29, 17).addBox(0.0F, 0.0F, 0.0F, 1, 3, 3), PartPose.offsetAndRotation(0.0F, 1.0F, -4.0F, 0.0F, -0.2268928F, 0.0F));
                      var lHalf43 = lHalf42.addOrReplaceChild("lHalf43", CubeListBuilder.create().mirror().texOffs(38, 10).addBox(0.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, 0.2268928F, 0.0F));
                         var lHalf44 = lHalf43.addOrReplaceChild("lHalf44", CubeListBuilder.create().mirror().texOffs(44, 10).addBox(0.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.1570796F, 0.0F));
                            var lHalf45 = lHalf44.addOrReplaceChild("lHalf45", CubeListBuilder.create().mirror().texOffs(34, 15).addBox(0.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.1745329F, 0.0F));
             var lHalf27 = lHalf20.addOrReplaceChild("lHalf27", CubeListBuilder.create().texOffs(18, 33).addBox(0.0F, 0.0F, 0.0F, 2, 5, 4), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                var lHalf28 = lHalf27.addOrReplaceChild("lHalf28", CubeListBuilder.create().texOffs(0, 51).addBox(-2.0F, 0.0F, -4.0F, 2, 1, 4), PartPose.offsetAndRotation(2.0F, 0.01F, 0.0F, 0.0F, 0.4171337F, 0.0F));
                   var lHalf29 = lHalf28.addOrReplaceChild("lHalf29", CubeListBuilder.create().texOffs(8, 46).addBox(-2.0F, 0.0F, -1.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.3316126F, 0.0F));
                      var lHalf30 = lHalf29.addOrReplaceChild("lHalf30", CubeListBuilder.create().texOffs(12, 51).addBox(-1.0F, 0.0F, -3.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf31 = lHalf27.addOrReplaceChild("lHalf31", CubeListBuilder.create().mirror().texOffs(0, 41).addBox(0.0F, 0.0F, -4.0F, 2, 1, 4), PartPose.offsetAndRotation(2.0F, 0.01F, 4.0F, 0.0F, -3.5587263F, 0.0F));
                   var lHalf32 = lHalf31.addOrReplaceChild("lHalf32", CubeListBuilder.create().mirror().texOffs(8, 41).addBox(0.0F, 0.0F, -1.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.01F, -4.0F, 0.0F, -0.3316126F, 0.0F));
                      var lHalf33 = lHalf32.addOrReplaceChild("lHalf33", CubeListBuilder.create().mirror().texOffs(12, 41).addBox(0.0F, 0.0F, -3.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf37 = lHalf27.addOrReplaceChild("lHalf37", CubeListBuilder.create().mirror().texOffs(0, 46).addBox(0.0F, 0.0F, -4.0F, 2, 1, 4), PartPose.offsetAndRotation(2.0F, 3.99F, 4.0F, 0.0F, -3.5587263F, 0.0F));
                   var lHalf38 = lHalf37.addOrReplaceChild("lHalf38", CubeListBuilder.create().mirror().texOffs(8, 43).addBox(0.0F, 0.0F, -1.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, -0.01F, -4.0F, 0.0F, -0.3316126F, 0.0F));
                      var lHalf39 = lHalf38.addOrReplaceChild("lHalf39", CubeListBuilder.create().mirror().texOffs(12, 46).addBox(0.0F, 0.0F, -3.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf34 = lHalf27.addOrReplaceChild("lHalf34", CubeListBuilder.create().texOffs(0, 56).addBox(-2.0F, 0.0F, -4.0F, 2, 2, 4), PartPose.offsetAndRotation(2.0F, 4.0F, 0.0F, 0.0F, 0.4171337F, 0.0F));
                   var lHalf35 = lHalf34.addOrReplaceChild("lHalf35", CubeListBuilder.create().texOffs(12, 56).addBox(-2.0F, 0.0F, -3.0F, 2, 2, 3), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.3316126F, 0.0F));
                      var lHalf36 = lHalf35.addOrReplaceChild("lHalf36", CubeListBuilder.create().texOffs(15, 33).addBox(-1.0F, 0.0F, -3.0F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
          var lHalf12 = lHalf1.addOrReplaceChild("lHalf12", CubeListBuilder.create().texOffs(10, 0).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -3.5F, -3.98F, 0.0F, 0.0F, 0.0F));
             var lHalf13 = lHalf12.addOrReplaceChild("lHalf13", CubeListBuilder.create().texOffs(0, 33).addBox(0.0F, 0.0F, 0.0F, 6, 1, 3), PartPose.offsetAndRotation(1.0F, 0.02F, 0.0F, 0.0F, -1.0471976F, 0.0F));
                var lHalf14 = lHalf13.addOrReplaceChild("lHalf14", CubeListBuilder.create().texOffs(0, 27).addBox(0.0F, 0.0F, 0.0F, 3, 1, 3), PartPose.offsetAndRotation(6.0F, -0.01F, 0.0F, 0.0F, -0.1745329F, 0.0F));
                   var lHalf15 = lHalf14.addOrReplaceChild("lHalf15", CubeListBuilder.create().texOffs(18, 20).addBox(0.0F, 0.0F, 0.0F, 4, 1, 3), PartPose.offsetAndRotation(3.0F, -0.01F, 0.0F, 0.0F, -0.3490659F, 0.0F));
                      var lHalf16 = lHalf15.addOrReplaceChild("lHalf16", CubeListBuilder.create().texOffs(18, 24).addBox(0.0F, 0.0F, 0.0F, 3, 1, 3), PartPose.offsetAndRotation(4.0F, 0.01F, 0.0F, 0.0F, -0.3490659F, 0.0F));
                         var lHalf17 = lHalf16.addOrReplaceChild("lHalf17", CubeListBuilder.create().texOffs(0, 37).addBox(0.0F, 0.0F, 0.0F, 6, 1, 3), PartPose.offsetAndRotation(3.0F, 0.01F, 0.0F, 0.0F, -0.1745329F, 0.0F));
                            var lHalf18 = lHalf17.addOrReplaceChild("lHalf18", CubeListBuilder.create().texOffs(10, 2).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(6.0F, -0.02F, 0.0F, 0.0F, -1.0471976F, 0.0F));
             var lHalf19 = lHalf12.addOrReplaceChild("lHalf19", CubeListBuilder.create().texOffs(0, 20).addBox(2.0F, 0.0F, 0.0F, 3, 1, 12), PartPose.offsetAndRotation(-2.0F, 0.03F, 4.0F, 0.0F, 0.0F, 0.0F));
          var lHalf2 = lHalf1.addOrReplaceChild("lHalf2", CubeListBuilder.create().texOffs(32, 10).addBox(0.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 0.0F));
             var lHalf3 = lHalf2.addOrReplaceChild("lHalf3", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, -3.0F, 0.3F, 0.0F, 0.0F, 0.0F));
             var lHalf4 = lHalf2.addOrReplaceChild("lHalf4", CubeListBuilder.create().texOffs(0, 10).addBox(0.0F, 0.0F, 0.0F, 6, 2, 1), PartPose.offsetAndRotation(1.0F, -3.0F, 0.0F, 0.0F, -1.0471976F, 0.0F));
                var lHalf5 = lHalf4.addOrReplaceChild("lHalf5", CubeListBuilder.create().texOffs(0, 25).addBox(-5.0F, -1.0F, 0.0F, 5, 1, 1), PartPose.offsetAndRotation(6.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.2443461F));
                var lHalf6 = lHalf4.addOrReplaceChild("lHalf6", CubeListBuilder.create().texOffs(36, 0).addBox(-2.0F, 0.0F, 0.0F, 2, 4, 1), PartPose.offsetAndRotation(2.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                var lHalf7 = lHalf4.addOrReplaceChild("lHalf7", CubeListBuilder.create().texOffs(0, 20).addBox(0.0F, 0.0F, 0.0F, 3, 2, 3), PartPose.offsetAndRotation(6.0F, -0.01F, 0.0F, 0.0F, -0.1745329F, 0.0F));
                   var lHalf8 = lHalf7.addOrReplaceChild("lHalf8", CubeListBuilder.create().texOffs(18, 9).addBox(0.0F, 0.0F, 0.0F, 4, 2, 3), PartPose.offsetAndRotation(3.0F, -0.01F, 0.0F, 0.0F, -0.3490659F, 0.0F));
                      var lHalf9 = lHalf8.addOrReplaceChild("lHalf9", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 3, 6, 4), PartPose.offsetAndRotation(4.0F, 0.01F, 0.0F, 0.0F, -0.3490659F, 0.0F));
                         var lHalf10 = lHalf9.addOrReplaceChild("lHalf10", CubeListBuilder.create().texOffs(18, 0).addBox(0.0F, 0.0F, 0.0F, 6, 6, 3), PartPose.offsetAndRotation(3.0F, 0.01F, 0.0F, 0.0F, -0.1745329F, 0.0F));
                            var lHalf11 = lHalf10.addOrReplaceChild("lHalf11", CubeListBuilder.create().texOffs(36, 5).addBox(0.0F, 0.0F, 0.0F, 1, 6, 1), PartPose.offsetAndRotation(6.0F, -0.02F, 0.0F, 0.0F, -1.0471976F, 0.0F));
          var lHalf62 = lHalf1.addOrReplaceChild("lHalf62", CubeListBuilder.create().mirror().texOffs(28, 0).addBox(0.1F, 0.0F, 0.0F, 0, 0, 0), PartPose.offsetAndRotation(1.0F, 1.0F, 2.5F, 0.0F, 0.0F, 0.0F));
             var lHalf63 = lHalf62.addOrReplaceChild("lHalf63", CubeListBuilder.create().mirror().texOffs(20, 32).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 10), PartPose.offsetAndRotation(3.0F, -2.0F, -9.5F, 0.0F, 0.0F, 0.6108652F));
                var lHalf64 = lHalf63.addOrReplaceChild("lHalf64", CubeListBuilder.create().texOffs(18, 43).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 10), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
                var lHalf65 = lHalf63.addOrReplaceChild("lHalf65", CubeListBuilder.create().mirror().texOffs(19, 54).addBox(0.0F, 0.0F, -0.3F, 2, 2, 3), PartPose.offsetAndRotation(-1.5F, 0.0F, 10.6F, -1.5707963F, 0.0F, 0.0F));
             var lHalf68 = lHalf62.addOrReplaceChild("lHalf68", CubeListBuilder.create().mirror().texOffs(23, 54).addBox(-2.5F, -0.5F, 0.0F, 3, 3, 6), PartPose.offsetAndRotation(5.0F, 3.5F, -4.5F, 0.0F, 0.0F, 0.0F));
                var lHalf72 = lHalf68.addOrReplaceChild("lHalf72", CubeListBuilder.create().mirror().texOffs(56, 14).addBox(-2.0F, 0.0F, 0.0F, 2, 2, 3), PartPose.offsetAndRotation(1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F));
                var lHalf69 = lHalf68.addOrReplaceChild("lHalf69", CubeListBuilder.create().mirror().texOffs(34, 24).addBox(-0.5F, 0.1F, 0.0F, 1, 1, 5), PartPose.offsetAndRotation(-1.0F, 1.0F, -5.0F, 0.0F, 0.0F, 0.0F));
                var lHalf71 = lHalf68.addOrReplaceChild("lHalf71", CubeListBuilder.create().texOffs(34, 24).addBox(-0.5F, 0.1F, 0.0F, 1, 1, 5), PartPose.offsetAndRotation(-1.0F, 1.0F, -5.0F, 0.0F, 0.0F, 2.0943951F));
                var lHalf70 = lHalf68.addOrReplaceChild("lHalf70", CubeListBuilder.create().mirror().texOffs(34, 24).addBox(-0.5F, 0.1F, 0.0F, 1, 1, 5), PartPose.offsetAndRotation(-1.0F, 1.0F, -5.0F, 0.0F, 0.0F, -2.0943951F));
                var lHalf73 = lHalf68.addOrReplaceChild("lHalf73", CubeListBuilder.create().mirror().texOffs(8, 51).addBox(-2.0F, 0.0F, 0.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F));
                var lHalf74 = lHalf68.addOrReplaceChild("lHalf74", CubeListBuilder.create().mirror().texOffs(24, 24).addBox(0.0F, 0.0F, 0.0F, 2, 2, 6), PartPose.offsetAndRotation(0.0F, 0.0F, 3.5F, 0.7853982F, -1.5707963F, 0.0F));
             var lHalf66 = lHalf62.addOrReplaceChild("lHalf66", CubeListBuilder.create().texOffs(20, 32).addBox(-1.0F, -1.0F, 0.0F, 1, 1, 10), PartPose.offsetAndRotation(3.0F, 2.5F, -9.5F, 0.0F, 0.0F, -0.6108652F));
                var lHalf67 = lHalf66.addOrReplaceChild("lHalf67", CubeListBuilder.create().texOffs(18, 43).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 10), PartPose.offsetAndRotation(0.0F, -1.5F, 0.0F, 0.0F, 0.0F, 0.0F));
          var lHalf46 = lHalf1.addOrReplaceChild("lHalf46", CubeListBuilder.create().texOffs(16, 25).addBox(0.0F, 0.0F, 0.0F, 0, 0, 0), PartPose.offsetAndRotation(4.7F, 0.0F, 4.4F, 0.0F, 0.1745329F, 0.0F));
             var lHalf52 = lHalf46.addOrReplaceChild("lHalf52", CubeListBuilder.create().texOffs(45, 15).addBox(0.0F, 0.0F, -4.0F, 1, 1, 2), PartPose.offsetAndRotation(0.5F, -2.0F, 1.0F, -0.6108652F, 0.0F, 0.0F));
                var lHalf55 = lHalf52.addOrReplaceChild("lHalf55", CubeListBuilder.create().texOffs(40, 15).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf56 = lHalf52.addOrReplaceChild("lHalf56", CubeListBuilder.create().texOffs(37, 19).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf53 = lHalf52.addOrReplaceChild("lHalf53", CubeListBuilder.create().texOffs(45, 19).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf54 = lHalf52.addOrReplaceChild("lHalf54", CubeListBuilder.create().texOffs(48, 15).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
             var lHalf57 = lHalf46.addOrReplaceChild("lHalf57", CubeListBuilder.create().texOffs(45, 15).addBox(0.0F, 0.0F, -4.0F, 1, 1, 2), PartPose.offsetAndRotation(0.5F, -2.5F, 3.0F, -0.6981317F, 0.0F, 0.0F));
                var lHalf61 = lHalf57.addOrReplaceChild("lHalf61", CubeListBuilder.create().texOffs(37, 19).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf58 = lHalf57.addOrReplaceChild("lHalf58", CubeListBuilder.create().texOffs(45, 19).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf60 = lHalf57.addOrReplaceChild("lHalf60", CubeListBuilder.create().texOffs(40, 15).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf59 = lHalf57.addOrReplaceChild("lHalf59", CubeListBuilder.create().texOffs(48, 15).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
             var lHalf47 = lHalf46.addOrReplaceChild("lHalf47", CubeListBuilder.create().texOffs(45, 15).addBox(0.0F, 0.0F, -4.0F, 1, 1, 2), PartPose.offsetAndRotation(0.5F, -1.5F, -1.0F, -0.4886922F, 0.0F, 0.0F));
                var lHalf51 = lHalf47.addOrReplaceChild("lHalf51", CubeListBuilder.create().texOffs(37, 19).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf48 = lHalf47.addOrReplaceChild("lHalf48", CubeListBuilder.create().texOffs(45, 19).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf50 = lHalf47.addOrReplaceChild("lHalf50", CubeListBuilder.create().texOffs(40, 15).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var lHalf49 = lHalf47.addOrReplaceChild("lHalf49", CubeListBuilder.create().texOffs(48, 15).addBox(0.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
       var rHalf1 = meshRoot.addOrReplaceChild("rHalf1", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-2.0F, -3.02F, -2.2F, 2, 6, 14), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
          var rHalf12 = rHalf1.addOrReplaceChild("rHalf12", CubeListBuilder.create().mirror().texOffs(10, 0).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -3.5F, -3.98F, 0.0F, 0.0F, 0.0F));
             var rHalf19 = rHalf12.addOrReplaceChild("rHalf19", CubeListBuilder.create().mirror().texOffs(0, 20).addBox(-5.0F, 0.0F, 0.0F, 3, 1, 12), PartPose.offsetAndRotation(2.0F, 0.03F, 4.0F, 0.0F, 0.0F, 0.0F));
             var rHalf13 = rHalf12.addOrReplaceChild("rHalf13", CubeListBuilder.create().mirror().texOffs(0, 33).addBox(-6.0F, 0.0F, 0.0F, 6, 1, 3), PartPose.offsetAndRotation(-1.0F, 0.02F, 0.0F, 0.0F, 1.0471976F, 0.0F));
                var rHalf14 = rHalf13.addOrReplaceChild("rHalf14", CubeListBuilder.create().mirror().texOffs(0, 27).addBox(-3.0F, 0.0F, 0.0F, 3, 1, 3), PartPose.offsetAndRotation(-6.0F, -0.01F, 0.0F, 0.0F, 0.1745329F, 0.0F));
                   var rHalf15 = rHalf14.addOrReplaceChild("rHalf15", CubeListBuilder.create().mirror().texOffs(18, 20).addBox(-4.0F, 0.0F, 0.0F, 4, 1, 3), PartPose.offsetAndRotation(-3.0F, -0.01F, 0.0F, 0.0F, 0.3490659F, 0.0F));
                      var rHalf16 = rHalf15.addOrReplaceChild("rHalf16", CubeListBuilder.create().mirror().texOffs(18, 24).addBox(-3.0F, 0.0F, 0.0F, 3, 1, 3), PartPose.offsetAndRotation(-4.0F, 0.01F, 0.0F, 0.0F, 0.3490659F, 0.0F));
                         var rHalf17 = rHalf16.addOrReplaceChild("rHalf17", CubeListBuilder.create().mirror().texOffs(0, 37).addBox(-6.0F, 0.0F, 0.0F, 6, 1, 3), PartPose.offsetAndRotation(-3.0F, 0.01F, 0.0F, 0.0F, 0.1745329F, 0.0F));
                            var rHalf18 = rHalf17.addOrReplaceChild("rHalf18", CubeListBuilder.create().mirror().texOffs(10, 2).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-6.0F, -0.02F, 0.0F, 0.0F, 1.0471976F, 0.0F));
          var rHalf20 = rHalf1.addOrReplaceChild("rHalf20", CubeListBuilder.create().mirror().texOffs(60, 0).addBox(-1.0F, 0.0F, 0.0F, 1, 5, 4), PartPose.offsetAndRotation(-7.0F, -2.5F, 4.0F, 0.0F, 0.0F, 0.0F));
             var rHalf27 = rHalf20.addOrReplaceChild("rHalf27", CubeListBuilder.create().mirror().texOffs(18, 33).addBox(-2.0F, 0.0F, 0.0F, 2, 5, 4), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                var rHalf28 = rHalf27.addOrReplaceChild("rHalf28", CubeListBuilder.create().mirror().texOffs(0, 51).addBox(0.0F, 0.0F, -4.0F, 2, 1, 4), PartPose.offsetAndRotation(-2.0F, 0.01F, 0.0F, 0.0F, -0.4171337F, 0.0F));
                   var rHalf29 = rHalf28.addOrReplaceChild("rHalf29", CubeListBuilder.create().mirror().texOffs(8, 46).addBox(0.0F, 0.0F, -1.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, -0.3316126F, 0.0F));
                      var rHalf30 = rHalf29.addOrReplaceChild("rHalf30", CubeListBuilder.create().mirror().texOffs(12, 51).addBox(0.0F, 0.0F, -3.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf37 = rHalf27.addOrReplaceChild("rHalf37", CubeListBuilder.create().texOffs(0, 46).addBox(-2.0F, 0.0F, -4.0F, 2, 1, 4), PartPose.offsetAndRotation(-2.0F, 3.99F, 4.0F, 0.0F, 3.5587263F, 0.0F));
                   var rHalf38 = rHalf37.addOrReplaceChild("rHalf38", CubeListBuilder.create().texOffs(8, 43).addBox(-2.0F, 0.0F, -1.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, -0.01F, -4.0F, 0.0F, 0.3316126F, 0.0F));
                      var rHalf39 = rHalf38.addOrReplaceChild("rHalf39", CubeListBuilder.create().texOffs(12, 46).addBox(-1.0F, 0.0F, -3.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf31 = rHalf27.addOrReplaceChild("rHalf31", CubeListBuilder.create().texOffs(0, 41).addBox(-2.0F, 0.0F, -4.0F, 2, 1, 4), PartPose.offsetAndRotation(-2.0F, 0.01F, 4.0F, 0.0F, 3.5587263F, 0.0F));
                   var rHalf32 = rHalf31.addOrReplaceChild("rHalf32", CubeListBuilder.create().texOffs(8, 41).addBox(-2.0F, 0.0F, -1.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.01F, -4.0F, 0.0F, 0.3316126F, 0.0F));
                      var rHalf33 = rHalf32.addOrReplaceChild("rHalf33", CubeListBuilder.create().texOffs(12, 41).addBox(-1.0F, 0.0F, -3.0F, 1, 1, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf34 = rHalf27.addOrReplaceChild("rHalf34", CubeListBuilder.create().mirror().texOffs(0, 56).addBox(0.0F, 0.0F, -4.0F, 2, 2, 4), PartPose.offsetAndRotation(-2.0F, 4.0F, 0.0F, 0.0F, -0.4171337F, 0.0F));
                   var rHalf35 = rHalf34.addOrReplaceChild("rHalf35", CubeListBuilder.create().mirror().texOffs(12, 56).addBox(0.0F, 0.0F, -3.0F, 2, 2, 3), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, -0.3316126F, 0.0F));
                      var rHalf36 = rHalf35.addOrReplaceChild("rHalf36", CubeListBuilder.create().mirror().texOffs(15, 33).addBox(0.0F, 0.0F, -3.0F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, 0.0F, -2.0F, 0.0F, 0.0F, 0.0F));
             var rHalf21 = rHalf20.addOrReplaceChild("rHalf21", CubeListBuilder.create().mirror().texOffs(70, 0).addBox(0.0F, 0.0F, -4.0F, 1, 5, 4), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, -0.2617994F, 0.0F));
                var rHalf22 = rHalf21.addOrReplaceChild("rHalf22", CubeListBuilder.create().mirror().texOffs(80, 0).addBox(0.0F, 0.0F, -4.0F, 1, 5, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, -0.2617994F, 0.0F));
                   var rHalf23 = rHalf22.addOrReplaceChild("rHalf23", CubeListBuilder.create().mirror().texOffs(50, 9).addBox(0.0F, 0.0F, 0.0F, 1, 3, 3), PartPose.offsetAndRotation(0.0F, 1.0F, -4.0F, 0.0F, -0.2268928F, 0.0F));
                      var rHalf24 = rHalf23.addOrReplaceChild("rHalf24", CubeListBuilder.create().mirror().texOffs(58, 9).addBox(0.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, 0.2268928F, 0.0F));
                         var rHalf25 = rHalf24.addOrReplaceChild("rHalf25", CubeListBuilder.create().mirror().texOffs(64, 9).addBox(0.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.1570796F, 0.0F));
                            var rHalf26 = rHalf25.addOrReplaceChild("rHalf26", CubeListBuilder.create().mirror().texOffs(70, 9).addBox(0.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, 0.1745329F, 0.0F));
             var rHalf40 = rHalf20.addOrReplaceChild("rHalf40", CubeListBuilder.create().texOffs(50, 0).addBox(-1.0F, 0.0F, -4.0F, 1, 5, 4), PartPose.offsetAndRotation(-1.0F, 0.0F, 4.0F, 0.0F, -2.8797933F, 0.0F));
                var rHalf41 = rHalf40.addOrReplaceChild("rHalf41", CubeListBuilder.create().texOffs(40, 1).addBox(-1.0F, 0.0F, -4.0F, 1, 5, 4), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.2617994F, 0.0F));
                   var rHalf42 = rHalf41.addOrReplaceChild("rHalf42", CubeListBuilder.create().texOffs(29, 17).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 3), PartPose.offsetAndRotation(0.0F, 1.0F, -4.0F, 0.0F, 0.2268928F, 0.0F));
                      var rHalf43 = rHalf42.addOrReplaceChild("rHalf43", CubeListBuilder.create().texOffs(38, 10).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, -0.2268928F, 0.0F));
                         var rHalf44 = rHalf43.addOrReplaceChild("rHalf44", CubeListBuilder.create().texOffs(44, 10).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, -0.1570796F, 0.0F));
                            var rHalf45 = rHalf44.addOrReplaceChild("rHalf45", CubeListBuilder.create().texOffs(34, 15).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, 0.0F, -0.1745329F, 0.0F));
          var rHalf46 = rHalf1.addOrReplaceChild("rHalf46", CubeListBuilder.create().mirror().texOffs(16, 25).addBox(0.0F, 0.0F, 0.0F, 0, 0, 0), PartPose.offsetAndRotation(-4.7F, 0.0F, 4.4F, 0.0F, -0.1745329F, 0.0F));
             var rHalf47 = rHalf46.addOrReplaceChild("rHalf47", CubeListBuilder.create().mirror().texOffs(45, 15).addBox(-1.0F, 0.0F, -4.0F, 1, 1, 2), PartPose.offsetAndRotation(-0.5F, -1.5F, -1.0F, -0.4886922F, 0.0F, 0.0F));
                var rHalf50 = rHalf47.addOrReplaceChild("rHalf50", CubeListBuilder.create().mirror().texOffs(40, 15).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf48 = rHalf47.addOrReplaceChild("rHalf48", CubeListBuilder.create().mirror().texOffs(45, 19).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf49 = rHalf47.addOrReplaceChild("rHalf49", CubeListBuilder.create().mirror().texOffs(48, 15).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf51 = rHalf47.addOrReplaceChild("rHalf51", CubeListBuilder.create().mirror().texOffs(37, 19).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
             var rHalf52 = rHalf46.addOrReplaceChild("rHalf52", CubeListBuilder.create().mirror().texOffs(45, 15).addBox(-1.0F, 0.0F, -4.0F, 1, 1, 2), PartPose.offsetAndRotation(-0.5F, -2.0F, 1.0F, -0.6108652F, 0.0F, 0.0F));
                var rHalf54 = rHalf52.addOrReplaceChild("rHalf54", CubeListBuilder.create().mirror().texOffs(48, 15).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf55 = rHalf52.addOrReplaceChild("rHalf55", CubeListBuilder.create().mirror().texOffs(40, 15).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf56 = rHalf52.addOrReplaceChild("rHalf56", CubeListBuilder.create().mirror().texOffs(37, 19).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf53 = rHalf52.addOrReplaceChild("rHalf53", CubeListBuilder.create().mirror().texOffs(45, 19).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
             var rHalf57 = rHalf46.addOrReplaceChild("rHalf57", CubeListBuilder.create().mirror().texOffs(45, 15).addBox(-1.0F, 0.0F, -4.0F, 1, 1, 2), PartPose.offsetAndRotation(-0.5F, -2.5F, 3.0F, -0.6981317F, 0.0F, 0.0F));
                var rHalf58 = rHalf57.addOrReplaceChild("rHalf58", CubeListBuilder.create().mirror().texOffs(45, 19).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf61 = rHalf57.addOrReplaceChild("rHalf61", CubeListBuilder.create().mirror().texOffs(37, 19).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, 0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf59 = rHalf57.addOrReplaceChild("rHalf59", CubeListBuilder.create().mirror().texOffs(48, 15).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(-0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
                var rHalf60 = rHalf57.addOrReplaceChild("rHalf60", CubeListBuilder.create().mirror().texOffs(40, 15).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.2F, -0.2F, -2.0F, 0.0F, 0.0F, 0.0F));
          var rHalf2 = rHalf1.addOrReplaceChild("rHalf2", CubeListBuilder.create().mirror().texOffs(32, 10).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 2), PartPose.offsetAndRotation(0.0F, 0.0F, -4.0F, 0.0F, 0.0F, 0.0F));
             var rHalf4 = rHalf2.addOrReplaceChild("rHalf4", CubeListBuilder.create().mirror().texOffs(0, 10).addBox(-6.0F, 0.0F, 0.0F, 6, 2, 1), PartPose.offsetAndRotation(-1.0F, -3.0F, 0.0F, 0.0F, 1.0471976F, 0.0F));
                var rHalf6 = rHalf4.addOrReplaceChild("rHalf6", CubeListBuilder.create().mirror().texOffs(36, 0).addBox(0.0F, 0.0F, 0.0F, 2, 4, 1), PartPose.offsetAndRotation(-2.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                var rHalf5 = rHalf4.addOrReplaceChild("rHalf5", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(0.0F, -1.0F, 0.0F, 5, 1, 1), PartPose.offsetAndRotation(-6.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.2443461F));
                var rHalf7 = rHalf4.addOrReplaceChild("rHalf7", CubeListBuilder.create().mirror().texOffs(0, 20).addBox(-3.0F, 0.0F, 0.0F, 3, 2, 3), PartPose.offsetAndRotation(-6.0F, -0.01F, 0.0F, 0.0F, 0.1745329F, 0.0F));
                   var rHalf8 = rHalf7.addOrReplaceChild("rHalf8", CubeListBuilder.create().mirror().texOffs(18, 9).addBox(-4.0F, 0.0F, 0.0F, 4, 2, 3), PartPose.offsetAndRotation(-3.0F, -0.01F, 0.0F, 0.0F, 0.3490659F, 0.0F));
                      var rHalf9 = rHalf8.addOrReplaceChild("rHalf9", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-3.0F, 0.0F, 0.0F, 3, 6, 4), PartPose.offsetAndRotation(-4.0F, 0.01F, 0.0F, 0.0F, 0.3490659F, 0.0F));
                         var rHalf10 = rHalf9.addOrReplaceChild("rHalf10", CubeListBuilder.create().mirror().texOffs(18, 0).addBox(-6.0F, 0.0F, 0.0F, 6, 6, 3), PartPose.offsetAndRotation(-3.0F, 0.01F, 0.0F, 0.0F, 0.1745329F, 0.0F));
                            var rHalf11 = rHalf10.addOrReplaceChild("rHalf11", CubeListBuilder.create().mirror().texOffs(36, 5).addBox(-1.0F, 0.0F, 0.0F, 1, 6, 1), PartPose.offsetAndRotation(-6.0F, -0.02F, 0.0F, 0.0F, 1.0471976F, 0.0F));
             var rHalf3 = rHalf2.addOrReplaceChild("rHalf3", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, 0.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, -3.0F, 0.3F, 0.0F, 0.0F, 0.0F));
          var rHalf62 = rHalf1.addOrReplaceChild("rHalf62", CubeListBuilder.create().texOffs(28, 0).addBox(-0.1F, 0.0F, 0.0F, 0, 0, 0), PartPose.offsetAndRotation(-1.0F, 1.0F, 2.5F, 0.0F, 0.0F, 0.0F));
             var rHalf66 = rHalf62.addOrReplaceChild("rHalf66", CubeListBuilder.create().mirror().texOffs(20, 32).addBox(0.0F, -1.0F, 0.0F, 1, 1, 10), PartPose.offsetAndRotation(-3.0F, 2.5F, -9.5F, 0.0F, 0.0F, 0.6108652F));
                var rHalf67 = rHalf66.addOrReplaceChild("rHalf67", CubeListBuilder.create().mirror().texOffs(18, 43).addBox(0.0F, 0.0F, 0.0F, 1, 1, 10), PartPose.offsetAndRotation(0.0F, -1.5F, 0.0F, 0.0F, 0.0F, 0.0F));
             var rHalf63 = rHalf62.addOrReplaceChild("rHalf63", CubeListBuilder.create().texOffs(20, 32).addBox(0.0F, 0.0F, 0.0F, 1, 1, 10), PartPose.offsetAndRotation(-3.0F, -2.0F, -9.5F, 0.0F, 0.0F, -0.6108652F));
                var rHalf65 = rHalf63.addOrReplaceChild("rHalf65", CubeListBuilder.create().texOffs(19, 54).addBox(-2.0F, 0.0F, -0.3F, 2, 2, 3), PartPose.offsetAndRotation(1.5F, 0.0F, 10.6F, -1.5707963F, 0.0F, 0.0F));
                var rHalf64 = rHalf63.addOrReplaceChild("rHalf64", CubeListBuilder.create().mirror().texOffs(18, 43).addBox(0.0F, 0.0F, 0.0F, 1, 1, 10), PartPose.offsetAndRotation(0.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
             var rHalf68 = rHalf62.addOrReplaceChild("rHalf68", CubeListBuilder.create().texOffs(23, 54).addBox(-0.5F, -0.5F, 0.0F, 3, 3, 6), PartPose.offsetAndRotation(-5.0F, 3.5F, -4.5F, 0.0F, 0.0F, 0.0F));
                var rHalf72 = rHalf68.addOrReplaceChild("rHalf72", CubeListBuilder.create().texOffs(56, 14).addBox(0.0F, 0.0F, 0.0F, 2, 2, 3), PartPose.offsetAndRotation(-1.0F, 1.0F, 1.0F, 0.0F, 0.0F, 0.0F));
                var rHalf69 = rHalf68.addOrReplaceChild("rHalf69", CubeListBuilder.create().texOffs(34, 24).addBox(-0.5F, 0.1F, 0.0F, 1, 1, 5), PartPose.offsetAndRotation(1.0F, 1.0F, -5.0F, 0.0F, 0.0F, 0.0F));
                var rHalf71 = rHalf68.addOrReplaceChild("rHalf71", CubeListBuilder.create().mirror().texOffs(34, 24).addBox(-0.5F, 0.1F, 0.0F, 1, 1, 5), PartPose.offsetAndRotation(1.0F, 1.0F, -5.0F, 0.0F, 0.0F, -2.0943951F));
                var rHalf74 = rHalf68.addOrReplaceChild("rHalf74", CubeListBuilder.create().texOffs(24, 24).addBox(-2.0F, 0.0F, 0.0F, 2, 2, 6), PartPose.offsetAndRotation(0.0F, 0.0F, 3.5F, 0.7853982F, 1.5707963F, 0.0F));
                var rHalf73 = rHalf68.addOrReplaceChild("rHalf73", CubeListBuilder.create().texOffs(8, 51).addBox(0.0F, 0.0F, 0.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 6.0F, 0.0F, 0.0F, 0.0F));
                var rHalf70 = rHalf68.addOrReplaceChild("rHalf70", CubeListBuilder.create().texOffs(34, 24).addBox(-0.5F, 0.1F, 0.0F, 1, 1, 5), PartPose.offsetAndRotation(1.0F, 1.0F, -5.0F, 0.0F, 0.0F, 2.0943951F));
      return LayerDefinition.create(mesh, 128, 64);
   }

   @Override
   public void setupAnim(EntityIllusionDrone entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
   }

   @Override
   public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int packedLight, int packedOverlay, int color) {
      this.root.render(pose, buffer, packedLight, packedOverlay, color);
   }

   /**
    * Fiel: passe de efeitos do EffectModelRenderer (renderEffects=true) —
    * apenas os consumidores renderMuzzleFlash, nas transformacoes das partes.
    */
   public void renderMuzzleFlashes(PoseStack pose, MultiBufferSource buffers, int packedLight, int packedOverlay) {
      for (int i = 0; i < this.muzzleChains.length; i++) {
         pose.pushPose();
         for (ModelPart part : this.muzzleChains[i]) {
            part.translateAndRotate(pose);
         }
         this.renderMuzzleFlash(i, pose, buffers);
         pose.popPose();
      }
   }

   /** Fiel: ModelIllusionDrone.renderMuzzleFlash do original. */
   private void renderMuzzleFlash(int type, PoseStack pose, MultiBufferSource buffers) {
      float scale = 0.0625F;
      BuiltinItemRenderer.rotateDeg(pose, 90.0F, 1.0F, 0.0F, 0.0F);
      pose.translate((type < 2 ? -0.5F : 0.5F) * scale, 0.5F * scale, -((type & 1) == 0 ? 0.25F : 0.75F) * scale);
      MuzzleFlash.renderFire(pose, buffers, scale * (1.0F - muzzleFlash) * 4.0F, muzzleFlash * 7.0F);
   }
}
