package com.vishal.webscreen;

import com.mojang.serialization.MapCodec;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRenderType;
import net.minecraft.block.BlockState;
import net.minecraft.block.BlockWithEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.Properties;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class WebScreenBlock extends BlockWithEntity {
    public static final MapCodec<WebScreenBlock> CODEC = createCodec(WebScreenBlock::new);
    public static final DirectionProperty FACING = Properties.HORIZONTAL_FACING;

    public WebScreenBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BlockWithEntity> getCodec() {
        return CODEC;
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Nullable
    @Override
    public BlockState getPlacementState(ItemPlacementContext ctx) {
        return getDefaultState().with(FACING, ctx.getHorizontalPlayerFacing().getOpposite());
    }

    @Override
    public BlockRenderType getRenderType(BlockState state) {
        return BlockRenderType.MODEL;
    }

    @Nullable
    @Override
    public BlockEntity createBlockEntity(BlockPos pos, BlockState state) {
        return new WebScreenBlockEntity(pos, state);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        if (world.isClient) {
            BlockEntity be = world.getBlockEntity(pos);
            if (be instanceof WebScreenBlockEntity screenEntity) {
                boolean holdingRemote = player.getMainHandStack().isOf(WebScreenMod.WEB_REMOTE_ITEM)
                        || player.getOffHandStack().isOf(WebScreenMod.WEB_REMOTE_ITEM);
                if (holdingRemote || player.isSneaking()) {
                    ClientHooks.openConfigScreen(screenEntity);
                } else {
                    // Convert hit point on the screen face into normalized 0..1 click coordinates
                    Direction facing = state.get(FACING);
                    Vec3d local = hit.getPos().subtract(pos.getX(), pos.getY(), pos.getZ());
                    float u = 0.5f;
                    float v = (float) (1.0 - local.y);
                    switch (facing) {
                        case NORTH -> u = (float) (1.0 - local.x);
                        case SOUTH -> u = (float) local.x;
                        case EAST  -> u = (float) (1.0 - local.z);
                        case WEST  -> u = (float) local.z;
                        default -> {}
                    }
                    ClientHooks.sendClick(u, v);
                }
            }
        }
        return ActionResult.SUCCESS;
    }
}
