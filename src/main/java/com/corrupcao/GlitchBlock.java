package com.corrupcao;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class GlitchBlock extends Block {
	public GlitchBlock(BlockBehaviour.Properties properties) {
		super(properties);
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (random.nextInt(12) != 0) return;
		int vizinhos = 0;
		for (BlockPos p : BlockPos.betweenClosed(pos.offset(-2, -2, -2), pos.offset(2, 2, 2))) {
			if (level.getBlockState(p).getBlock() instanceof GlitchBlock) vizinhos++;
		}
		double raio = Math.min(0.7 + vizinhos * 0.08, 5.0);
		for (int i = 0; i <= vizinhos / 12; i++) {
			level.addParticle(Particulas.sortear(random),
					pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 2 * raio,
					pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 2 * raio,
					pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 2 * raio,
					0, 0, 0);
		}
	}
}
