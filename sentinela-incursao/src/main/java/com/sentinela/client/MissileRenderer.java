package com.sentinela.client;

import com.sentinela.SentinelaMod;
import com.sentinela.entity.MissileEntity;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/**
 * Usa os arquivos geo/entity/missil.geo.json, animations/entity/missil.animation.json e
 * textures/entity/missil.png (+ missil_glowmask.png para o brilho do jato).
 */
public class MissileRenderer extends GeoEntityRenderer<MissileEntity> {
	public MissileRenderer(EntityRendererFactory.Context context) {
		super(context, new DefaultedEntityGeoModel<>(Identifier.of(SentinelaMod.MOD_ID, "missil")));
		this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
	}

	/**
	 * O modelo e centrado na origem (y de -5.5 a 5.5), entao sobe ate o centro da hitbox, e depois
	 * inclina o missil na direcao do voo (a frente do modelo e -Z).
	 * SE o missil aparecer apontando para o lado errado no ceu, troque o sinal do pitch abaixo.
	 */
	@Override
	public void applyRotations(MissileEntity animatable, MatrixStack poseStack, float ageInTicks,
							   float rotationYaw, float partialTick, float nativeScale) {
		poseStack.translate(0.0, animatable.getHeight() * 0.5, 0.0);
		super.applyRotations(animatable, poseStack, ageInTicks, rotationYaw, partialTick, nativeScale);
		float pitch = MathHelper.lerp(partialTick, animatable.prevPitch, animatable.getPitch());
		poseStack.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));
	}
}
