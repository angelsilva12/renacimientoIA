package com.renacimiento.biology.culture;

import com.renacimiento.biology.BiologyContent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class PlateBlockEntity extends BlockEntity {
    private CultureData culture = CultureData.FRESH;

    public PlateBlockEntity(BlockPos pos, BlockState state) {
        super(BiologyContent.PLATE_ENTITY.get(), pos, state);
    }

    public CultureData culture() {
        return culture;
    }

    public void setCulture(CultureData value) {
        culture = value;
        setChanged();
        refreshBlockState();
    }

    public void advance(Environment env, float seconds) {
        setCulture(CultureRules.advance(culture, env, seconds));
    }

    /** El aspecto del bloque se deriva de los datos; el cliente no necesita nada más. */
    public void refreshBlockState() {
        if (level == null || level.isClientSide()) return;
        BlockState state = getBlockState();
        BlockState updated = PlateBlock.stateFor(state, culture);
        if (updated != state) level.setBlock(worldPosition, updated, 3);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CultureData.CODEC.encodeStart(NbtOps.INSTANCE, culture).ifSuccess(nbt -> tag.put("cultivo", nbt));
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("cultivo")) {
            CultureData.CODEC.parse(NbtOps.INSTANCE, tag.get("cultivo")).ifSuccess(value -> culture = value);
        }
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput input) {
        super.applyImplicitComponents(input);
        CultureData stored = input.get(BiologyContent.CULTURE.get());
        if (stored != null) culture = stored;
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (!culture.isFresh()) builder.set(BiologyContent.CULTURE.get(), culture);
    }

    @Override
    public void removeComponentsFromTag(CompoundTag tag) {
        tag.remove("cultivo");
    }
}
