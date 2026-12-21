package com.sentinela.block;

import com.sentinela.incursion.IncursionManager;
import com.sentinela.power.PowerManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;

/**
 * Bloco que vaza da Terra 2. Durante uma incursao ele se espalha para os vizinhos
 * (random tick) e deixa quem pisa nele mais lento. O Modo Sentinela Total purifica.
 */
public class CorruptedBlock extends Block {
	public CorruptedBlock(Settings settings) {
		super(settings);
	}

	@Override
	protected void randomTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
		if (!IncursionManager.isActive()) {
			return;
		}
		CorruptionHelper.corrupt(world, pos.offset(Direction.random(random)));
	}

	@Override
	public void onSteppedOn(World world, BlockPos pos, BlockState state, Entity entity) {
		if (!world.isClient && entity instanceof LivingEntity living) {
			boolean protectedPlayer = living instanceof ServerPlayerEntity sp && PowerManager.isTotal(sp);
			if (!protectedPlayer) {
				living.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 40, 0, false, false, true));
			}
		}
		super.onSteppedOn(world, pos, state, entity);
	}

	@Environment(EnvType.CLIENT)
	@Override
	public void randomDisplayTick(BlockState state, World world, BlockPos pos, Random random) {
		if (random.nextInt(14) != 0 || !world.getBlockState(pos.up()).isAir()) {
			return;
		}
		double x = pos.getX() + random.nextDouble();
		double z = pos.getZ() + random.nextDouble();
		world.addParticle(random.nextBoolean() ? ParticleTypes.ASH : ParticleTypes.SMALL_FLAME,
				x, pos.getY() + 1.05, z, 0.0, 0.03, 0.0);
	}
}
