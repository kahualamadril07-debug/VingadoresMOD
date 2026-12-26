package com.fiskmods.heroes.client.model.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Port fiel de ModelGameboii (1.7.10): ModelRenderer vira ModelPart via LayerDefinition (64x32 fiel). */
public class ModelGameboii {
   public final ModelPart buttonPad1;
   public final ModelPart screen;
   public final ModelPart frame1;
   public final ModelPart back;
   public final ModelPart arrowPad1;
   public final ModelPart buttonZ;
   public final ModelPart buttonX;
   public final ModelPart buttonC;
   public final ModelPart buttonV;

   public ModelGameboii(ModelPart root) {
      this.buttonPad1 = root.getChild("buttonPad1");
      this.screen = root.getChild("screen");
      this.frame1 = root.getChild("frame1");
      this.back = root.getChild("back");
      this.arrowPad1 = root.getChild("arrowPad1");
      this.buttonZ = root.getChild("buttonPad1").getChild("buttonPad2").getChild("buttonZ");
      this.buttonX = root.getChild("buttonPad1").getChild("buttonPad3").getChild("buttonX");
      this.buttonC = root.getChild("buttonPad1").getChild("buttonPad4").getChild("buttonC");
      this.buttonV = root.getChild("buttonPad1").getChild("buttonPad5").getChild("buttonV");
   }

   public static LayerDefinition createBodyLayer() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition meshRoot = mesh.getRoot();
      var buttonPad1 = meshRoot.addOrReplaceChild("buttonPad1", CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, -1.0F, -1.02F, 2, 2, 1), PartPose.offsetAndRotation(10.5F, 1.0F, 0.6F, 0.0F, 0.0F, 0.0F));
         var buttonPad4 = buttonPad1.addOrReplaceChild("buttonPad4", CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, -1.48F, 0.0F, 0.0F, 0.0F, 0.0F));
            var buttonC = buttonPad4.addOrReplaceChild("buttonC", CubeListBuilder.create().texOffs(32, 14).addBox(-0.5F, -0.5F, 0.05F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.5F, 0.0F, 0.0F, 0.0F));
         var buttonPad2 = buttonPad1.addOrReplaceChild("buttonPad2", CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 1), PartPose.offsetAndRotation(-1.48F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var buttonZ = buttonPad2.addOrReplaceChild("buttonZ", CubeListBuilder.create().texOffs(33, 12).addBox(-0.5F, -0.5F, 0.05F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.5F, 0.0F, 0.0F, 0.0F));
         var buttonPad3 = buttonPad1.addOrReplaceChild("buttonPad3", CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 1), PartPose.offsetAndRotation(0.0F, 1.48F, 0.0F, 0.0F, 0.0F, 0.0F));
            var buttonX = buttonPad3.addOrReplaceChild("buttonX", CubeListBuilder.create().texOffs(36, 14).addBox(-0.5F, -0.5F, 0.05F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.5F, 0.0F, 0.0F, 0.0F));
         var buttonPad5 = buttonPad1.addOrReplaceChild("buttonPad5", CubeListBuilder.create().texOffs(48, 16).addBox(-1.0F, -1.0F, -1.0F, 2, 2, 1), PartPose.offsetAndRotation(1.48F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var buttonV = buttonPad5.addOrReplaceChild("buttonV", CubeListBuilder.create().texOffs(37, 12).addBox(-0.5F, -0.5F, 0.05F, 1, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, -1.5F, 0.0F, 0.0F, 0.0F));
      var screen = meshRoot.addOrReplaceChild("screen", CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.05F, 16, 12, 1), PartPose.offsetAndRotation(-8.0F, -6.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var frame1 = meshRoot.addOrReplaceChild("frame1", CubeListBuilder.create().texOffs(0, 28).addBox(-8.0F, 0.0F, 0.0F, 16, 1, 3), PartPose.offsetAndRotation(0.0F, 6.0F, -0.3F, 0.0F, 0.0F, 0.0F));
         var right1 = frame1.addOrReplaceChild("right1", CubeListBuilder.create().mirror().texOffs(0, 20).addBox(-5.0F, -8.0F, 0.0F, 5, 8, 3), PartPose.offsetAndRotation(-8.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
            var right8 = right1.addOrReplaceChild("right8", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(0.0F, -7.0F, 0.0F, 1, 7, 3), PartPose.offsetAndRotation(-5.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.7417649F));
               var right10 = right8.addOrReplaceChild("right10", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 7, 1, 3), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, -0.7888888F));
                  var right11 = right10.addOrReplaceChild("right11", CubeListBuilder.create().mirror().texOffs(0, 13).addBox(0.0F, -1.0F, 0.0F, 4, 1, 2), PartPose.offsetAndRotation(0.5F, 0.6F, 0.5F, 0.0F, 0.0F, 0.0F));
               var right9 = right8.addOrReplaceChild("right9", CubeListBuilder.create().texOffs(38, 0).addBox(-1.0F, -6.0F, 0.0F, 1, 6, 2), PartPose.offsetAndRotation(0.6F, -0.5F, 0.5F, 0.0F, 0.0F, 0.0F));
            var right2 = right1.addOrReplaceChild("right2", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(0.0F, 0.0F, 0.01F, 1, 2, 3), PartPose.offsetAndRotation(-5.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 9)));
               var right3 = right2.addOrReplaceChild("right3", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0)));
                  var right4 = right3.addOrReplaceChild("right4", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                     var right5 = right4.addOrReplaceChild("right5", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 6)));
                        var right6 = right5.addOrReplaceChild("right6", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(0.0F, 0.0F, 0.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI * 2.0 / 9.0)));
            var right7 = right1.addOrReplaceChild("right7", CubeListBuilder.create().texOffs(7, 16).addBox(-5.0F, 0.0F, -0.01F, 5, 2, 3), PartPose.offsetAndRotation(0.9F, -0.1F, 0.0F, 0.0F, 0.0F, 0.0F));
            var right12 = right1.addOrReplaceChild("right12", CubeListBuilder.create().mirror().texOffs(0, 16).addBox(-1.0F, -4.0F, 0.0F, 1, 4, 3), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var right13 = right12.addOrReplaceChild("right13", CubeListBuilder.create().mirror().texOffs(1, 16).addBox(-3.0F, -1.0F, 0.0F, 3, 1, 3), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                  var right14 = right13.addOrReplaceChild("right14", CubeListBuilder.create().mirror().texOffs(1, 17).addBox(-2.0F, -1.0F, 0.0F, 2, 1, 3), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                     var right15 = right14.addOrReplaceChild("right15", CubeListBuilder.create().mirror().texOffs(1, 18).addBox(-1.0F, -1.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var left1 = frame1.addOrReplaceChild("left1", CubeListBuilder.create().texOffs(0, 20).addBox(0.0F, -8.0F, 0.0F, 5, 8, 3), PartPose.offsetAndRotation(8.0F, 0.5F, 0.0F, 0.0F, 0.0F, 0.0F));
            var left2 = left1.addOrReplaceChild("left2", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, 0.01F, 1, 2, 3), PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 9)));
               var left3 = left2.addOrReplaceChild("left3", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, 0.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 9.0)));
                  var left4 = left3.addOrReplaceChild("left4", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, 0.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
                     var left5 = left4.addOrReplaceChild("left5", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, 0.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 6)));
                        var left6 = left5.addOrReplaceChild("left6", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, 0.0F, 0.0F, 1, 2, 3), PartPose.offsetAndRotation(0.0F, 2.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 2.0 / 9.0)));
            var left12 = left1.addOrReplaceChild("left12", CubeListBuilder.create().texOffs(0, 16).addBox(0.0F, -4.0F, 0.0F, 1, 4, 3), PartPose.offsetAndRotation(0.0F, -8.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var left13 = left12.addOrReplaceChild("left13", CubeListBuilder.create().texOffs(1, 16).addBox(0.0F, -1.0F, 0.0F, 3, 1, 3), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                  var left14 = left13.addOrReplaceChild("left14", CubeListBuilder.create().texOffs(1, 17).addBox(0.0F, -1.0F, 0.0F, 2, 1, 3), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
                     var left15 = left14.addOrReplaceChild("left15", CubeListBuilder.create().texOffs(1, 18).addBox(0.0F, -1.0F, 0.0F, 1, 1, 3), PartPose.offsetAndRotation(0.0F, -1.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var left7 = left1.addOrReplaceChild("left7", CubeListBuilder.create().mirror().texOffs(7, 16).addBox(0.0F, 0.0F, -0.01F, 5, 2, 3), PartPose.offsetAndRotation(-0.9F, -0.1F, 0.0F, 0.0F, 0.0F, 0.0F));
            var left8 = left1.addOrReplaceChild("left8", CubeListBuilder.create().texOffs(0, 16).addBox(-1.0F, -7.0F, 0.0F, 1, 7, 3), PartPose.offsetAndRotation(5.0F, -8.0F, 0.0F, 0.0F, 0.0F, -0.7417649F));
               var left9 = left8.addOrReplaceChild("left9", CubeListBuilder.create().mirror().texOffs(38, 0).addBox(0.0F, -6.0F, 0.0F, 1, 6, 2), PartPose.offsetAndRotation(-0.6F, -0.5F, 0.5F, 0.0F, 0.0F, 0.0F));
               var left10 = left8.addOrReplaceChild("left10", CubeListBuilder.create().texOffs(0, 16).addBox(-7.0F, 0.0F, 0.0F, 7, 1, 3), PartPose.offsetAndRotation(0.0F, -7.0F, 0.0F, 0.0F, 0.0F, 0.7888888F));
                  var left11 = left10.addOrReplaceChild("left11", CubeListBuilder.create().texOffs(0, 13).addBox(-4.0F, -1.0F, 0.0F, 4, 1, 2), PartPose.offsetAndRotation(-0.5F, 0.6F, 0.5F, 0.0F, 0.0F, 0.0F));
         var frame2 = frame1.addOrReplaceChild("frame2", CubeListBuilder.create().texOffs(0, 16).addBox(-1.5F, -1.0F, -0.01F, 3, 1, 3), PartPose.offsetAndRotation(0.0F, -12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      var back = meshRoot.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 16).addBox(-8.0F, -6.0F, 0.0F, 16, 12, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 1.72F, 0.0F, 0.0F, 0.0F));
         var letterI2 = back.addOrReplaceChild("letterI2", CubeListBuilder.create().texOffs(34, 7).addBox(0.0F, 0.0F, 0.0F, 1, 4, 1), PartPose.offsetAndRotation(-5.3F, -2.0F, 0.2F, 0.0F, 0.0F, 0.0F));
         var letterB1 = back.addOrReplaceChild("letterB1", CubeListBuilder.create().texOffs(34, 0).addBox(-1.0F, 0.0F, 0.0F, 1, 4, 1), PartPose.offsetAndRotation(5.2F, -2.0F, 0.2F, 0.0F, 0.0F, 0.0F));
            var letterB10 = letterB1.addOrReplaceChild("letterB10", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, -0.5F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
            var letterB6 = letterB1.addOrReplaceChild("letterB6", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, -1.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 4.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var letterB7 = letterB6.addOrReplaceChild("letterB7", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, -1.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
                  var letterB8 = letterB7.addOrReplaceChild("letterB8", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, -1.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
                     var letterB9 = letterB8.addOrReplaceChild("letterB9", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, -1.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
            var letterB2 = letterB1.addOrReplaceChild("letterB2", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
               var letterB3 = letterB2.addOrReplaceChild("letterB3", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
                  var letterB4 = letterB3.addOrReplaceChild("letterB4", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
                     var letterB5 = letterB4.addOrReplaceChild("letterB5", CubeListBuilder.create().texOffs(34, 5).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
         var letterI1 = back.addOrReplaceChild("letterI1", CubeListBuilder.create().texOffs(34, 7).addBox(0.0F, 0.0F, 0.0F, 1, 4, 1), PartPose.offsetAndRotation(-3.5F, -2.0F, 0.2F, 0.0F, 0.0F, 0.0F));
         var letterO1 = back.addOrReplaceChild("letterO1", CubeListBuilder.create().texOffs(18, 13).addBox(-1.0F, 0.0F, 0.0F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, -2.2F, 0.2F, 0.0F, 0.0F, 0.0F));
            var letterO6 = letterO1.addOrReplaceChild("letterO6", CubeListBuilder.create().mirror().texOffs(24, 13).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
               var letterO7 = letterO6.addOrReplaceChild("letterO7", CubeListBuilder.create().mirror().texOffs(10, 13).addBox(-3.0F, 0.0F, 0.0F, 3, 1, 1), PartPose.offsetAndRotation(-1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
                  var letterO8 = letterO7.addOrReplaceChild("letterO8", CubeListBuilder.create().mirror().texOffs(24, 13).addBox(-1.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(-3.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
            var letterO2 = letterO1.addOrReplaceChild("letterO2", CubeListBuilder.create().texOffs(24, 13).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
               var letterO3 = letterO2.addOrReplaceChild("letterO3", CubeListBuilder.create().texOffs(10, 13).addBox(0.0F, 0.0F, 0.0F, 3, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
                  var letterO4 = letterO3.addOrReplaceChild("letterO4", CubeListBuilder.create().texOffs(24, 13).addBox(0.0F, 0.0F, 0.0F, 1, 1, 1), PartPose.offsetAndRotation(3.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
                     var letterO5 = letterO4.addOrReplaceChild("letterO5", CubeListBuilder.create().texOffs(18, 13).addBox(0.0F, 0.0F, 0.0F, 2, 1, 1), PartPose.offsetAndRotation(1.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
            var letterO9 = letterO1.addOrReplaceChild("letterO9", CubeListBuilder.create().texOffs(28, 13).addBox(-0.5F, -1.0F, 0.0F, 1, 2, 1), PartPose.offsetAndRotation(0.0F, 2.2F, 0.0F, 0.0F, 0.0F, 0.0F));
      var arrowPad1 = meshRoot.addOrReplaceChild("arrowPad1", CubeListBuilder.create().texOffs(44, 2).addBox(-0.5F, -2.0F, -0.7F, 1, 4, 1), PartPose.offsetAndRotation(-10.5F, 1.0F, -0.1F, 0.0F, 0.0F, 0.0F));
         var arrowPad4 = arrowPad1.addOrReplaceChild("arrowPad4", CubeListBuilder.create().texOffs(38, 8).addBox(-1.0F, -1.3F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI / 4)));
         var arrowPad3 = arrowPad1.addOrReplaceChild("arrowPad3", CubeListBuilder.create().texOffs(38, 8).addBox(-1.0F, -1.3F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI / 4)));
         var arrowPad5 = arrowPad1.addOrReplaceChild("arrowPad5", CubeListBuilder.create().texOffs(38, 8).addBox(-1.0F, -1.3F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (Math.PI * 3.0 / 4.0)));
         var arrowPad2 = arrowPad1.addOrReplaceChild("arrowPad2", CubeListBuilder.create().texOffs(42, 0).addBox(-2.0F, -0.5F, -0.7F, 4, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         var arrowPad6 = arrowPad1.addOrReplaceChild("arrowPad6", CubeListBuilder.create().texOffs(38, 8).addBox(-1.0F, -1.3F, -0.5F, 2, 1, 1), PartPose.offsetAndRotation(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float) (-Math.PI * 3.0 / 4.0)));
      return LayerDefinition.create(mesh, 64, 32);
   }

   public void render(PoseStack poseStack, VertexConsumer consumer, int packedLight, int packedOverlay, int color, boolean animate) {
      if (animate) {
         float max = 0.1F;
         this.arrowPad1.xRot = -max * com.fiskmods.heroes.common.gameboii.GameboiiButtons.vertical();
         this.arrowPad1.yRot = max * com.fiskmods.heroes.common.gameboii.GameboiiButtons.horizontal();
         max = 0.2F;
         this.buttonZ.z = -1.5F + max * com.fiskmods.heroes.common.gameboii.GameboiiButtons.z();
         this.buttonX.z = -1.5F + max * com.fiskmods.heroes.common.gameboii.GameboiiButtons.x();
         this.buttonC.z = -1.5F + max * com.fiskmods.heroes.common.gameboii.GameboiiButtons.c();
         this.buttonV.z = -1.5F + max * com.fiskmods.heroes.common.gameboii.GameboiiButtons.v();
      } else {
         this.arrowPad1.xRot = 0.0F;
         this.arrowPad1.yRot = 0.0F;
         this.arrowPad1.zRot = 0.0F;
         this.buttonZ.z = -1.5F;
         this.buttonX.z = -1.5F;
         this.buttonC.z = -1.5F;
         this.buttonV.z = -1.5F;
      }

      this.buttonPad1.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.screen.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.frame1.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.back.render(poseStack, consumer, packedLight, packedOverlay, color);
      this.arrowPad1.render(poseStack, consumer, packedLight, packedOverlay, color);
   }
}
