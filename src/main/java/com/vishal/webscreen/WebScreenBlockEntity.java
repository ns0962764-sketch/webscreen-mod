package com.vishal.webscreen;

import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.listener.ClientPlayPacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.Nullable;

public class WebScreenBlockEntity extends BlockEntity {
    private String url = "https://www.google.com";
    private float screenWidth = 3.0f;
    private float screenHeight = 2.0f;

    public WebScreenBlockEntity(BlockPos pos, BlockState state) {
        super(WebScreenMod.WEB_SCREEN_ENTITY, pos, state);
    }

    public String getScreenId() {
        BlockPos p = getPos();
        return p.getX() + "_" + p.getY() + "_" + p.getZ();
    }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; markDirty(); }
    public float getScreenWidth() { return screenWidth; }
    public float getScreenHeight() { return screenHeight; }

    public void setScreenSize(float width, float height) {
        this.screenWidth = Math.max(1.0f, Math.min(16.0f, width));
        this.screenHeight = Math.max(1.0f, Math.min(10.0f, height));
        markDirty();
    }

    @Override
    protected void writeNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.writeNbt(nbt, registryLookup);
        nbt.putString("Url", url);
        nbt.putFloat("ScreenWidth", screenWidth);
        nbt.putFloat("ScreenHeight", screenHeight);
    }

    @Override
    protected void readNbt(NbtCompound nbt, RegistryWrapper.WrapperLookup registryLookup) {
        super.readNbt(nbt, registryLookup);
        if (nbt.contains("Url")) url = nbt.getString("Url");
        if (nbt.contains("ScreenWidth")) screenWidth = nbt.getFloat("ScreenWidth");
        if (nbt.contains("ScreenHeight")) screenHeight = nbt.getFloat("ScreenHeight");
    }

    @Nullable
    @Override
    public Packet<ClientPlayPacketListener> toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    @Override
    public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup registryLookup) {
        return createNbt(registryLookup);
    }
}
