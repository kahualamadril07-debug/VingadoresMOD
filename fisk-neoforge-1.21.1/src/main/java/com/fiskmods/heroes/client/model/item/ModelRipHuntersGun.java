package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelRipHuntersGun (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel). */
public class ModelRipHuntersGun {
   public final ModelPart shape1;
   public final ModelPart shape50;

   public ModelRipHuntersGun(ModelPart root) {
      this.shape1 = root.getChild("shape1");
      this.shape50 = root.getChild("shape1").getChild("shape2").getChild("shape33").getChild("shape50");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(0, 0).addBox(-1.0F, -1.0F, -14.0F, 2, 2, 14), PartPose.offsetAndRotation(0.0F, -9.0F, -16.0F, 0.0F, 0.0F, 0.0F));
         var shape68 = shape1.addOrReplaceChild("shape68", CubeListBuilder.create().texOffs(23, 3).addBox(-0.5F, 0.0F, 0.0F, 1, 2, 2), PartPose.offsetAndRotation(0.0F, -1.0F, -13.0F, 0.61086524F, 0.0F, 0.0F));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 0).addBox(-1.5F, -1.5F, -3.0F, 3, 3, 3), PartPose.offsetAndRotation(0.0F, 0.0F, 3.0F, 0.0F, 0.0F, 0.0F));
            var shape3 = shape2.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(41, 24).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 2), PartPose.offsetAndRotation(0.0F, -1.5F, -3.0F, 0.43633232F, 0.0F, 0.0F));
               var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(37, 15).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 8), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, -0.43633232F, 0.0F, 0.0F));
                  var shape25 = shape4.addOrReplaceChild("shape25", CubeListBuilder.create().mirror().texOffs(40, 7).addBox(0.0F, 0.0F, -3.5F, 1, 1, 7), PartPose.offsetAndRotation(0.5F, 0.0F, 4.5F, 0.0F, 0.0F, (float) (Math.PI / 6)));
                     var shape26 = shape25.addOrReplaceChild("shape26", CubeListBuilder.create().mirror().texOffs(47, 15).addBox(-1.0F, 0.0F, -0.5F, 1, 7, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 3.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                        var shape27 = shape26.addOrReplaceChild("shape27", CubeListBuilder.create().mirror().texOffs(40, 9).addBox(-0.5F, 0.0F, -1.0F, 1, 4, 1), PartPose.offsetAndRotation(-0.5F, 0.0F, 0.5F, (float) (Math.PI / 10), 0.0F, 0.0F));
                           var shape28 = shape27.addOrReplaceChild("shape28", CubeListBuilder.create().mirror().texOffs(39, 4).addBox(-0.5F, -1.0F, 0.0F, 1, 4, 1), PartPose.offsetAndRotation(0.0F, 4.0F, -1.0F, 0.6632251F, 0.0F, 0.0F));
                              var shape30 = shape28.addOrReplaceChild("shape30", CubeListBuilder.create().mirror().texOffs(43, 7).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
                              var shape29 = shape28.addOrReplaceChild("shape29", CubeListBuilder.create().mirror().texOffs(0, 8).addBox(-0.5F, 0.0F, -2.0F, 1, 3, 3), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.61086524F, 0.0F, 0.0F));
                        var shape31 = shape26.addOrReplaceChild("shape31", CubeListBuilder.create().mirror().texOffs(43, 0).addBox(-0.5F, -3.0F, 0.0F, 1, 3, 4), PartPose.offsetAndRotation(-0.5F, 7.0F, -0.5F, -0.38397244F, 0.0F, 0.0F));
                     var shape32 = shape25.addOrReplaceChild("shape32", CubeListBuilder.create().mirror().texOffs(28, 23).addBox(-1.0F, 0.0F, -3.0F, 1, 1, 6), PartPose.offsetAndRotation(1.0F, 0.0F, -0.5F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                  var shape17 = shape4.addOrReplaceChild("shape17", CubeListBuilder.create().texOffs(40, 7).addBox(-1.0F, 0.0F, -3.5F, 1, 1, 7), PartPose.offsetAndRotation(-0.5F, 0.0F, 4.5F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                     var shape24 = shape17.addOrReplaceChild("shape24", CubeListBuilder.create().texOffs(28, 23).addBox(0.0F, 0.0F, -3.0F, 1, 1, 6), PartPose.offsetAndRotation(-1.0F, 0.0F, -0.5F, 0.0F, 0.0F, (float) (Math.PI / 6)));
                     var shape18 = shape17.addOrReplaceChild("shape18", CubeListBuilder.create().texOffs(47, 15).addBox(0.0F, 0.0F, -0.5F, 1, 7, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 3.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
                        var shape19 = shape18.addOrReplaceChild("shape19", CubeListBuilder.create().texOffs(40, 9).addBox(-0.5F, 0.0F, -1.0F, 1, 4, 1), PartPose.offsetAndRotation(0.5F, 0.0F, 0.5F, (float) (Math.PI / 10), 0.0F, 0.0F));
                           var shape20 = shape19.addOrReplaceChild("shape20", CubeListBuilder.create().texOffs(39, 4).addBox(-0.5F, -1.0F, 0.0F, 1, 4, 1), PartPose.offsetAndRotation(0.0F, 4.0F, -1.0F, 0.6632251F, 0.0F, 0.0F));
                              var shape21 = shape20.addOrReplaceChild("shape21", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, 0.0F, -2.0F, 1, 3, 3), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.61086524F, 0.0F, 0.0F));
                              var shape22 = shape20.addOrReplaceChild("shape22", CubeListBuilder.create().texOffs(43, 7).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, -0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
                        var shape23 = shape18.addOrReplaceChild("shape23", CubeListBuilder.create().texOffs(43, 0).addBox(-0.5F, -3.0F, 0.0F, 1, 3, 4), PartPose.offsetAndRotation(0.5F, 7.0F, -0.5F, -0.38397244F, 0.0F, 0.0F));
                  var shape5 = shape4.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(21, 16).addBox(-0.5F, 0.0F, -1.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 8.0F, (float) (Math.PI / 10), 0.0F, 0.0F));
                     var shape8 = shape5.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, -1.0F, 2, 3, 1), PartPose.offsetAndRotation(0.0F, 0.86F, 0.0F, 0.0F, 0.0F, 0.0F));
                        var shape9 = shape8.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(6, 16).addBox(-1.0F, 0.0F, 0.0F, 2, 3, 1), PartPose.offsetAndRotation(0.0F, 3.4F, -0.9F, 0.6632251F, 0.0F, 0.0F));
                           var shape10 = shape9.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(0, 20).addBox(-1.0F, 0.0F, 0.0F, 2, 3, 1), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.61086524F, 0.0F, 0.0F));
                              var shape11 = shape10.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(18, 18).addBox(-1.5F, 0.0F, -5.0F, 3, 6, 5), PartPose.offsetAndRotation(0.0F, 3.0F, 0.3F, -1.0297443F, 0.0F, 0.0F));
                                 var shape12 = shape11.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(29, 11).addBox(-1.5F, 0.0F, -5.0F, 3, 7, 5), PartPose.offsetAndRotation(0.0F, 6.0F, 0.0F, (float) (-Math.PI / 12), 0.0F, 0.0F));
                                    var shape13 = shape12.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(29, 3).addBox(-1.5F, -6.0F, -2.0F, 3, 6, 2), PartPose.offsetAndRotation(0.0F, 7.0F, -5.0F, -0.3281219F, 0.0F, 0.0F));
                           var shape14 = shape9.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(19, 18).addBox(-0.5F, -4.0F, -1.0F, 1, 4, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 1.0F, -0.61086524F, 0.0F, 0.0F));
                              var shape16 = shape14.addOrReplaceChild("shape16", CubeListBuilder.create().texOffs(36, 24).addBox(-0.5F, 0.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.0F, -2.5F, 0.0F, 0.0F, 0.0F, 0.0F));
                              var shape15 = shape14.addOrReplaceChild("shape15", CubeListBuilder.create().texOffs(6, 20).addBox(-0.5F, -1.0F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, -4.0F, 0.0F, 0.6457718F, 0.0F, 0.0F));
                     var shape6 = shape5.addOrReplaceChild("shape6", CubeListBuilder.create().mirror().texOffs(25, 16).addBox(-1.0F, 0.0F, -1.0F, 1, 1, 1), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5267404F));
                     var shape7 = shape5.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(25, 16).addBox(0.0F, 0.0F, -1.0F, 1, 1, 1), PartPose.offsetAndRotation(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5267404F));
            var shape33 = shape2.addOrReplaceChild("shape33", CubeListBuilder.create().texOffs(0, 16).addBox(-0.5F, -0.5F, -9.0F, 1, 1, 13), PartPose.offsetAndRotation(0.0F, 1.8F, 2.9F, 0.0F, 0.0F, 0.0F));
               var shape34 = shape33.addOrReplaceChild("shape34", CubeListBuilder.create().texOffs(49, 7).addBox(-1.0F, -1.0F, -2.0F, 2, 4, 2), PartPose.offsetAndRotation(0.0F, 0.12F, -2.9F, 0.0F, 0.0F, 0.0F));
                  var shape35 = shape34.addOrReplaceChild("shape35", CubeListBuilder.create().texOffs(0, 24).addBox(-1.0F, -1.0F, 0.0F, 2, 1, 2), PartPose.offsetAndRotation(0.0F, 3.0F, -2.0F, (float) (-Math.PI / 6), 0.0F, 0.0F));
                     var shape36 = shape35.addOrReplaceChild("shape36", CubeListBuilder.create().texOffs(40, 24).addBox(-1.0F, -1.0F, 0.0F, 2, 1, 7), PartPose.offsetAndRotation(0.0F, 0.0F, 2.0F, (float) (Math.PI / 6), 0.0F, 0.0F));
                        var shape47 = shape36.addOrReplaceChild("shape47", CubeListBuilder.create().texOffs(41, 0).addBox(-0.5F, -0.5F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 4.2F, 0.4712389F, 0.0F, 0.0F));
                           var shape48 = shape47.addOrReplaceChild("shape48", CubeListBuilder.create().texOffs(33, 1).addBox(-0.5F, 0.0F, -1.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 1.5F, 0.0F, -0.40142572F, 0.0F, 0.0F));
                              var shape49 = shape48.addOrReplaceChild("shape49", CubeListBuilder.create().texOffs(37, 1).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, -0.6632251F, 0.0F, 0.0F));
                        var shape37 = shape36.addOrReplaceChild("shape37", CubeListBuilder.create().texOffs(5, 7).addBox(-1.0F, 0.0F, -1.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, -1.0F, 6.5F, (float) (Math.PI / 6), 0.0F, 0.0F));
                           var shape38 = shape37.addOrReplaceChild("shape38", CubeListBuilder.create().texOffs(8, 11).addBox(-1.0F, 0.0F, 0.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.4F, 0.87266463F, 0.0F, 0.0F));
                           var shape39 = shape37.addOrReplaceChild("shape39", CubeListBuilder.create().texOffs(29, 0).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, (float) (-Math.PI / 6), 0.0F, 0.0F));
                              var shape40 = shape39.addOrReplaceChild("shape40", CubeListBuilder.create().texOffs(25, 0).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.43633232F, 0.0F, 0.0F));
                                 var shape41 = shape40.addOrReplaceChild("shape41", CubeListBuilder.create().texOffs(21, 0).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0), 0.0F, 0.0F));
                                    var shape42 = shape41.addOrReplaceChild("shape42", CubeListBuilder.create().texOffs(19, 3).addBox(-0.5F, 0.0F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.43633232F, 0.0F, 0.0F));
                                       var shape43 = shape42.addOrReplaceChild("shape43", CubeListBuilder.create().texOffs(9, 0).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, -0.54105204F, 0.0F, 0.0F));
                                          var shape44 = shape43.addOrReplaceChild("shape44", CubeListBuilder.create().texOffs(15, 16).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.61086524F, 0.0F, 0.0F));
                                             var shape45 = shape44.addOrReplaceChild("shape45", CubeListBuilder.create().texOffs(15, 19).addBox(-0.5F, 0.0F, -1.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, -0.43633232F, 0.0F, 0.0F));
                                                var shape46 = shape45.addOrReplaceChild("shape46", CubeListBuilder.create().texOffs(0, 6).addBox(-1.0F, 0.0F, -1.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, (float) (-Math.PI / 9), 0.0F, 0.0F));
               var shape50 = shape33.addOrReplaceChild("shape50", CubeListBuilder.create().texOffs(18, 7).addBox(-1.5F, 0.6F, -2.5F, 3, 2, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
                  var shape57 = shape50.addOrReplaceChild("shape57", CubeListBuilder.create().texOffs(18, 7).addBox(-1.5F, 0.6F, -2.5F, 3, 2, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) Math.PI));
                     var shape58 = shape57.addOrReplaceChild("shape58", CubeListBuilder.create().texOffs(18, 8).addBox(-0.5F, -2.4F, -2.7F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                        var shape59 = shape58.addOrReplaceChild("shape59", CubeListBuilder.create().texOffs(18, 10).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -1.9F, 1.7F, 0.0F, 0.0F, 0.0F));
                  var shape63 = shape50.addOrReplaceChild("shape63", CubeListBuilder.create().texOffs(18, 7).addBox(-1.5F, 0.6F, -2.5F, 3, 2, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 5.0 / 3.0)));
                     var shape64 = shape63.addOrReplaceChild("shape64", CubeListBuilder.create().texOffs(18, 8).addBox(-0.5F, -2.4F, -2.7F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                        var shape65 = shape64.addOrReplaceChild("shape65", CubeListBuilder.create().texOffs(18, 10).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -1.9F, 1.7F, 0.0F, 0.0F, 0.0F));
                  var shape66 = shape50.addOrReplaceChild("shape66", CubeListBuilder.create().texOffs(18, 8).addBox(-0.5F, -2.4F, -2.7F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                     var shape67 = shape66.addOrReplaceChild("shape67", CubeListBuilder.create().texOffs(18, 10).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -1.9F, 1.7F, 0.0F, 0.0F, 0.0F));
                  var shape60 = shape50.addOrReplaceChild("shape60", CubeListBuilder.create().texOffs(18, 7).addBox(-1.5F, 0.6F, -2.5F, 3, 2, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 4.0 / 3.0)));
                     var shape61 = shape60.addOrReplaceChild("shape61", CubeListBuilder.create().texOffs(18, 8).addBox(-0.5F, -2.4F, -2.7F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                        var shape62 = shape61.addOrReplaceChild("shape62", CubeListBuilder.create().texOffs(18, 10).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -1.9F, 1.7F, 0.0F, 0.0F, 0.0F));
                  var shape54 = shape50.addOrReplaceChild("shape54", CubeListBuilder.create().texOffs(18, 7).addBox(-1.5F, 0.6F, -2.5F, 3, 2, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 3.0)));
                     var shape55 = shape54.addOrReplaceChild("shape55", CubeListBuilder.create().texOffs(18, 8).addBox(-0.5F, -2.4F, -2.7F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                        var shape56 = shape55.addOrReplaceChild("shape56", CubeListBuilder.create().texOffs(18, 10).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -1.9F, 1.7F, 0.0F, 0.0F, 0.0F));
                  var shape51 = shape50.addOrReplaceChild("shape51", CubeListBuilder.create().texOffs(18, 7).addBox(-1.5F, 0.6F, -2.5F, 3, 2, 5), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 3)));
                     var shape52 = shape51.addOrReplaceChild("shape52", CubeListBuilder.create().texOffs(18, 8).addBox(-0.5F, -2.4F, -2.7F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                        var shape53 = shape52.addOrReplaceChild("shape53", CubeListBuilder.create().texOffs(18, 10).addBox(-0.5F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, -1.9F, 1.7F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
