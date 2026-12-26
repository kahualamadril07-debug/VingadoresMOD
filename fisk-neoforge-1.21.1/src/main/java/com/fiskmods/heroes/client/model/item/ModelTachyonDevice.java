package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelTachyonDevice (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel). */
public class ModelTachyonDevice {
   public final ModelPart shape1;

   public ModelTachyonDevice(ModelPart root) {
      this.shape1 = root.getChild("shape1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var shape1 = meshRoot.addOrReplaceChild("shape1", CubeListBuilder.create().texOffs(10, 0).addBox(-1.5F, -7.0F, -1.0F, 3, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var shape3 = shape1.addOrReplaceChild("shape3", CubeListBuilder.create().texOffs(10, 0).addBox(-1.5F, -7.0F, -1.0F, 3, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) Math.PI));
            var shape20 = shape3.addOrReplaceChild("shape20", CubeListBuilder.create().mirror().texOffs(4, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.5F, -6.5F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
               var shape21 = shape20.addOrReplaceChild("shape21", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                  var shape22 = shape21.addOrReplaceChild("shape22", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                     var shape23 = shape22.addOrReplaceChild("shape23", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                        var shape24 = shape23.addOrReplaceChild("shape24", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                           var shape25 = shape24.addOrReplaceChild("shape25", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                              var shape26 = shape25.addOrReplaceChild("shape26", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                                 var shape27 = shape26.addOrReplaceChild("shape27", CubeListBuilder.create().mirror().texOffs(4, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                                    var shape28 = shape27.addOrReplaceChild("shape28", CubeListBuilder.create().mirror().texOffs(4, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                           var shape29 = shape24.addOrReplaceChild("shape29", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5F, -1.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                              var shape30 = shape29.addOrReplaceChild("shape30", CubeListBuilder.create().texOffs(6, 3).addBox(0.5F, -2.5F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.41887903F, 0.0F, 0.0F));
                                 var shape35 = shape30.addOrReplaceChild("shape35", CubeListBuilder.create().mirror().texOffs(6, 3).addBox(-1.5F, -2.5F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0017453292F, 0.0F));
                                 var shape31 = shape30.addOrReplaceChild("shape31", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -5.0F, -0.5F, 2, 5, 1), PartPose.offsetAndRotation(0.0F, -1.5F, -0.5F, 0.0F, 0.0F, 0.0F));
                                    var shape33 = shape31.addOrReplaceChild("shape33", CubeListBuilder.create().texOffs(4, 8).addBox(-1.5F, -2.0F, -1.0F, 3, 2, 1), PartPose.offsetAndRotation(0.0F, -5.0F, 0.5F, (float) (Math.PI / 15), 0.0F, 0.0F));
                                       var shape34 = shape33.addOrReplaceChild("shape34", CubeListBuilder.create().texOffs(4, 11).addBox(-1.0F, -1.0F, 0.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, (float) (-Math.PI / 12), 0.0F, 0.0F));
                                    var shape32 = shape31.addOrReplaceChild("shape32", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -5.7F, -0.7F, 1, 6, 1), PartPose.offsetAndRotation(0.0F, -0.7F, -0.5F, -0.034906585F, 0.0F, 0.0F));
            var shape4 = shape3.addOrReplaceChild("shape4", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.5F, -6.5F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
               var shape5 = shape4.addOrReplaceChild("shape5", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                  var shape6 = shape5.addOrReplaceChild("shape6", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                     var shape7 = shape6.addOrReplaceChild("shape7", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                        var shape8 = shape7.addOrReplaceChild("shape8", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                           var shape9 = shape8.addOrReplaceChild("shape9", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                              var shape10 = shape9.addOrReplaceChild("shape10", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                                 var shape11 = shape10.addOrReplaceChild("shape11", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                                    var shape12 = shape11.addOrReplaceChild("shape12", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                           var shape13 = shape8.addOrReplaceChild("shape13", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5F, -1.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                              var shape14 = shape13.addOrReplaceChild("shape14", CubeListBuilder.create().texOffs(6, 3).addBox(0.5F, -2.5F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.41887903F, 0.0F, 0.0F));
                                 var shape15 = shape14.addOrReplaceChild("shape15", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -5.0F, -0.5F, 2, 5, 1), PartPose.offsetAndRotation(0.0F, -1.5F, -0.5F, 0.0F, 0.0F, 0.0F));
                                    var shape16 = shape15.addOrReplaceChild("shape16", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -5.7F, -0.7F, 1, 6, 1), PartPose.offsetAndRotation(0.0F, -0.7F, -0.5F, -0.034906585F, 0.0F, 0.0F));
                                    var shape17 = shape15.addOrReplaceChild("shape17", CubeListBuilder.create().texOffs(4, 8).addBox(-1.5F, -2.0F, -1.0F, 3, 2, 1), PartPose.offsetAndRotation(0.0F, -5.0F, 0.5F, (float) (Math.PI / 15), 0.0F, 0.0F));
                                       var shape18 = shape17.addOrReplaceChild("shape18", CubeListBuilder.create().texOffs(4, 11).addBox(-1.0F, -1.0F, 0.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, (float) (-Math.PI / 12), 0.0F, 0.0F));
                                 var shape19 = shape14.addOrReplaceChild("shape19", CubeListBuilder.create().mirror().texOffs(6, 3).addBox(-1.5F, -2.5F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0017453292F, 0.0F));
         var shape53 = shape1.addOrReplaceChild("shape53", CubeListBuilder.create().mirror().texOffs(4, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.5F, -6.5F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
            var shape54 = shape53.addOrReplaceChild("shape54", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
               var shape55 = shape54.addOrReplaceChild("shape55", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                  var shape56 = shape55.addOrReplaceChild("shape56", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                     var shape57 = shape56.addOrReplaceChild("shape57", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                        var shape62 = shape57.addOrReplaceChild("shape62", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5F, -1.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                           var shape63 = shape62.addOrReplaceChild("shape63", CubeListBuilder.create().texOffs(6, 3).addBox(0.5F, -2.5F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.41887903F, 0.0F, 0.0F));
                              var shape68 = shape63.addOrReplaceChild("shape68", CubeListBuilder.create().mirror().texOffs(6, 3).addBox(-1.5F, -2.5F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0017453292F, 0.0F));
                              var shape64 = shape63.addOrReplaceChild("shape64", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -5.0F, -0.5F, 2, 5, 1), PartPose.offsetAndRotation(0.0F, -1.5F, -0.5F, 0.0F, 0.0F, 0.0F));
                                 var shape65 = shape64.addOrReplaceChild("shape65", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -5.7F, -0.7F, 1, 6, 1), PartPose.offsetAndRotation(0.0F, -0.7F, -0.5F, -0.034906585F, 0.0F, 0.0F));
                                 var shape66 = shape64.addOrReplaceChild("shape66", CubeListBuilder.create().texOffs(4, 8).addBox(-1.5F, -2.0F, -1.0F, 3, 2, 1), PartPose.offsetAndRotation(0.0F, -5.0F, 0.5F, (float) (Math.PI / 15), 0.0F, 0.0F));
                                    var shape67 = shape66.addOrReplaceChild("shape67", CubeListBuilder.create().texOffs(4, 11).addBox(-1.0F, -1.0F, 0.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, (float) (-Math.PI / 12), 0.0F, 0.0F));
                        var shape58 = shape57.addOrReplaceChild("shape58", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                           var shape59 = shape58.addOrReplaceChild("shape59", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                              var shape60 = shape59.addOrReplaceChild("shape60", CubeListBuilder.create().mirror().texOffs(4, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
                                 var shape61 = shape60.addOrReplaceChild("shape61", CubeListBuilder.create().mirror().texOffs(4, 0).addBox(-1.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 18)));
         var shape36 = shape1.addOrReplaceChild("shape36", CubeListBuilder.create().texOffs(10, 4).addBox(-1.0F, -7.2F, -1.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 2)));
         var shape2 = shape1.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(10, 4).addBox(-1.0F, -7.2F, -1.0F, 2, 2, 2), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 2)));
         var shape37 = shape1.addOrReplaceChild("shape37", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.5F, -6.5F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
            var shape38 = shape37.addOrReplaceChild("shape38", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
               var shape39 = shape38.addOrReplaceChild("shape39", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                  var shape40 = shape39.addOrReplaceChild("shape40", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                     var shape41 = shape40.addOrReplaceChild("shape41", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                        var shape46 = shape41.addOrReplaceChild("shape46", CubeListBuilder.create().texOffs(8, 0).addBox(-0.5F, -1.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                           var shape47 = shape46.addOrReplaceChild("shape47", CubeListBuilder.create().texOffs(6, 3).addBox(0.5F, -2.5F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.41887903F, 0.0F, 0.0F));
                              var shape52 = shape47.addOrReplaceChild("shape52", CubeListBuilder.create().mirror().texOffs(6, 3).addBox(-1.5F, -2.5F, -1.0F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0017453292F, 0.0F));
                              var shape48 = shape47.addOrReplaceChild("shape48", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -5.0F, -0.5F, 2, 5, 1), PartPose.offsetAndRotation(0.0F, -1.5F, -0.5F, 0.0F, 0.0F, 0.0F));
                                 var shape50 = shape48.addOrReplaceChild("shape50", CubeListBuilder.create().texOffs(4, 8).addBox(-1.5F, -2.0F, -1.0F, 3, 2, 1), PartPose.offsetAndRotation(0.0F, -5.0F, 0.5F, (float) (Math.PI / 15), 0.0F, 0.0F));
                                    var shape51 = shape50.addOrReplaceChild("shape51", CubeListBuilder.create().texOffs(4, 11).addBox(-1.0F, -1.0F, 0.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, -2.0F, -1.0F, (float) (-Math.PI / 12), 0.0F, 0.0F));
                                 var shape49 = shape48.addOrReplaceChild("shape49", CubeListBuilder.create().texOffs(0, 8).addBox(-0.5F, -5.7F, -0.7F, 1, 6, 1), PartPose.offsetAndRotation(0.0F, -0.7F, -0.5F, -0.034906585F, 0.0F, 0.0F));
                        var shape42 = shape41.addOrReplaceChild("shape42", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                           var shape43 = shape42.addOrReplaceChild("shape43", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                              var shape44 = shape43.addOrReplaceChild("shape44", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
                                 var shape45 = shape44.addOrReplaceChild("shape45", CubeListBuilder.create().texOffs(4, 0).addBox(0.0F, 0.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 18)));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      poseStack.translate(this.shape1.x / 16.0F, this.shape1.y / 16.0F, this.shape1.z / 16.0F);
      poseStack.scale(0.35F, 0.35F, 0.35F);
      poseStack.translate(-this.shape1.x / 16.0F, -this.shape1.y / 16.0F, -this.shape1.z / 16.0F);
      this.shape1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
   }
}
