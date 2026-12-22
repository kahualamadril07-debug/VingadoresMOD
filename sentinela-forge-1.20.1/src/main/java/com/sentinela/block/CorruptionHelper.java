package com.sentinela.block;

import com.sentinela.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/** Funcoes para espalhar e limpar a corrupcao da Terra 2. */
public final class CorruptionHelper {
	private CorruptionHelper() {}

	public static boolean canCorrupt(ServerLevel level, BlockPos pos, BlockState state) {
		if (state.isAir() || state.is(ModBlocks.CORRUPTED_BLOCK.get()) || state.is(Blocks.BEDROCK)) {
			return false;
		}
		if (state.hasBlockEntity() || !state.getFluidState().isEmpty()) {
			return false;
		}
		return state.getDestroySpeed(level, pos) >= 0 && state.isCollisionShapeFullBlock(level, pos);
	}

	public static boolean corrupt(ServerLevel level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (!canCorrupt(level, pos, state)) {
			return false;
		}
		level.setBlockAndUpdate(pos, ModBlocks.CORRUPTED_BLOCK.get().defaultBlockState());
		return true;
	}

	/** Corrompe uma esfera de blocos ao redor de um ponto. */
	public static void corruptSphere(ServerLevel level, BlockPos center, int radius) {
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx * dx + dy * dy + dz * dz > radius * radius) {
						continue;
					}
					m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					corrupt(level, m.immutable());
				}
			}
		}
	}

	/** Planta {@code count} focos de corrupcao na superficie, ate {@code radius} blocos do centro. */
	public static void seed(ServerLevel level, BlockPos center, int radius, int count) {
		RandomSource random = level.getRandom();
		for (int i = 0; i < count; i++) {
			int x = center.getX() + random.nextInt(radius * 2 + 1) - radius;
			int z = center.getZ() + random.nextInt(radius * 2 + 1) - radius;
			if (!level.hasChunk(x >> 4, z >> 4)) {
				continue;
			}
			BlockPos top = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).below();
			corruptSphere(level, top, 2);
			level.sendParticles(com.sentinela.registry.ModParticles.FX_SMOKE.get(), x + 0.5, top.getY() + 1.2, z + 0.5, 6, 0.6, 0.4, 0.6, 0.02);
		}
	}

	/** Limpa a corrupcao num raio. Devolve quantos blocos foram purificados. */
	public static int purify(ServerLevel level, BlockPos center, int radius) {
		int count = 0;
		BlockPos.MutableBlockPos m = new BlockPos.MutableBlockPos();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dy = -radius; dy <= radius; dy++) {
				for (int dz = -radius; dz <= radius; dz++) {
					if (dx * dx + dy * dy + dz * dz > radius * radius) {
						continue;
					}
					m.set(center.getX() + dx, center.getY() + dy, center.getZ() + dz);
					if (!level.getBlockState(m).is(ModBlocks.CORRUPTED_BLOCK.get())) {
						continue;
					}
					BlockPos pos = m.immutable();
					BlockState replacement = level.canSeeSky(pos.above())
							? Blocks.GRASS_BLOCK.defaultBlockState()
							: Blocks.STONE.defaultBlockState();
					level.setBlockAndUpdate(pos, replacement);
					if (count % 5 == 0) {
						level.sendParticles(com.sentinela.registry.ModParticles.FX_STREAK.get(), pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5,
								1, 0.2, 0.2, 0.2, 0.03);
					}
					count++;
				}
			}
		}
		return count;
	}
}
