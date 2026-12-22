package com.sentinela.client;

import com.sentinela.SentinelaMod;
import com.sentinela.registry.ModParticles;
import com.sentinela.template.TemplateHelmetItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;

/**
 * Efeitos de voo do heroi (referencia: mods de heroi tipo MAN OF TOMORROW):
 *  - rastro de particulas douradas atras do heroi enquanto voa;
 *  - onda de particulas + som na DECOLAGEM;
 *  - aterrissagem de heroi com impacto ao tocar o chao.
 * So cliente. Só com capacete herói equipado.
 */
@Mod.EventBusSubscriber(modid = SentinelaMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class FlightTrailFx {
	private FlightTrailFx() {}

	private static boolean wasFlying;

	@SubscribeEvent
	public static void onClientTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer p = mc.player;
		if (p == null || mc.level == null) {
			wasFlying = false;
			return;
		}
		boolean suit = p.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof TemplateHelmetItem;
		boolean flying = p.getAbilities().flying;
		if (!suit) {
			wasFlying = flying;
			return;
		}

		if (flying && p.tickCount % 3 == 0) {
			// rastro dourado atras do heroi
			Vec3 back = p.getDeltaMovement().scale(-0.7);
			mc.level.addParticle(ModParticles.FX_GLOW.get(),
					p.getX() + back.x, p.getY() + 1.05 + back.y, p.getZ() + back.z,
					0.0, 0.0, 0.0);
		}
		if (flying && !wasFlying) {
			// decolagem: anel de particulas + som
			for (int i = 0; i < 14; i++) {
				double a = 2 * Math.PI * i / 14;
				mc.level.addParticle(ModParticles.FX_GLOW.get(),
						p.getX() + Math.cos(a) * 0.85, p.getY() + 0.25, p.getZ() + Math.sin(a) * 0.85,
						Math.cos(a) * 0.13, 0.02, Math.sin(a) * 0.13);
			}
			p.playSound(SoundEvents.FIREWORK_ROCKET_LAUNCH, 0.55f, 1.35f);
		}
		if (!flying && wasFlying && p.onGround()) {
			// aterrissagem de heroi
			for (int i = 0; i < 18; i++) {
				double a = 2 * Math.PI * i / 18;
				mc.level.addParticle(ModParticles.FX_GLOW.get(),
						p.getX() + Math.cos(a) * 1.05, p.getY() + 0.18, p.getZ() + Math.sin(a) * 1.05,
						Math.cos(a) * 0.22, 0.03, Math.sin(a) * 0.22);
			}
			p.playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 0.45f, 0.8f);
		}
		wasFlying = flying;
	}
}
