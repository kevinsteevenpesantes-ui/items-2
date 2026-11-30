package com.bossmod.totem.block;

import com.bossmod.totem.TotemOscuroMod;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.block.Waterloggable;
import net.minecraft.fluid.FluidState;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.tick.ScheduledTickView;

public class NeblinaBlock extends Block implements Waterloggable {
    public static final MapCodec<NeblinaBlock> CODEC = createCodec(NeblinaBlock::new);
    public static final BooleanProperty WATERLOGGED = Properties.WATERLOGGED;
    public static final int FOG_RADIUS = 16;

    @Override
    public MapCodec<NeblinaBlock> getCodec() {
        return CODEC;
    }

    public NeblinaBlock(Settings settings) {
        super(settings);
        this.setDefaultState(this.stateManager.getDefaultState().with(WATERLOGGED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED);
    }

    @Override
    protected BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.INVISIBLE;
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return context.isHolding(TotemOscuroMod.BLOQUE_NEBLINA_ITEM) ? VoxelShapes.fullCube() : VoxelShapes.empty();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VoxelShapes.empty();
    }

    @Override
    protected boolean isTransparent(BlockState state) {
        return true;
    }

    @Override
    protected float getAmbientOcclusionLightLevel(BlockState state, BlockView world, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        FluidState fluidState = ctx.getWorld().getFluidState(ctx.getBlockPos());
        return this.getDefaultState().with(WATERLOGGED, fluidState.getFluid() == Fluids.WATER);
    }

    @Override
    protected BlockState getStateForNeighborUpdate(
            BlockState state,
            WorldView world,
            ScheduledTickView tickView,
            BlockPos pos,
            Direction direction,
            BlockPos neighborPos,
            BlockState neighborState,
            Random random
    ) {
        if (state.get(WATERLOGGED)) {
            tickView.scheduleFluidTick(pos, Fluids.WATER, Fluids.WATER.getTickRate(world));
        }
        return super.getStateForNeighborUpdate(state, world, tickView, pos, direction, neighborPos, neighborState, random);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.get(WATERLOGGED) ? Fluids.WATER.getStill(false) : super.getFluidState(state);
    }

    @Override
    public void onBlockAdded(BlockState state, World world, BlockPos pos, BlockState oldState, boolean notify) {
        super.onBlockAdded(state, world, pos, oldState, notify);
        if (!world.isClient) {
            world.scheduleBlockTick(pos, this, 1);
        }
    }

    @Override
    protected void scheduledTick(BlockState state, ServerWorld world, BlockPos pos, Random random) {
        for (int i = 0; i < 24; i++) {
            double rx = (random.nextDouble() * 2.0 - 1.0) * FOG_RADIUS;
            double ry = (random.nextDouble() * 2.0 - 1.0) * (FOG_RADIUS * 0.6);
            double rz = (random.nextDouble() * 2.0 - 1.0) * FOG_RADIUS;

            if (rx * rx + ry * ry + rz * rz <= FOG_RADIUS * FOG_RADIUS) {
                double px = pos.getX() + 0.5 + rx;
                double py = pos.getY() + 0.5 + ry;
                double pz = pos.getZ() + 0.5 + rz;

                world.spawnParticles(
                        ParticleTypes.CAMPFIRE_COSY_SMOKE,
                        px, py, pz,
                        1,
                        0.4, 0.15, 0.4,
                        0.002
                );
                if (i % 2 == 0) {
                    world.spawnParticles(
                            ParticleTypes.WHITE_ASH,
                            px, py, pz,
                            2,
                            0.8, 0.5, 0.8,
                            0.01
                    );
                }
            }
        }
        world.scheduleBlockTick(pos, this, 4);
    }
}
