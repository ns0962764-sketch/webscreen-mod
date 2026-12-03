package com.vishal.webscreen;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class WebSpeakerBlock extends Block {
    public static final BooleanProperty MUTED = BooleanProperty.of("muted");

    public WebSpeakerBlock(Settings settings) {
        super(settings);
        setDefaultState(getDefaultState().with(MUTED, false));
    }

    @Override
    protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
        builder.add(MUTED);
    }

    @Override
    protected ActionResult onUse(BlockState state, World world, BlockPos pos, PlayerEntity player, BlockHitResult hit) {
        boolean nextMuted = !state.get(MUTED);
        if (!world.isClient) {
            world.setBlockState(pos, state.with(MUTED, nextMuted), Block.NOTIFY_ALL);
        } else {
            player.sendMessage(Text.literal(nextMuted ? "Web Speaker: MUTED" : "Web Speaker: ON"), true);
        }
        return ActionResult.SUCCESS;
    }
}
