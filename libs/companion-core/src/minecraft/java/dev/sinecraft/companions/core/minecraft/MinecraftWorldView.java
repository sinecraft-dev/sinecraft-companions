package dev.sinecraft.companions.core.minecraft;

import dev.sinecraft.companions.core.Position;
import dev.sinecraft.companions.core.world.WorldView;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;

import java.util.Objects;

/** {@link WorldView} backed by a Minecraft {@link Level}; safe to call from the server thread. */
public final class MinecraftWorldView implements WorldView {
	private final Level level;

	public MinecraftWorldView(Level level) {
		this.level = Objects.requireNonNull(level, "level");
	}

	public Level level() {
		return level;
	}

	@Override
	public boolean isLoaded(Position position) {
		return level.isLoaded(blockPos(position));
	}

	@Override
	public boolean isPassable(Position position) {
		BlockPos pos = blockPos(position);
		BlockState state = level.getBlockState(pos);
		return state.isAir() || state.getCollisionShape(level, pos, CollisionContext.empty()).isEmpty();
	}

	@Override
	public boolean hasSolidFloor(Position position) {
		BlockPos below = BlockPos.containing(position.x(), position.y() - 0.5, position.z());
		return !level.getBlockState(below).getCollisionShape(level, below, CollisionContext.empty()).isEmpty();
	}

	@Override
	public boolean isHazard(Position position) {
		BlockPos pos = blockPos(position);
		BlockState state = level.getBlockState(pos);
		if (state.getFluidState().is(Fluids.LAVA)) {
			return true;
		}
		if (state.is(BlockTags.FIRE)) {
			return true;
		}
		return state.is(Blocks.MAGMA_BLOCK)
				|| state.is(Blocks.CACTUS)
				|| state.is(Blocks.POWDER_SNOW)
				|| state.is(Blocks.SWEET_BERRY_BUSH)
				|| state.is(Blocks.WITHER_ROSE);
	}

	private static BlockPos blockPos(Position position) {
		return BlockPos.containing(position.x(), position.y(), position.z());
	}
}
