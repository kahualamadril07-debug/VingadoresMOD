package com.sentinela.block;

import com.sentinela.incursion.IncursionManager;
import com.sentinela.power.PowerManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Bloco que vaza da Terra 2. Durante uma incursao ele se espalha para os vizinhos
 * (random tick) e deixa quem pisa nele mais lento. O Modo Sentinela Total purifica.
 */
public class CorruptedBlock extends Block {
	public CorruptedBlock(Properties properties) {
		super(properties);
	}

	@Override
	public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
		if (!IncursionManager.isActive()) {
			return;
		}
		CorruptionHelper.corrupt(level, pos.relative(Direction.getRandom(random)));
	}

	@Override
	public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
		if (!level.isClientSide && entity instanceof LivingEntity living) {
			boolean protectedPlayer = living instanceof ServerPlayer sp && PowerManager.isTotal(sp);
			if (!protectedPlayer) {
				living.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, false, false, true));
			}
		}
		super.stepOn(level, pos, state, entity);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(14) != 0 || !level.getBlockState(pos.above()).isAir()) {
			return;
		}
		double x = pos.getX() + random.nextDouble();
		double z = pos.getZ() + random.nextDouble();
		level.addParticle(random.nextBoolean() ? com.sentinela.registry.ModParticles.FX_SMOKE.get() : com.sentinela.registry.ModParticles.FX_GLOW.get(),
				x, pos.getY() + 1.05, z, 0.0, 0.03, 0.0);
	}
}
