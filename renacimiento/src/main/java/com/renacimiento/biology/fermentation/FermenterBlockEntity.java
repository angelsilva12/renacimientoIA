package com.renacimiento.biology.fermentation;

import com.renacimiento.biology.BiologyContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class FermenterBlockEntity extends BlockEntity {
    private Brew brew = Brew.EMPTY;

    public FermenterBlockEntity(BlockPos pos, BlockState state) {
        super(BiologyContent.FERMENTER_ENTITY.get(), pos, state);
    }

    public Brew brew() {
        return brew;
    }

    public void setBrew(Brew value) {
        brew = value;
        setChanged();
        refreshBlockState();
        if (level != null && brew.isActive() && getBlockState().getBlock() instanceof FermenterBlock block) {
            block.schedule(level, worldPosition);
        }
    }

    public void advance(int temperature, float seconds) {
        Brew next = FermentationRules.advance(brew, temperature, seconds);
        if (!next.equals(brew)) setBrew(next);
    }

    /** El aspecto del bloque se deriva de los datos. */
    public void refreshBlockState() {
        if (level == null || level.isClientSide()) return;
        BlockState state = getBlockState();
        BlockState updated = FermenterBlock.stateFor(state, brew);
        if (updated != state) level.setBlock(worldPosition, updated, 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        Brew.CODEC.encodeStart(NbtOps.INSTANCE, brew).ifSuccess(nbt -> tag.put("fermento", nbt));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("fermento")) {
            Brew.CODEC.parse(NbtOps.INSTANCE, tag.get("fermento")).ifSuccess(value -> brew = value);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        Brew stored = input.get(BiologyContent.BREW.get());
        if (stored != null) brew = stored;
    }

    /** Tapada se puede llevar con lo de dentro; destapada se derrama al romperla. */
    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (brew.closed() && brew.water() > 0) builder.set(BiologyContent.BREW.get(), brew);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("fermento");
    }
}
