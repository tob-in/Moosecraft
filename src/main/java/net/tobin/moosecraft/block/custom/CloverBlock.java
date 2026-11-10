package net.tobin.moosecraft.block.custom;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

import java.util.ArrayList;
import java.util.List;

public class CloverBlock extends PlantBlock implements Fertilizable {

    public CloverBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected MapCodec<? extends PlantBlock> getCodec() {
        return null;
    }

    @Override
    public VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return Block.createCuboidShape(0, 0, 0, 16, 2, 16);
    }

    // clover can always be fertilized and grown because it can drop itself as an item
    // if there are no valid positions
    @Override
    public boolean isFertilizable(WorldView world, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean canGrow(World world, Random random, BlockPos pos, BlockState state) {
        return true;
    }

    /**
     * Grows block to a new adjacent position if possible, otherwise drops itself as an item.
     *
     * Can grow to any adjacent air block with dirt below.
     * Plus or minus one block vertically.
     * If no valid positions are found, the block will drop itself as an item.
     */
    @Override
    public void grow(ServerWorld world, Random random, BlockPos pos, BlockState state) {
        List<BlockPos> validPositions = new ArrayList<>();

        for (Direction direction : Direction.Type.HORIZONTAL) {
            for (int y = -1; y <= 1; y++) {
                BlockPos targetPos = pos.offset(direction).up(y);

                if (world.getBlockState(targetPos).isAir()
                        && world.getBlockState(targetPos.down()).isIn(BlockTags.DIRT)) {
                    validPositions.add(targetPos);
                }
            }
        }

        if (!validPositions.isEmpty()) {
            BlockPos targetPos = validPositions.get(random.nextInt(validPositions.size()));
            world.setBlockState(targetPos, this.getDefaultState());
        } else {
            dropStack(world, pos, new ItemStack(this));
        }
    }
}