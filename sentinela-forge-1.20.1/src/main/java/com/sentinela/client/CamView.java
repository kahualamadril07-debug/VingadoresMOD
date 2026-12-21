package com.sentinela.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Visao da camera para os efeitos de ceu. Funciona de forma independente da matriz
 * do {@link RenderLevelStageEvent}: os vertices sao passados ja em espaco de camera
 * (dot products com os eixos da camera) e a matriz do evento e aplicada por vertice.
 * Assim o resultado fica correto quer a matriz do evento inclua a rotacao da camera
 * (builds novos do Forge) quer so a translacao (builds antigos).
 */
final class CamView {
	/** Matriz do evento (mundo-camara). */
	final Matrix4f mat;
	/** Eixo da direita da tela, no espaco do mundo. */
	final Vector3f right;
	/** Eixo de cima da tela, no espaco do mundo. */
	final Vector3f up;

	CamView(RenderLevelStageEvent event) {
		// getPoseStack() ja foi Matrix4f em alguns builds e PoseStack em outros;
		// despacha por instanceof para compilar (e funcionar) nos dois casos.
		Object raw = event.getPoseStack();
		mat = raw instanceof Matrix4f m ? m : ((PoseStack) raw).last().pose();

		Camera camera = event.getCamera();
		Vector3f left = new Vector3f(camera.getLeftVector());
		up = new Vector3f(camera.getUpVector());
		Vector3f look = left.cross(up, new Vector3f());   // look = left x up
		right = look.cross(up, new Vector3f());           // right = -left
	}

	void vertex(BufferBuilder buf, Vector3f p, float u, float v, float r, float g, float b, float a) {
		// ORDEM IMPORTA: os elementos do formato POSITION_TEX_COLOR sao preenchidos
		// na ordem posicao -> uv -> cor (igual o GuiGraphics do vanilla). Fora de ordem,
		// o endVertex dispara "Not filled all elements of the vertex" e crasha o jogo.
		buf.vertex(mat, p.x, p.y, p.z).uv(u, v).color(r, g, b, Mth.clamp(a, 0.0f, 1.0f)).endVertex();
	}
}
