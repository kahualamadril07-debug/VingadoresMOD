package com.sentinela.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sentinela.SentinelaMod;
import com.sentinela.entity.MissileEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Usa os arquivos geo/entity/missil.geo.json, animations/entity/missil.animation.json e
 * textures/entity/missil.png (+ missil_glowmask.png para o brilho do jato).
 */
public class MissileRenderer extends GeoEntityRenderer<MissileEntity> {
	public MissileRenderer(EntityRendererProvider.Context context) {
		super(context, new DefaultedEntityGeoModel<>(SentinelaMod.id("missil")));
		this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
	}

	/**
	 * O modelo e centrado na origem (y de -5.5 a 5.5), entao sobe ate o centro da hitbox, e depois
	 * inclina o missil na direcao do voo (a frente do modelo e -Z).
	 * SE o missil aparecer apontando para o lado errado no ceu, troque o sinal do pitch abaixo.
	 */
	@Override
	public void applyRotations(MissileEntity animatable, PoseStack poseStack, float ageInTicks,
							   float rotationYaw, float partialTick, float nativeScale) {
		poseStack.translate(0.0, animatable.getBbHeight() * 0.5, 0.0);
		super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick, nativeScale);
		float pitch = Mth.lerp(partialTick, animatable.xRotO, animatable.getXRot());
		poseStack.mulPose(Axis.XP.rotationDegrees(pitch));
	}
}
