package com.renacimiento.biology.culture;

import com.renacimiento.biology.BiologyContent;
import com.renacimiento.biology.sample.Sample;
import com.renacimiento.core.RenacimientoConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Placa colocada. Se actualiza cada 10 s con un tick programado, no en cada tick. */
public class PlateBlock extends Block implements EntityBlock {
    public static final EnumProperty<Stage> STAGE = EnumProperty.create("estado", Stage.class);
    public static final IntegerProperty GROWTH = IntegerProperty.create("crecimiento", 0, 3);
    public static final BooleanProperty MOLDY = BooleanProperty.create("moho");
    private static final VoxelShape SHAPE = Block.box(3, 0, 3, 13, 3, 13);
    private static final int INTERVAL = 200;

    public PlateBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(STAGE, Stage.PREPARADA).setValue(GROWTH, 0).setValue(MOLDY, false));
    }

    static BlockState stateFor(BlockState state, CultureData culture) {
        boolean visible = culture.stage() == Stage.INCUBANDO || culture.stage() == Stage.DESARROLLADA;
        return state.setValue(STAGE, culture.stage())
                .setValue(GROWTH, visible ? CultureRules.overall(culture) : 0)
                .setValue(MOLDY, visible && CultureRules.moldy(culture));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(STAGE, GROWTH, MOLDY);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PlateBlockEntity(pos, state);
    }

    private void schedule(Level level, BlockPos pos) {
        if (!level.isClientSide() && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, INTERVAL);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (state.getValue(STAGE).isActive()) schedule(level, pos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof PlateBlockEntity plate) plate.refreshBlockState();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof PlateBlockEntity plate)) return;
        // El ritmo acelera solo la incubación: el tiempo destapada cuenta en segundos reales.
        float rate = plate.culture().stage() == Stage.INCUBANDO
                ? RenacimientoConfig.INCUBATION_RATE.get().floatValue() : 1;
        plate.advance(Environment.at(level, pos), INTERVAL / 20f * rate);
        if (plate.culture().stage().isActive()) schedule(level, pos);
    }

    /** Clic con una muestra: inocula una placa preparada. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        Sample sample = stack.get(BiologyContent.SAMPLE.get());
        if (sample == null) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof PlateBlockEntity plate) {
            if (plate.culture().stage() == Stage.PREPARADA) {
                plate.setCulture(plate.culture().inoculate(sample));
                stack.consume(1, player);
                player.displayClientMessage(Component.translatable("message.renacimiento.inoculada"), true);
            } else {
                player.displayClientMessage(Component.translatable("message.renacimiento.ya_usada"), true);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Clic con la mano vacía: tapa la placa o, si ya lo está, informa. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof PlateBlockEntity plate) {
            CultureData culture = plate.culture();
            if (culture.stage() == Stage.PREPARADA || culture.stage() == Stage.INOCULADA) {
                plate.setCulture(culture.cover());
                schedule(server, pos);
                player.displayClientMessage(Component.translatable("message.renacimiento.tapada"), true);
            } else {
                CultureReport.status(culture, Environment.at(server, pos))
                        .forEach(line -> player.displayClientMessage(line, false));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
