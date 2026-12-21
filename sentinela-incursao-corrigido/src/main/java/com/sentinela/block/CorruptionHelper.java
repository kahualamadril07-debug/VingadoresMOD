package com.sentinela.block;

import com.sentinela.registry.ModBlocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.Heightmap;

/** Funcoes para espalhar e limpar a corrupcao da Terra 2. */
public final class CorruptionHelper {
	private CorruptionHelper() {}

	public static boolean canCorrupt(ServerWorld world, BlockPos pos, BlockState state) {
		if (state.isAir() || state.isOf(ModBlocks.CORRUPTED_BLOCK) || state.isOf(Blocks.BEDROCK)) {
			return false;
		}
		if (state.hasBlockEntity() || !state.getFluidState().isEmpty()) {
			return false;
		}
		return state.getHardness(world, pos) >= 0 && state.isFullCube(world, pos);
	}

	public static boolean corrupt(ServerWorld world, BlockPos pos) {
		BlockState state = world.getBlockState(pos);
		if (!canCorrupt(world, pos, state)) {
			return false;
		}
		world.setBlockState(pos, ModBlocks.CORRUPTED_BLOCK.getDefaultState());
		return true;
	}

	/** Corrompe uma esfera de blocos ao redor de um ponto. */
	public static void corruptSphere(ServerWorld world, BlockPos center, int radius) {
		BlockPos.Mutable m = new BlockPos.Mutable();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx * dx + dy * dy + dz * dz > radius * radius) {
						continue;
					}
					m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					corrupt(world, m.toImmutable());
				}
			}
		}
	}

	/** Planta {@code count} focos de corrupcao na superficie, ate {@code radius} blocos do centro. */
	public static void seed(ServerWorld world, BlockPos center, int radius, int count) {
		Random random = world.getRandom();
		for (int i = 0; i < count; i++) {
			int x = center.getX() + random.nextBetween(-radius, radius);
			int z = center.getZ() + random.nextBetween(-radius, radius);
			if (!world.isChunkLoaded(x >> 4, z >> 4)) {
				continue;
			}
			BlockPos top = world.getTopPosition(Heightmap.Type.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).down();
			corruptSphere(world, top, 2);
			world.spawnParticles(ParticleTypes.LARGE_SMOKE, x + 0.5, top.getY() + 1.2, z + 0.5, 6, 0.6, 0.4, 0.6, 0.02);
		}
	}

	/** Limpa a corrupcao num raio. Devolve quantos blocos foram purificados. */
	public static int purify(ServerWorld world, BlockPos center, int radius) {
		int count = 0;
		BlockPos.Mutable m = new BlockPos.Mutable();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx * dx + dy * dy + dz * dz > radius * radius) {
						continue;
					}
					m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					if (!world.getBlockState(m).isOf(ModBlocks.CORRUPTED_BLOCK)) {
						continue;
					}
					BlockPos pos = m.toImmutable();
					BlockState replacement = world.isSkyVisible(pos.up())
							? Blocks.GRASS_BLOCK.getDefaultState()
							: Blocks.STONE.getDefaultState();
					world.setBlockState(pos, replacement);
					if (count % 5 == 0) {
						world.spawnParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
								1, 0.2, 0.2, 0.2, 0.03);
					}
					count++;
				}
			}
		}
		return count;
	}
}
