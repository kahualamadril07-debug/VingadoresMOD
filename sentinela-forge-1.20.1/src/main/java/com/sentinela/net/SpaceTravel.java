package com.sentinela.net;

import com.sentinela.SentinelaMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Viagem espacial estilo Cosmic Horizons:
 *  - no Overworld, voar alem de Y=330 te leva ao ESPACO (dimensao sentinela:espaco);
 *  - no Espaco, voar alem de Y=330 te traz de volta ao Overworld (reentrada).
 * Chega com queda lenta nos dois sentidos. Cooldown de 5s.
 */
@Mod.EventBusSubscriber(modid = SentinelaMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SpaceTravel {
	private SpaceTravel() {}

	private static final Map<UUID, Long> COOLDOWN = new HashMap<>();
	private static final ResourceKey<Level> ESPACO =
			ResourceKey.create(Registries.DIMENSION, new ResourceLocation("sentinela", "espaco"));

	@SubscribeEvent
	public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
		if (event.phase != TickEvent.Phase.END) {
			return;
		}
		if (!(event.player instanceof ServerPlayer p)) {
			return;
		}
		if (p.level().isClientSide()) {
			return;
		}
		long now = p.level().getGameTime();
		Long last = COOLDOWN.get(p.getUUID());
		if (last != null && now - last < 100) {
			return;
		}
		boolean inSpace = p.level().dimension().equals(ESPACO);
		if (!inSpace && p.getY() > 330) {
			ServerLevel esp = p.getServer().getLevel(ESPACO);
			if (esp != null) {
				p.teleportTo(esp, 0.5, 120, 0.5, p.getYRot(), p.getXRot());
				p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300, 0, false, true));
				p.displayClientMessage(Component.translatable("msg.sentinela.espaco_ida"), true);
				p.playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 0.6f);
				COOLDOWN.put(p.getUUID(), now);
			}
		} else if (inSpace && p.getY() > 330) {
			ServerLevel over = p.getServer().overworld();
			p.teleportTo(over, 0.5, 300, 0.5, p.getYRot(), p.getXRot());
			p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300, 0, false, true));
			p.displayClientMessage(Component.translatable("msg.sentinela.espaco_volta"), true);
			p.playNotifySound(SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0f, 1.2f);
			COOLDOWN.put(p.getUUID(), now);
		}
	}

	@SubscribeEvent
	public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
		COOLDOWN.remove(event.getEntity().getUUID());
	}
}
