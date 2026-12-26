package com.fiskmods.heroes.client.model.tile;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelTreadmill (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (128x64 fiel). */
public class ModelTreadmill {
   private final ModelPart track1;
   private final ModelPart track21;
   private final ModelPart track25;
   private final ModelPart track46;
   private final ModelPart base;

   public ModelTreadmill(ModelPart root) {
      this.track1 = root.getChild("base").getChild("track1");
      this.track21 = root.getChild("base").getChild("track1").getChild("track2").getChild("track3").getChild("track4").getChild("track5").getChild("track6").getChild("track6_1").getChild("track7").getChild("track8").getChild("track9").getChild("track10").getChild("track11").getChild("track12").getChild("track13").getChild("track14").getChild("track15").getChild("track16").getChild("track17").getChild("track18").getChild("track19").getChild("track20").getChild("track21");
      this.track25 = root.getChild("base").getChild("track1").getChild("track2").getChild("track3").getChild("track4").getChild("track5").getChild("track6").getChild("track6_1").getChild("track7").getChild("track8").getChild("track9").getChild("track10").getChild("track11").getChild("track12").getChild("track13").getChild("track14").getChild("track15").getChild("track16").getChild("track17").getChild("track18").getChild("track19").getChild("track20").getChild("track21").getChild("track22").getChild("track23").getChild("track24").getChild("track25");
      this.track46 = root.getChild("base").getChild("track1").getChild("track2").getChild("track3").getChild("track4").getChild("track5").getChild("track6").getChild("track6_1").getChild("track7").getChild("track8").getChild("track9").getChild("track10").getChild("track11").getChild("track12").getChild("track13").getChild("track14").getChild("track15").getChild("track16").getChild("track17").getChild("track18").getChild("track19").getChild("track20").getChild("track21").getChild("track22").getChild("track23").getChild("track24").getChild("track25").getChild("track26").getChild("track27").getChild("track28").getChild("track29").getChild("track30").getChild("track31").getChild("track32").getChild("track33").getChild("track34").getChild("track35").getChild("track36").getChild("track37").getChild("track38").getChild("track39").getChild("track40").getChild("track41").getChild("track42").getChild("track43").getChild("track44").getChild("track45").getChild("track46");
      this.base = root.getChild("base");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      var base = root.addOrReplaceChild("base", CubeListBuilder.create().texOffs(29, 0).addBox(-6.0F, -2.0F, -11.5F, 12, 2, 23), PartPose.offsetAndRotation(0.0F, 22.7F, 5.0F, 0.0F, 0.0F, 0.0F));
         var track1 = base.addOrReplaceChild("track1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, -2.25F, 11.0F, 0.0F, 0.0F, 0.0F));
            var track2 = track1.addOrReplaceChild("track2", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
               var track3 = track2.addOrReplaceChild("track3", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                  var track4 = track3.addOrReplaceChild("track4", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                     var track5 = track4.addOrReplaceChild("track5", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                        var track6 = track5.addOrReplaceChild("track6", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                           var track6_1 = track6.addOrReplaceChild("track6_1", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                              var track7 = track6_1.addOrReplaceChild("track7", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                 var track8 = track7.addOrReplaceChild("track8", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                    var track9 = track8.addOrReplaceChild("track9", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                       var track10 = track9.addOrReplaceChild("track10", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                          var track11 = track10.addOrReplaceChild("track11", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                             var track12 = track11.addOrReplaceChild("track12", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                var track13 = track12.addOrReplaceChild("track13", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                   var track14 = track13.addOrReplaceChild("track14", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                      var track15 = track14.addOrReplaceChild("track15", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                         var track16 = track15.addOrReplaceChild("track16", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                            var track17 = track16.addOrReplaceChild("track17", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                               var track18 = track17.addOrReplaceChild("track18", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                  var track19 = track18.addOrReplaceChild("track19", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                     var track20 = track19.addOrReplaceChild("track20", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                        var track21 = track20.addOrReplaceChild("track21", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                           var track22 = track21.addOrReplaceChild("track22", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (Math.PI / 4), 0.0F, 0.0F));
                                                                              var track23 = track22.addOrReplaceChild("track23", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (Math.PI / 4), 0.0F, 0.0F));
                                                                                 var track24 = track23.addOrReplaceChild("track24", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (Math.PI / 4), 0.0F, 0.0F));
                                                                                    var track25 = track24.addOrReplaceChild("track25", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (Math.PI / 4), 0.0F, 0.0F));
                                                                                       var track26 = track25.addOrReplaceChild("track26", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                          var track27 = track26.addOrReplaceChild("track27", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                             var track28 = track27.addOrReplaceChild("track28", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                var track29 = track28.addOrReplaceChild("track29", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                   var track30 = track29.addOrReplaceChild("track30", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                      var track31 = track30.addOrReplaceChild("track31", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                         var track32 = track31.addOrReplaceChild("track32", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                            var track33 = track32.addOrReplaceChild("track33", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                               var track34 = track33.addOrReplaceChild("track34", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                  var track35 = track34.addOrReplaceChild("track35", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                     var track36 = track35.addOrReplaceChild("track36", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                        var track37 = track36.addOrReplaceChild("track37", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                           var track38 = track37.addOrReplaceChild("track38", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                              var track39 = track38.addOrReplaceChild("track39", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                                 var track40 = track39.addOrReplaceChild("track40", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                                    var track41 = track40.addOrReplaceChild("track41", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                                       var track42 = track41.addOrReplaceChild("track42", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                                          var track43 = track42.addOrReplaceChild("track43", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                                             var track44 = track43.addOrReplaceChild("track44", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                                                var track45 = track44.addOrReplaceChild("track45", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                                                   var track46 = track45.addOrReplaceChild("track46", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, 0.0F, 0.0F, 0.0F));
                                                                                                                                                      var track47 = track46.addOrReplaceChild("track47", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (Math.PI / 4), 0.0F, 0.0F));
                                                                                                                                                         var track48 = track47.addOrReplaceChild("track48", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (Math.PI / 4), 0.0F, 0.0F));
                                                                                                                                                            var track49 = track48.addOrReplaceChild("track49", CubeListBuilder.create().texOffs(0, 0).addBox(-6.0F, -0.5F, -1.0F, 12, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.0F, (float) (Math.PI / 4), 0.0F, 0.0F));
         var baseL = base.addOrReplaceChild("baseL", CubeListBuilder.create().mirror().texOffs(0, 28).addBox(0.1F, -1.5F, -12.0F, 1, 3, 24), PartPose.offsetAndRotation(6.0F, -0.7F, 0.0F, 0.0F, 0.0F, 0.0F));
            var lowerFrameL = baseL.addOrReplaceChild("lowerFrameL", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -15.0F, 2, 1, 25), PartPose.offsetAndRotation(1.0F, 2.0F, 2.5F, 0.0F, 0.0F, 0.0F));
               var wheelL3 = lowerFrameL.addOrReplaceChild("wheelL3", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(-0.3F, -2.1F, -4.25F, 0.0F, 0.0F, 0.0F));
               var frontFrameL = lowerFrameL.addOrReplaceChild("frontFrameL", CubeListBuilder.create().texOffs(6, 2).addBox(-1.0F, -2.6F, -1.0F, 2, 3, 1), PartPose.offsetAndRotation(0.0F, -1.0F, -14.5F, 0.0F, 0.0F, 0.0F));
                  var upperFrameL = frontFrameL.addOrReplaceChild("upperFrameL", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -15.0F, 2, 1, 25), PartPose.offsetAndRotation(0.0F, -2.2F, 14.5F, 0.0F, 0.0F, 0.0F));
               var wheelL6 = lowerFrameL.addOrReplaceChild("wheelL6", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(-0.3F, -2.1F, 7.0F, 0.0F, 0.0F, 0.0F));
               var wheelL4 = lowerFrameL.addOrReplaceChild("wheelL4", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(-0.3F, -2.1F, -0.5F, 0.0F, 0.0F, 0.0F));
               var wheelL5 = lowerFrameL.addOrReplaceChild("wheelL5", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(-0.3F, -2.1F, 3.25F, 0.0F, 0.0F, 0.0F));
               var wheelL2 = lowerFrameL.addOrReplaceChild("wheelL2", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(-0.3F, -2.1F, -8.25F, 0.0F, 0.0F, 0.0F));
               var wheelL1 = lowerFrameL.addOrReplaceChild("wheelL1", CubeListBuilder.create().mirror().texOffs(0, 2).addBox(0.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(-0.3F, -2.1F, -12.0F, 0.0F, 0.0F, 0.0F));
               var backFrameL = lowerFrameL.addOrReplaceChild("backFrameL", CubeListBuilder.create().texOffs(6, 2).addBox(-1.0F, -2.6F, 0.0F, 2, 3, 1), PartPose.offsetAndRotation(0.0F, -1.0F, 9.5F, 0.0F, 0.0F, 0.0F));
         var baseR = base.addOrReplaceChild("baseR", CubeListBuilder.create().texOffs(0, 28).addBox(-1.1F, -1.5F, -12.0F, 1, 3, 24), PartPose.offsetAndRotation(-6.0F, -0.7F, 0.0F, 0.0F, 0.0F, 0.0F));
            var lowerFrameR = baseR.addOrReplaceChild("lowerFrameR", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -15.0F, 2, 1, 25), PartPose.offsetAndRotation(-1.0F, 2.0F, 2.5F, 0.0F, 0.0F, 0.0F));
               var wheelR2 = lowerFrameR.addOrReplaceChild("wheelR2", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(0.3F, -2.1F, -8.25F, 0.0F, 0.0F, 0.0F));
               var wheelR6 = lowerFrameR.addOrReplaceChild("wheelR6", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(0.3F, -2.1F, 7.0F, 0.0F, 0.0F, 0.0F));
               var backFrameR = lowerFrameR.addOrReplaceChild("backFrameR", CubeListBuilder.create().texOffs(6, 2).addBox(-1.0F, -2.6F, 0.0F, 2, 3, 1), PartPose.offsetAndRotation(0.0F, -1.0F, 9.5F, 0.0F, 0.0F, 0.0F));
               var wheelR1 = lowerFrameR.addOrReplaceChild("wheelR1", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(0.3F, -2.1F, -12.0F, 0.0F, 0.0F, 0.0F));
               var wheelR5 = lowerFrameR.addOrReplaceChild("wheelR5", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(0.3F, -2.1F, 3.25F, 0.0F, 0.0F, 0.0F));
               var wheelR4 = lowerFrameR.addOrReplaceChild("wheelR4", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(0.3F, -2.1F, -0.5F, 0.0F, 0.0F, 0.0F));
               var wheelR3 = lowerFrameR.addOrReplaceChild("wheelR3", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -1.0F, 1, 2, 2), PartPose.offsetAndRotation(0.3F, -2.1F, -4.25F, 0.0F, 0.0F, 0.0F));
               var frontFrameR = lowerFrameR.addOrReplaceChild("frontFrameR", CubeListBuilder.create().texOffs(6, 2).addBox(-1.0F, -2.6F, -1.0F, 2, 3, 1), PartPose.offsetAndRotation(0.0F, -1.0F, -14.5F, 0.0F, 0.0F, 0.0F));
                  var upperFrameR = frontFrameR.addOrReplaceChild("upperFrameR", CubeListBuilder.create().texOffs(0, 2).addBox(-1.0F, -1.0F, -15.0F, 2, 1, 25), PartPose.offsetAndRotation(0.0F, -2.2F, 14.5F, 0.0F, 0.0F, 0.0F));
                     var bar2 = upperFrameR.addOrReplaceChild("bar2", CubeListBuilder.create().texOffs(0, 6).addBox(-0.5F, -8.0F, 0.0F, 1, 8, 1), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                     var bar1 = upperFrameR.addOrReplaceChild("bar1", CubeListBuilder.create().texOffs(0, 6).addBox(-0.5F, -8.0F, -1.0F, 1, 8, 1), PartPose.offsetAndRotation(0.0F, -1.0F, -5.0F, 0.0F, 0.0F, 0.0F));
                        var controlPanel = bar1.addOrReplaceChild("controlPanel", CubeListBuilder.create().texOffs(4, 2).addBox(0.0F, -3.5F, -4.0F, 1, 5, 8), PartPose.offsetAndRotation(0.0F, -7.0F, 2.5F, 0.0F, 0.0F, -0.43633232F));
                           var controlPanelConnectorR = controlPanel.addOrReplaceChild("controlPanelConnectorR", CubeListBuilder.create().texOffs(4, 6).addBox(-0.5F, 0.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, -1.0F, -3.5F, (float) (-Math.PI / 2), 0.08726646F, 0.0F));
                              var controlPanelR = controlPanelConnectorR.addOrReplaceChild("controlPanelR", CubeListBuilder.create().texOffs(0, 15).addBox(0.0F, -2.0F, -2.0F, 1, 4, 4), PartPose.offsetAndRotation(0.0F, 3.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
                           var controlPanelConnectorL = controlPanel.addOrReplaceChild("controlPanelConnectorL", CubeListBuilder.create().texOffs(4, 6).addBox(-0.5F, -3.0F, -0.5F, 1, 3, 1), PartPose.offsetAndRotation(0.0F, -1.0F, 3.5F, (float) (-Math.PI / 2), -0.08726646F, 0.0F));
                              var controlPanelL = controlPanelConnectorL.addOrReplaceChild("controlPanelL", CubeListBuilder.create().texOffs(10, 15).addBox(0.0F, -2.0F, -2.0F, 1, 4, 4), PartPose.offsetAndRotation(0.0F, -3.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
      return LayerDefinition.create(mesh, 128, 64);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, com.fiskmods.heroes.common.tileentity.TileEntityTreadmill tileentity) {
      this.setRotationAngles(tileentity);
      this.base.render(poseStack, consumer, packedLight, packedOverlay, color);
   }

   // fiel: setRotationAngles do original (velocidade da esteira pelo jogador)
   private void setRotationAngles(com.fiskmods.heroes.common.tileentity.TileEntityTreadmill tileentity) {
      net.minecraft.world.level.Level world = tileentity.getLevel();
      int id = tileentity.playerId;
      float speed = 0.0F;
      if (world != null && world.getEntity(id) instanceof net.minecraft.world.entity.player.Player player) {
         speed = getLimbSwing(com.fiskmods.heroes.common.data.var.Vars.TREADMILL_LIMB_PROGRESS.interpolate(player) / 2.0F, player);
      }

      float f = speed % 1.0F;
      float f1 = (float) (Math.PI / 4) * f;
      this.track1.setPos(0.0F, -2.25F, 11.0F);
      this.track21.setPos(0.0F, 0.0F, -1.0F);
      this.track21.xRot = 0.0F;
      this.track21.yRot = 0.0F;
      this.track21.zRot = 0.0F;
      this.track25.setPos(0.0F, 0.0F, -1.0F);
      this.track25.xRot = (float) (Math.PI / 4);
      this.track25.yRot = 0.0F;
      this.track25.zRot = 0.0F;
      this.track46.setPos(0.0F, 0.0F, -1.0F);
      this.track46.xRot = 0.0F;
      this.track46.yRot = 0.0F;
      this.track46.zRot = 0.0F;
      this.track1.z -= f;
      this.track21.xRot += f1;
      this.track25.xRot -= f1;
      this.track46.xRot += f1;
   }

   // fiel: ModelHelper.getLimbSwing (lote client/model completa o ModelHelper)
   private static float getLimbSwing(float limbSwing, net.minecraft.world.entity.LivingEntity entity) {
      if (entity instanceof net.minecraft.world.entity.player.Player player) {
         if (com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper.hasSuperSpeed(player)
            && (com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper.isOnTreadmill(player) || com.fiskmods.heroes.common.data.var.Vars.SPEEDING.get(player))) {
            float f = Math.max(com.fiskmods.heroes.common.hero.speedster.SpeedsterHelper.getPlayerTopSpeed(player) / 40.0F, 1.0F);
            limbSwing *= Math.min(f, 5.0F);
         }
      }

      if (com.fiskmods.heroes.common.data.var.Vars.TENTACLE_LIFT.get(entity)) {
         limbSwing *= 0.35F;
      }

      return limbSwing;
   }
}
