package com.sentinela.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Eventos do bus do Forge no cliente: tick de efeitos, HUD e desenho do ceu. */
@Mod.EventBusSubscriber(modid = com.sentinela.SentinelaMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvents {
	private ClientEvents() {}

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase == TickEvent.Phase.END) {
			SentinelaClient.tick(Minecraft.getInstance());
		}
	}

	/** Quanto mais a Terra 2 chega, mais o céu/fumaça do mundo fica LARANJA. */
	@SubscribeEvent
	public static void onComputeFogColor(net.minecraftforge.client.event.ViewportEvent.ComputeFogColor event) {
		// No espaco: nevoa quase preta (ceu estrelado), sem laranja.
		if (net.minecraft.client.Minecraft.getInstance().level != null
				&& net.minecraft.client.Minecraft.getInstance().level.dimension().location().toString().equals("sentinela:espaco")) {
			event.setRed(0.01f);
			event.setGreen(0.01f);
			event.setBlue(0.03f);
			return;
		}
		float t = ClientState.display;
		if (t <= 0.01f) {
			return;
		}
		float k = Math.min(1.0f, t * t * 0.9f);
		event.setRed(event.getRed() + (1.00f - event.getRed()) * k);
		event.setGreen(event.getGreen() + (0.42f - event.getGreen()) * k);
		event.setBlue(event.getBlue() + (0.10f - event.getBlue()) * k);
	}

	@SubscribeEvent
	public static void onRenderGui(RenderGuiEvent.Post event) {
		HudRenderer.render(event.getGuiGraphics(), event.getPartialTick());
	}

	@SubscribeEvent
	public static void onRenderLevelStage(RenderLevelStageEvent event) {
		SkyRenderer.render(event);
		BeamRenderer.render(event);
	}
}
