// Port fiel do original 1.7.10 (Fase 6a) - modelo bipede de heroi em camadas.
package com.fiskmods.heroes.client.model;

import com.fiskmods.heroes.client.render.hero.HeroRenderer;
import com.fiskmods.heroes.common.data.effect.StatEffect;
import com.fiskmods.heroes.common.data.effect.StatusEffect;
import com.fiskmods.heroes.util.SHRenderHelper;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Function;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * NOTAS (1.21.1) vs o original ModelBiped (1.7.10):
 * - nao ha ModelBiped/ModelRenderer: o holder carrega as pecas como ModelPart
 *   bakeadas via LayerDefinition (padrao ModelMannequin do port); a pose
 *   vanilla (setRotationAngles) e o cache do ModelHelper.renderBipedPre sao
 *   do lote hero-render (comentei no metodo render).
 * - os campos field_82906_o/p/q do GL de escala nunca eram atribuidos no
 *   1.7 (sempre 0) — removidos; mirror vira bake-time (CubeListBuilder) e
 *   showModel/isHidden fundem em ModelPart.visible.
 * - o overload de renderParts com AnchorHolder fica adiado para o lote
 *   pack/js/hero (AnchorHolder/HolderAccess/CubeOffset + mapper.Accessor).
 */
public class ModelBipedMultiLayer extends net.minecraft.client.model.HumanoidModel<LivingEntity> {
   // fiel: cor do passe 3 (lights) — lote hero-render usa de verdade
   public static Vec3 colorOverride;
   private final ModelPart[][] layer2;
   // fiel: field_78114_d original (camada 2 da cabeca)
   public ModelPart[] headL2 = new ModelPart[2];
   public ModelPart[] bodyL2 = new ModelPart[2];
   public ModelPart[] rightArmL2 = new ModelPart[2];
   public ModelPart[] leftArmL2 = new ModelPart[2];
   public ModelPart[] rightLegL2 = new ModelPart[2];
   public ModelPart[] leftLegL2 = new ModelPart[2];
   public ModelPart hatLayer;
   public ModelPart head;
   public ModelPart body;
   public ModelPart rightArm;
   public ModelPart leftArm;
   public ModelPart rightLeg;
   public ModelPart leftLeg;
   public HeroRenderer renderer;
   public int armorSlot;
   // fiel: estado de pose que o ModelBiped 1.7 carregava (field_78095_p etc.)
   public float onGround;
   public boolean aimedBow;
   public boolean isChild;
   public boolean isRiding;
   public boolean sneak;
   public int itemLeft;
   public int itemRight;
   // raiz bakeada (ModelBiped.field_78092_r: lista de todas as pecas)
   public final ModelPart root;

   public ModelBipedMultiLayer(ModelPart root) {
      super(root);
      this.root = root;
      this.head = root.getChild("head");
      this.hatLayer = root.getChild("hatLayer");
      this.body = root.getChild("body");
      this.rightArm = root.getChild("rightArm");
      this.leftArm = root.getChild("leftArm");
      this.rightLeg = root.getChild("rightLeg");
      this.leftLeg = root.getChild("leftLeg");

      for (int i = 0; i < 2; i++) {
         this.headL2[i] = root.getChild("headL2_" + i);
         this.bodyL2[i] = root.getChild("bodyL2_" + i);
         this.rightArmL2[i] = root.getChild("rightArmL2_" + i);
         this.leftArmL2[i] = root.getChild("leftArmL2_" + i);
         this.rightLegL2[i] = root.getChild("rightLegL2_" + i);
         this.leftLegL2[i] = root.getChild("leftLegL2_" + i);
      }

      this.layer2 = new ModelPart[][]{
         this.headL2, this.bodyL2, this.rightArmL2, this.leftArmL2, this.rightLegL2, this.leftLegL2
      };
   }

   // equivalente (Fase 6q, refeito na 6r): embrulha as partes do modelo do jogador vanilla (PlayerModel)
   // p/ os renderers de equipment/itens - instancia compartilhada sobre raiz vazia bakeada uma vez
   // (o ctor exige todos os filhos; as partes reais sao atribuidas em wrap)
   private static ModelBipedMultiLayer wrappedInstance;

   private static ModelPart wrapRoot() {
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      String[] names = new String[]{
         "head", "hatLayer", "body", "rightArm", "leftArm", "rightLeg", "leftLeg",
         "headL2_0", "headL2_1", "bodyL2_0", "bodyL2_1", "rightArmL2_0", "rightArmL2_1",
         "leftArmL2_0", "leftArmL2_1", "rightLegL2_0", "rightLegL2_1", "leftLegL2_0", "leftLegL2_1"
      };

      for (String name : names) {
         root.addOrReplaceChild(name, CubeListBuilder.create(), PartPose.ZERO);
      }

      return LayerDefinition.create(mesh, 16, 16).bakeRoot();
   }

   public static ModelBipedMultiLayer wrap(ModelPart head, ModelPart hatLayer, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg) {
      if (wrappedInstance == null) {
         wrappedInstance = new ModelBipedMultiLayer(wrapRoot());
      }

      ModelBipedMultiLayer m = wrappedInstance;
      m.head = head;
      m.hatLayer = hatLayer;
      m.body = body;
      m.rightArm = rightArm;
      m.leftArm = leftArm;
      m.rightLeg = rightLeg;
      m.leftLeg = leftLeg;
      return m;
   }

   // fiel: construcao do ctor original (offsets de textura/escalas literais)
   public static LayerDefinition createBodyLayer() {
      float scale = 0.05F;
      float scaleL2 = scale + 0.5F;
      float scaleL3 = scale / 2.0F + 0.5F;
      MeshDefinition mesh = new MeshDefinition();
      PartDefinition root = mesh.getRoot();
      root.addOrReplaceChild("hatLayer", CubeListBuilder.create().texOffs(32, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, new CubeDeformation(scale / 2.0F)), PartPose.ZERO);
      root.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, new CubeDeformation(scale)), PartPose.ZERO);
      root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(16, 16).addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, new CubeDeformation(scale)), PartPose.ZERO);
      root.addOrReplaceChild(
         "rightArm",
         CubeListBuilder.create().texOffs(40, 16).addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(scale / 2.0F)),
         PartPose.offsetAndRotation(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.1F)
      );
      root.addOrReplaceChild(
         "leftArm",
         CubeListBuilder.create().texOffs(32, 48).addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(scale / 2.0F)),
         PartPose.offsetAndRotation(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, -0.1F)
      );
      root.addOrReplaceChild(
         "rightLeg",
         CubeListBuilder.create().texOffs(0, 16).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, new CubeDeformation(scale)),
         PartPose.offsetAndRotation(-1.9F, 12.0F, 0.1F, 0.0F, 0.0F, 0.0F)
      );
      root.addOrReplaceChild(
         "leftLeg",
         CubeListBuilder.create().texOffs(16, 48).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, new CubeDeformation(scale)),
         PartPose.offsetAndRotation(1.9F, 12.0F, 0.1F, 0.0F, 0.0F, 0.0F)
      );
      int[][] textureX = new int[][]{{32, 16, 40, 48, 0, 0}, {0, 16, 40, 32, 0, 16}};
      int[][] textureY = new int[][]{{0, 32, 32, 48, 32, 48}, {0, 16, 16, 48, 16, 48}};

      for (int i = 0; i < 2; i++) {
         root.addOrReplaceChild(
            "headL2_" + i,
            CubeListBuilder.create().texOffs(textureX[i][0], textureY[i][0]).addBox(-4.0F, -8.0F, -4.0F, 8, 8, 8, new CubeDeformation(scaleL2)),
            PartPose.ZERO
         );
         root.addOrReplaceChild(
            "bodyL2_" + i,
            CubeListBuilder.create().texOffs(textureX[i][1], textureY[i][1]).addBox(-4.0F, 0.0F, -2.0F, 8, 12, 4, new CubeDeformation(scaleL2)),
            PartPose.ZERO
         );
         root.addOrReplaceChild(
            "rightArmL2_" + i,
            CubeListBuilder.create().texOffs(textureX[i][2], textureY[i][2]).addBox(-3.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(scaleL3)),
            PartPose.ZERO
         );
         root.addOrReplaceChild(
            "leftArmL2_" + i,
            CubeListBuilder.create().texOffs(textureX[i][3], textureY[i][3]).addBox(-1.0F, -2.0F, -2.0F, 4, 12, 4, new CubeDeformation(scaleL3)),
            PartPose.ZERO
         );
         root.addOrReplaceChild(
            "rightLegL2_" + i,
            CubeListBuilder.create().texOffs(textureX[i][4], textureY[i][4]).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, new CubeDeformation(scaleL2)),
            PartPose.ZERO
         );
         root.addOrReplaceChild(
            "leftLegL2_" + i,
            CubeListBuilder.create().texOffs(textureX[i][5], textureY[i][5]).addBox(-2.0F, 0.0F, -2.0F, 4, 12, 4, new CubeDeformation(scaleL2)),
            PartPose.ZERO
         );
      }

      return LayerDefinition.create(mesh, 64, 64);
   }

   // fiel: func_78088_a do original (renderModel) — passes 0/1/3
   public void render(
      Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch, float scale,
      PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color
   ) {
      // NOTA (lote hero-render): a pose vanilla (func_78087_a) aplicada aqui
      // no 1.7 vem do HumanoidModel do jogador no 1.21.1 (setupAnim do MC) —
      // o gancho que copia essa pose para este holder entra nesse lote.
      // O cache p/ props (renderBipedPre) e fiel desde a fase 6b:
      ModelHelper.renderBipedPre(this, entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale);
      this.sync();
      int pass = HeroRenderer.Pass.detectPass();
      if (pass == 0) {
         SHRenderHelper.setupRenderHero(false);
      } else if (pass == 3 && colorOverride != null) {
         SHRenderHelper.setGlColor(colorOverride);
      }

      if (this.renderer.preRenderBody(entity, pass, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale)) {
         this.renderBody(entity, pass, scale, pose, consumer, packedLight, packedOverlay, color);
         this.renderer.postRenderBody(entity, pass, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, pose, consumer, packedLight, packedOverlay, color);
      }

      if (pass == 0) {
         SHRenderHelper.setupRenderHero(true);
         if (this.renderer.preRenderBody(entity, 1, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale)) {
            ResourceLocation lights = this.renderer.getLightsTexture(entity, this.armorSlot);
            if (lights != null) {
               // NOTA (1.21.1): no 1.7 religava a textura de luzes e
               // re-renderizava o corpo no passe 1. Aqui o consumer ja foi
               // aberto com o RenderType do passe BASE pelo hook externo;
               // o passe 1 dispara os efeitos (postRenderBody abaixo) — o
               // RenderType proprio de luzes entra com o hook de render.
            }

            this.renderer.postRenderBody(entity, 1, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch, scale, pose, consumer, packedLight, packedOverlay, color);
         }

         SHRenderHelper.finishRenderHero(true);
      }
   }

   public void renderBody(Entity entity, int pass, float scale, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      boolean flag = pass == 2;
      this.renderParts(entity, anim -> {
         this.renderPart(this.head, scale, anim, pose, consumer, packedLight, packedOverlay, color);
         this.renderPart(this.body, scale, anim, pose, consumer, packedLight, packedOverlay, color);
         this.renderPart(this.rightArm, scale, anim, pose, consumer, packedLight, packedOverlay, color);
         this.renderPart(this.leftArm, scale, anim, pose, consumer, packedLight, packedOverlay, color);
         this.renderPart(this.rightLeg, scale, anim, pose, consumer, packedLight, packedOverlay, color);
         this.renderPart(this.leftLeg, scale, anim, pose, consumer, packedLight, packedOverlay, color);

         for (ModelPart[] models : this.layer2) {
            this.renderPart(models[flag ? 1 : 0], scale, anim, pose, consumer, packedLight, packedOverlay, color);
         }
      });
   }

   public void renderArm(Entity entity, int pass, float scale, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.renderParts(entity, anim -> {
         this.renderPart(this.rightArm, scale, anim, pose, consumer, packedLight, packedOverlay, color);
         this.renderPart(this.rightArmL2[pass == 2 ? 1 : 0], scale, anim, pose, consumer, packedLight, packedOverlay, color);
      });
   }

   // fiel: tremor do envenenamento por tutridium (renderParts do original)
   public void renderParts(Entity entity, Consumer<Float> render) {
      if (entity == null) {
         render.accept(0.0F);
      } else {
         float alpha = -1.0F;
         float anim = 0.0F;
         if (entity instanceof LivingEntity && StatusEffect.has((LivingEntity)entity, StatEffect.TUTRIDIUM_POISON)) {
            Function<Integer, Float> func = i -> new Random(100000 + (entity.tickCount + i) * 1000).nextFloat();
            anim = Math.abs(SHRenderHelper.interpolate(func.apply(1), func.apply(0)) * 2.0F);
            if ((alpha = SHRenderHelper.getAlpha()) > 0.0F) {
               SHRenderHelper.setAlpha(alpha * (1.0F - anim / 2.0F));
            }

            anim /= 10.0F;
         }

         render.accept(anim);
         if (alpha > 0.0F) {
            SHRenderHelper.setAlpha(alpha);
         }
      }
   }

   public void renderParts(Entity entity, ModelPart anchor, float scale, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, Consumer<Float> render) {
      if (anchor.visible) {
         this.renderParts(entity, anim -> this.renderPart(anchor, scale, anim, pose, consumer, packedLight, packedOverlay, color, () -> render.accept(anim)));
      }
   }

   public void renderPart(ModelPart part, float scale, float anim, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color) {
      this.renderPart(part, scale, anim, pose, consumer, packedLight, packedOverlay, color, () -> part.render(pose, consumer, packedLight, packedOverlay, color));
   }

   // fiel: escala sobre o ponto de rotacao da peca (GL imediato -> PoseStack)
   public void renderPart(ModelPart anchor, float scale, float anim, PoseStack pose, VertexConsumer consumer, int packedLight, int packedOverlay, int color, Runnable render) {
      if (anim > 0.0F) {
         anim++;
         pose.pushPose();
         if (anchor != null) {
            pose.translate(anchor.x * scale, anchor.y * scale, anchor.z * scale);
            pose.scale(anim, anim, anim);
            pose.translate(-anchor.x * scale, -anchor.y * scale, -anchor.z * scale);
         } else {
            pose.scale(anim, anim, anim);
         }

         render.run();
         pose.popPose();
      } else {
         render.run();
      }
   }

   // fiel: getArmorStack — indice 1.7 de getEquipmentInSlot (0 held, 1 botas,
   // 2 calca, 3 peitoral, 4 capacete) mapeado no EquipmentSlot atual
   private static final EquipmentSlot[] VANILLA_EQUIPMENT_SLOTS = {
      EquipmentSlot.MAINHAND, EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
   };

   public ItemStack getArmorStack(Entity entity) {
      return entity instanceof LivingEntity ? ((LivingEntity)entity).getItemBySlot(VANILLA_EQUIPMENT_SLOTS[4 - this.armorSlot]) : null;
   }

   public void reset() {
      reset(this);
      this.sync();
   }

   // fiel: reset do original (flags de pose zerados + rotacoes zeradas;
   // o setRotationAngles(0...) vanilla do 1.7 vira zerar as rotacoes aqui)
   public static void reset(ModelBipedMultiLayer model) {
      model.aimedBow = false;
      model.isChild = false;
      model.isRiding = false;
      model.sneak = false;
      model.onGround = 0.0F;
      model.itemLeft = 0;
      model.itemRight = 0;
      setRotateAngle(model.head, 0.0F, 0.0F, 0.0F);
      for (ModelPart part : model.headL2) {
         setRotateAngle(part, 0.0F, 0.0F, 0.0F);
      }

      setRotateAngle(model.body, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.rightArm, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.leftArm, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.rightLeg, 0.0F, 0.0F, 0.0F);
      setRotateAngle(model.leftLeg, 0.0F, 0.0F, 0.0F);
      for (ModelPart[] layer : model.layer2) {
         for (ModelPart part : layer) {
            setRotateAngle(part, 0.0F, 0.0F, 0.0F);
         }
      }
   }

   public void sync() {
      sync(this.head, this.headL2);
      sync(this.body, this.bodyL2);
      sync(this.rightArm, this.rightArmL2);
      sync(this.leftArm, this.leftArmL2);
      sync(this.rightLeg, this.rightLegL2);
      sync(this.leftLeg, this.leftLegL2);
   }

   // fiel: sync do original (rotacoes/ponto/visibilidade pai -> camada 2);
   // mirror e field_82906_o nao existem no ModelPart (bake-time / sempre 0)
   public static void sync(ModelPart parent, ModelPart... children) {
      for (ModelPart child : children) {
         child.xRot = parent.xRot;
         child.yRot = parent.yRot;
         child.zRot = parent.zRot;
         child.x = parent.x;
         child.y = parent.y;
         child.z = parent.z;
         child.visible = parent.visible;
      }
   }

   public static void setRotateAngle(ModelPart part, float x, float y, float z) {
      part.xRot = x;
      part.yRot = y;
      part.zRot = z;
   }
}
