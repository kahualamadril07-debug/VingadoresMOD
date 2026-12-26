package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelScimitar (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel). */
public class ModelScimitar {
   public final ModelPart root;

   public ModelScimitar(ModelPart root) {
      this.root = root.getChild("root");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var root = meshRoot.addOrReplaceChild("root", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.5F, 0.0F, -0.75F, 0.0F, 0.0F, 0.0F));
         var sword = root.addOrReplaceChild("sword", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var blade3 = sword.addOrReplaceChild("blade3", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 23.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var bone2 = blade3.addOrReplaceChild("bone2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5F, -24.0F, 1.0F, 0.0F, 0.0F, 0.0F));
                  var bone3 = bone2.addOrReplaceChild("bone3", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -20.5754F, -0.9533F, 0.0F, 0.0F, 0.0F));
                     var bone13 = bone3.addOrReplaceChild("bone13", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 20.5754F, 0.9533F, 0.0436F, 0.0F, 0.0F));
                        var cube_r1 = bone13.addOrReplaceChild("cube_r1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0436F, 0.0F, 0.0F));
                        var bone4 = bone13.addOrReplaceChild("bone4", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -3.909F, -1.1707F, -0.0873F, 0.0F, 0.0F));
                           var cube_r2 = bone4.addOrReplaceChild("cube_r2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0873F, 0.0F, 0.0F));
                           var bone5 = bone4.addOrReplaceChild("bone5", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -3.0406F, 0.7348F, -0.1309F, 0.0F, 0.0F));
                              var cube_r3 = bone5.addOrReplaceChild("cube_r3", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
                              var bone6 = bone5.addOrReplaceChild("bone6", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -2.7808F, -1.5058F, 0.0F, 0.0F, 0.0F));
                                 var cube_r4 = bone6.addOrReplaceChild("cube_r4", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1309F, 0.0F, 0.0F));
                                 var bone7 = bone6.addOrReplaceChild("bone7", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9829F, -0.2611F, 0.0F, 0.0F, 0.0F));
                                    var cube_r5 = bone7.addOrReplaceChild("cube_r5", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0436F, 0.0F, 0.0F));
                                    var bone8 = bone7.addOrReplaceChild("bone8", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9981F, -0.0872F, 0.0F, 0.0F, 0.0F));
                                       var cube_r6 = bone8.addOrReplaceChild("cube_r6", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0436F, 0.0F, 0.0F));
                                       var bone9 = bone8.addOrReplaceChild("bone9", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9981F, 0.0872F, 0.0611F, 0.0F, 0.0F));
                                          var cube_r7 = bone9.addOrReplaceChild("cube_r7", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1745F, 0.0F, 0.0F));
                                          var bone10 = bone9.addOrReplaceChild("bone10", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9696F, 0.3473F, -0.0436F, 0.0F, 0.0F));
                                             var cube_r8 = bone10.addOrReplaceChild("cube_r8", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3054F, 0.0F, 0.0F));
                                             var bone11 = bone10.addOrReplaceChild("bone11", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -2.8612F, 0.9021F, -0.0436F, 0.0F, 0.0F));
                                                var cube_r9 = bone11.addOrReplaceChild("cube_r9", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.4363F, 0.0F, 0.0F));
                  var D5 = bone2.addOrReplaceChild("D5", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, -0.082F, 0.0F, 0.0F, 0.0F));
                     var bone20 = D5.addOrReplaceChild("bone20", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.7578F, -5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                        var cube_r10 = bone20.addOrReplaceChild("cube_r10", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0436F, 0.0F, 0.0F));
                        var bone19 = bone20.addOrReplaceChild("bone19", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -2.9971F, 0.1309F, -0.0873F, 0.0F, 0.0F));
                           var cube_r11 = bone19.addOrReplaceChild("cube_r11", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1309F, 0.0F, 0.0F));
                           var bone18 = bone19.addOrReplaceChild("bone18", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -2.9743F, 0.3916F, 0.0F, 0.0F, 0.0F));
                              var cube_r12 = bone18.addOrReplaceChild("cube_r12", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3054F, 0.0F, 0.0F));
                              var bone17 = bone18.addOrReplaceChild("bone17", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.0039F, -1.4363F, 0.453F, 0.0F, 0.0F, 0.0F));
                                 var cube_r13 = bone17.addOrReplaceChild("cube_r13", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.48F, 0.0F, 0.0F));
                                 var bone = bone17.addOrReplaceChild("bone", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.3123F, 1.8105F, -0.0873F, 0.0F, 0.0F));
                                    var cube_r14 = bone.addOrReplaceChild("cube_r14", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.0F, 0.0F));
                                    var bone12 = bone.addOrReplaceChild("bone12", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.001F, -1.2321F, -1.866F, -0.0436F, 0.0F, 0.0F));
                                       var cube_r15 = bone12.addOrReplaceChild("cube_r15", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3054F, 0.0F, 0.0F));
                                       var bone14 = bone12.addOrReplaceChild("bone14", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.75F, -1.9074F, -0.6014F, -0.0436F, 0.0F, 0.0F));
                                          var cube_r16 = bone14.addOrReplaceChild("cube_r16", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1309F, 0.0F, 0.0F));
                                          var bone15 = bone14.addOrReplaceChild("bone15", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9829F, -0.2611F, 0.1309F, 0.0F, 0.0F));
                                             var cube_r17 = bone15.addOrReplaceChild("cube_r17", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1309F, 0.0F, 0.0F));
                                             var bone16 = bone15.addOrReplaceChild("bone16", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9829F, 0.2611F, 0.0F, 0.0F, 0.0F));
                                                var cube_r18 = bone16.addOrReplaceChild("cube_r18", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
               var bone21 = blade3.addOrReplaceChild("bone21", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5195F, -24.0F, 1.0F, 0.0F, 0.0F, 0.0F));
                  var bone22 = bone21.addOrReplaceChild("bone22", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -20.5754F, -0.9533F, 0.0F, 0.0F, 0.0F));
                     var bone23 = bone22.addOrReplaceChild("bone23", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 20.5754F, 0.9533F, 0.0436F, 0.0F, 0.0F));
                        var cube_r19 = bone23.addOrReplaceChild("cube_r19", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0436F, 0.0F, 0.0F));
                        var bone24 = bone23.addOrReplaceChild("bone24", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -3.909F, -1.1707F, -0.0873F, 0.0F, 0.0F));
                           var cube_r20 = bone24.addOrReplaceChild("cube_r20", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0873F, 0.0F, 0.0F));
                           var bone25 = bone24.addOrReplaceChild("bone25", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -3.0406F, 0.7348F, -0.1309F, 0.0F, 0.0F));
                              var cube_r21 = bone25.addOrReplaceChild("cube_r21", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1745F, 0.0F, 0.0F));
                              var bone26 = bone25.addOrReplaceChild("bone26", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -2.7808F, -1.5058F, 0.0F, 0.0F, 0.0F));
                                 var cube_r22 = bone26.addOrReplaceChild("cube_r22", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1309F, 0.0F, 0.0F));
                                 var bone27 = bone26.addOrReplaceChild("bone27", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9829F, -0.2611F, 0.0F, 0.0F, 0.0F));
                                    var cube_r23 = bone27.addOrReplaceChild("cube_r23", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0436F, 0.0F, 0.0F));
                                    var bone28 = bone27.addOrReplaceChild("bone28", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9981F, -0.0872F, 0.0F, 0.0F, 0.0F));
                                       var cube_r24 = bone28.addOrReplaceChild("cube_r24", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0436F, 0.0F, 0.0F));
                                       var bone29 = bone28.addOrReplaceChild("bone29", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9981F, 0.0872F, 0.0611F, 0.0F, 0.0F));
                                          var cube_r25 = bone29.addOrReplaceChild("cube_r25", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1745F, 0.0F, 0.0F));
                                          var bone30 = bone29.addOrReplaceChild("bone30", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9696F, 0.3473F, -0.0436F, 0.0F, 0.0F));
                                             var cube_r26 = bone30.addOrReplaceChild("cube_r26", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3054F, 0.0F, 0.0F));
                                             var bone31 = bone30.addOrReplaceChild("bone31", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -2.8612F, 0.9021F, -0.0436F, 0.0F, 0.0F));
                                                var cube_r27 = bone31.addOrReplaceChild("cube_r27", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.4363F, 0.0F, 0.0F));
                  var D2 = bone21.addOrReplaceChild("D2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, -0.082F, 0.0F, 0.0F, 0.0F));
                     var bone32 = D2.addOrReplaceChild("bone32", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.7578F, -5.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                        var cube_r28 = bone32.addOrReplaceChild("cube_r28", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.0436F, 0.0F, 0.0F));
                        var bone33 = bone32.addOrReplaceChild("bone33", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -2.9971F, 0.1309F, -0.0873F, 0.0F, 0.0F));
                           var cube_r29 = bone33.addOrReplaceChild("cube_r29", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1309F, 0.0F, 0.0F));
                           var bone34 = bone33.addOrReplaceChild("bone34", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -2.9743F, 0.3916F, 0.0F, 0.0F, 0.0F));
                              var cube_r30 = bone34.addOrReplaceChild("cube_r30", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3054F, 0.0F, 0.0F));
                              var bone35 = bone34.addOrReplaceChild("bone35", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0039F, -1.4363F, 0.453F, 0.0F, 0.0F, 0.0F));
                                 var cube_r31 = bone35.addOrReplaceChild("cube_r31", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.48F, 0.0F, 0.0F));
                                 var bone36 = bone35.addOrReplaceChild("bone36", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.3123F, 1.8105F, -0.0873F, 0.0F, 0.0F));
                                    var cube_r32 = bone36.addOrReplaceChild("cube_r32", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.5236F, 0.0F, 0.0F));
                                    var bone37 = bone36.addOrReplaceChild("bone37", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.001F, -1.2321F, -1.866F, -0.0436F, 0.0F, 0.0F));
                                       var cube_r33 = bone37.addOrReplaceChild("cube_r33", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.3054F, 0.0F, 0.0F));
                                       var bone38 = bone37.addOrReplaceChild("bone38", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.75F, -1.9074F, -0.6014F, -0.0436F, 0.0F, 0.0F));
                                          var cube_r34 = bone38.addOrReplaceChild("cube_r34", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.1309F, 0.0F, 0.0F));
                                          var bone39 = bone38.addOrReplaceChild("bone39", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9829F, -0.2611F, 0.1309F, 0.0F, 0.0F));
                                             var cube_r35 = bone39.addOrReplaceChild("cube_r35", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.1309F, 0.0F, 0.0F));
                                             var bone40 = bone39.addOrReplaceChild("bone40", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, -1.9829F, 0.2611F, 0.0F, 0.0F, 0.0F));
                                                var cube_r36 = bone40.addOrReplaceChild("cube_r36", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, -0.3491F, 0.0F, 0.0F));
            var hilt = sword.addOrReplaceChild("hilt", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var hilt_r1 = hilt.addOrReplaceChild("hilt_r1", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(-0.5039F, 6.0F, 2.0F, -0.0873F, 0.0F, 0.0F));
               var shape2 = hilt.addOrReplaceChild("shape2", CubeListBuilder.create().texOffs(0, 0), PartPose.offsetAndRotation(1.0F, -0.01F, -2.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.root.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
