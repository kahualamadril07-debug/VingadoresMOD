package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelBatarangBvS (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x64 fiel). */
public class ModelBatarangBvS {
   public final ModelPart batarangEdge1;
   public final ModelPart batarang1;

   public ModelBatarangBvS(ModelPart root) {
      this.batarangEdge1 = root.getChild("batarangEdge1");
      this.batarang1 = root.getChild("batarang1");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var batarangEdge1 = meshRoot.addOrReplaceChild("batarangEdge1", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5F, -1.0F, -0.5F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var batarangEdge16 = batarangEdge1.addOrReplaceChild("batarangEdge16", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(-1.0F, -4.0F, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 12)));
            var batarangEdge17 = batarangEdge16.addOrReplaceChild("batarangEdge17", CubeListBuilder.create().mirror().texOffs(4, 0).addBox(0.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(-1.0F, -4.0F, 0.0F, 0.0F, 0.0F, -0.9599311F));
               var batarangEdge18 = batarangEdge17.addOrReplaceChild("batarangEdge18", CubeListBuilder.create().mirror().texOffs(4, 2).addBox(0.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4537856F));
                  var batarangEdge19 = batarangEdge18.addOrReplaceChild("batarangEdge19", CubeListBuilder.create().mirror().texOffs(16, 0).addBox(0.0F, 0.0F, -0.5F, 9, 1, 1), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 12)));
                     var batarangEdge20 = batarangEdge19.addOrReplaceChild("batarangEdge20", CubeListBuilder.create().mirror().texOffs(4, 4).addBox(0.0F, 0.0F, -0.5F, 4, 1, 1), PartPose.offsetAndRotation(9.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.89011794F));
                        var batarangEdge21 = batarangEdge20.addOrReplaceChild("batarangEdge21", CubeListBuilder.create().mirror().texOffs(4, 6).addBox(-3.0F, 0.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5061455F));
                           var batarangEdge22 = batarangEdge21.addOrReplaceChild("batarangEdge22", CubeListBuilder.create().mirror().texOffs(4, 8).addBox(-4.0F, 0.0F, -0.5F, 4, 1, 1), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.27925268F));
                              var batarangEdge23 = batarangEdge22.addOrReplaceChild("batarangEdge23", CubeListBuilder.create().mirror().texOffs(16, 2).addBox(-5.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.33161256F));
                                 var batarangEdge24 = batarangEdge23.addOrReplaceChild("batarangEdge24", CubeListBuilder.create().mirror().texOffs(14, 4).addBox(-5.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2443461F));
                                    var batarangEdge25 = batarangEdge24.addOrReplaceChild("batarangEdge25", CubeListBuilder.create().mirror().texOffs(12, 6).addBox(0.0F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(-5.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.89011794F));
                                       var batarangEdge26 = batarangEdge25.addOrReplaceChild("batarangEdge26", CubeListBuilder.create().mirror().texOffs(4, 10).addBox(-1.0F, 0.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(3.0F, -1.0F, 0.0F, 0.0F, 0.0F, -0.5934119F));
                                          var batarangEdge27 = batarangEdge26.addOrReplaceChild("batarangEdge27", CubeListBuilder.create().mirror().texOffs(0, 7).addBox(-1.0F, 0.0F, -0.5F, 1, 7, 1), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, 0.61086524F));
                                             var batarangEdge28 = batarangEdge27.addOrReplaceChild("batarangEdge28", CubeListBuilder.create().mirror().texOffs(0, 15).addBox(-3.0F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 20)));
                                                var batarangEdge29 = batarangEdge28.addOrReplaceChild("batarangEdge29", CubeListBuilder.create().mirror().texOffs(8, 10).addBox(0.0F, 0.0F, -0.5F, 1, 2, 1), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var batarangEdge2 = batarangEdge1.addOrReplaceChild("batarangEdge2", CubeListBuilder.create().texOffs(0, 2).addBox(0.0F, -4.0F, -0.5F, 1, 4, 1), PartPose.offsetAndRotation(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 12)));
            var batarangEdge3 = batarangEdge2.addOrReplaceChild("batarangEdge3", CubeListBuilder.create().texOffs(4, 0).addBox(-5.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(1.0F, -4.0F, 0.0F, 0.0F, 0.0F, 0.9599311F));
               var batarangEdge4 = batarangEdge3.addOrReplaceChild("batarangEdge4", CubeListBuilder.create().texOffs(4, 2).addBox(-5.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4537856F));
                  var batarangEdge5 = batarangEdge4.addOrReplaceChild("batarangEdge5", CubeListBuilder.create().texOffs(16, 0).addBox(-9.0F, 0.0F, -0.5F, 9, 1, 1), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 12)));
                     var batarangEdge6 = batarangEdge5.addOrReplaceChild("batarangEdge6", CubeListBuilder.create().texOffs(4, 4).addBox(-4.0F, 0.0F, -0.5F, 4, 1, 1), PartPose.offsetAndRotation(-9.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.89011794F));
                        var batarangEdge7 = batarangEdge6.addOrReplaceChild("batarangEdge7", CubeListBuilder.create().texOffs(4, 6).addBox(0.0F, 0.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(-4.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5061455F));
                           var batarangEdge8 = batarangEdge7.addOrReplaceChild("batarangEdge8", CubeListBuilder.create().texOffs(4, 8).addBox(0.0F, 0.0F, -0.5F, 4, 1, 1), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.27925268F));
                              var batarangEdge9 = batarangEdge8.addOrReplaceChild("batarangEdge9", CubeListBuilder.create().texOffs(16, 2).addBox(0.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(4.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.33161256F));
                                 var batarangEdge10 = batarangEdge9.addOrReplaceChild("batarangEdge10", CubeListBuilder.create().texOffs(14, 4).addBox(0.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2443461F));
                                    var batarangEdge11 = batarangEdge10.addOrReplaceChild("batarangEdge11", CubeListBuilder.create().texOffs(12, 6).addBox(-3.0F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(5.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.89011794F));
                                       var batarangEdge12 = batarangEdge11.addOrReplaceChild("batarangEdge12", CubeListBuilder.create().texOffs(4, 10).addBox(0.0F, 0.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(-3.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.5934119F));
                                          var batarangEdge13 = batarangEdge12.addOrReplaceChild("batarangEdge13", CubeListBuilder.create().texOffs(0, 7).addBox(0.0F, 0.0F, -0.5F, 1, 7, 1), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, 0.0F, 0.0F, -0.61086524F));
                                             var batarangEdge14 = batarangEdge13.addOrReplaceChild("batarangEdge14", CubeListBuilder.create().texOffs(0, 15).addBox(0.0F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(0.0F, 7.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 20)));
                                                var batarangEdge15 = batarangEdge14.addOrReplaceChild("batarangEdge15", CubeListBuilder.create().texOffs(8, 10).addBox(-1.0F, 0.0F, -0.5F, 1, 2, 1), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var batarang1 = meshRoot.addOrReplaceChild("batarang1", CubeListBuilder.create().texOffs(0, 25).addBox(-0.5F, -11.0F, -0.5F, 1, 11, 1), PartPose.offsetAndRotation(0.0F, -1.8F, 0.0F, 0.0F, 0.0F, 0.0F));
         var batarang18 = batarang1.addOrReplaceChild("batarang18", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-1.0F, -3.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0.5F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 12)));
            var batarang19 = batarang18.addOrReplaceChild("batarang19", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(0.0F, -2.0F, -0.5F, 5, 3, 1), PartPose.offsetAndRotation(-1.0F, -3.0F, 0.0F, 0.0F, 0.0F, -0.9599311F));
               var batarang20 = batarang19.addOrReplaceChild("batarang20", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(0.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.4537856F));
                  var batarang21 = batarang20.addOrReplaceChild("batarang21", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(0.0F, 0.0F, -0.5F, 10, 1, 1), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 12)));
                     var batarang22 = batarang21.addOrReplaceChild("batarang22", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(0.0F, 0.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(9.1F, 0.0F, 0.0F, 0.0F, 0.0F, 0.89011794F));
                        var batarang23 = batarang22.addOrReplaceChild("batarang23", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-2.0F, 0.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.5061455F));
                           var batarang24 = batarang23.addOrReplaceChild("batarang24", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-3.0F, 0.0F, -0.5F, 3, 2, 1), PartPose.offsetAndRotation(-2.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.27925268F));
                              var batarang25 = batarang24.addOrReplaceChild("batarang25", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-5.0F, 0.0F, -0.5F, 5, 4, 1), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.33161256F));
                                 var batarang33 = batarang25.addOrReplaceChild("batarang33", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(0.0F, -1.0F, -0.5F, 2, 2, 1), PartPose.offsetAndRotation(-0.6F, 2.7F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0)));
                                 var batarang32 = batarang25.addOrReplaceChild("batarang32", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-3.0F, -1.0F, -0.5F, 3, 2, 1), PartPose.offsetAndRotation(-4.6F, 1.7F, 0.0F, 0.0F, 0.0F, 0.0F));
                                 var batarang26 = batarang25.addOrReplaceChild("batarang26", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-4.0F, 0.0F, -0.5F, 4, 1, 1), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.2443461F));
                                    var batarang27 = batarang26.addOrReplaceChild("batarang27", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(0.0F, -1.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(-4.0F, 1.0F, 0.0F, 0.0F, 0.0F, 0.89011794F));
                                       var batarang28 = batarang27.addOrReplaceChild("batarang28", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-1.0F, 0.0F, -0.5F, 5, 4, 1), PartPose.offsetAndRotation(2.5F, -1.0F, 0.0F, 0.0F, 0.0F, -0.5934119F));
                                          var batarang29 = batarang28.addOrReplaceChild("batarang29", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-1.0F, -5.3F, -0.5F, 4, 15, 1), PartPose.offsetAndRotation(0.0F, 3.6F, 0.0F, 0.0F, 0.0F, 0.61086524F));
                                             var batarang30 = batarang29.addOrReplaceChild("batarang30", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(-3.0F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 20)));
                                                var batarang31 = batarang30.addOrReplaceChild("batarang31", CubeListBuilder.create().mirror().texOffs(0, 25).addBox(0.0F, 0.0F, -0.5F, 2, 2, 1), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var batarang2 = batarang1.addOrReplaceChild("batarang2", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, -3.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(-0.5F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 12)));
            var batarang3 = batarang2.addOrReplaceChild("batarang3", CubeListBuilder.create().texOffs(0, 25).addBox(-5.0F, -2.0F, -0.5F, 5, 3, 1), PartPose.offsetAndRotation(1.0F, -3.0F, 0.0F, 0.0F, 0.0F, 0.9599311F));
               var batarang4 = batarang3.addOrReplaceChild("batarang4", CubeListBuilder.create().texOffs(0, 25).addBox(-5.0F, 0.0F, -0.5F, 5, 1, 1), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.4537856F));
                  var batarang5 = batarang4.addOrReplaceChild("batarang5", CubeListBuilder.create().texOffs(0, 25).addBox(-10.0F, 0.0F, -0.5F, 10, 1, 1), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 12)));
                     var batarang6 = batarang5.addOrReplaceChild("batarang6", CubeListBuilder.create().texOffs(0, 25).addBox(-3.0F, 0.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(-9.1F, 0.0F, 0.0F, 0.0F, 0.0F, -0.89011794F));
                        var batarang7 = batarang6.addOrReplaceChild("batarang7", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, 0.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, -0.5061455F));
                           var batarang8 = batarang7.addOrReplaceChild("batarang8", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, 0.0F, -0.5F, 3, 2, 1), PartPose.offsetAndRotation(2.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.27925268F));
                              var batarang9 = batarang8.addOrReplaceChild("batarang9", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, 0.0F, -0.5F, 5, 4, 1), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.33161256F));
                                 var batarang17 = batarang9.addOrReplaceChild("batarang17", CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, -1.0F, -0.5F, 2, 2, 1), PartPose.offsetAndRotation(0.6F, 2.7F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 9.0)));
                                 var batarang10 = batarang9.addOrReplaceChild("batarang10", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, 0.0F, -0.5F, 4, 1, 1), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.2443461F));
                                    var batarang11 = batarang10.addOrReplaceChild("batarang11", CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, -1.0F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(4.0F, 1.0F, 0.0F, 0.0F, 0.0F, -0.89011794F));
                                       var batarang12 = batarang11.addOrReplaceChild("batarang12", CubeListBuilder.create().texOffs(0, 25).addBox(-4.0F, 0.0F, -0.5F, 5, 4, 1), PartPose.offsetAndRotation(-2.5F, -1.0F, 0.0F, 0.0F, 0.0F, 0.5934119F));
                                          var batarang13 = batarang12.addOrReplaceChild("batarang13", CubeListBuilder.create().texOffs(0, 25).addBox(-3.0F, -5.3F, -0.5F, 4, 15, 1), PartPose.offsetAndRotation(0.0F, 3.6F, 0.0F, 0.0F, 0.0F, -0.61086524F));
                                             var batarang14 = batarang13.addOrReplaceChild("batarang14", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, -1.0F, -0.5F, 3, 1, 1), PartPose.offsetAndRotation(0.0F, 7.5F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 20)));
                                                var batarang15 = batarang14.addOrReplaceChild("batarang15", CubeListBuilder.create().texOffs(0, 25).addBox(-2.0F, 0.0F, -0.5F, 2, 2, 1), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                                 var batarang16 = batarang9.addOrReplaceChild("batarang16", CubeListBuilder.create().texOffs(0, 25).addBox(0.0F, -1.0F, -0.5F, 3, 2, 1), PartPose.offsetAndRotation(4.6F, 1.7F, 0.0F, 0.0F, 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 64, 64);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      poseStack.pushPose();
      poseStack.translate(this.batarangEdge1.x / 16.0F, this.batarangEdge1.y / 16.0F, this.batarangEdge1.z / 16.0F);
      poseStack.scale(1.0F, 1.0F, 0.5F);
      poseStack.translate(-this.batarangEdge1.x / 16.0F, -this.batarangEdge1.y / 16.0F, -this.batarangEdge1.z / 16.0F);
      this.batarangEdge1.render(poseStack, consumer, packedLight, packedOverlay, color);
      poseStack.popPose();
      this.batarang1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
