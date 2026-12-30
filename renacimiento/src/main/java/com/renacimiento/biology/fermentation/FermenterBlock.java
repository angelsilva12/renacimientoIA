package com.renacimiento.biology.fermentation;

import com.renacimiento.biology.culture.Environment;
import com.renacimiento.core.RenacimientoConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Tinaja de barro. Se actualiza cada 10 s con un tick programado, como las placas. */
public class FermenterBlock extends Block implements EntityBlock {
    public static final BooleanProperty CLOSED = BooleanProperty.create("tapada");
    public static final EnumProperty<Content> CONTENT = EnumProperty.create("contenido", Content.class);
    private static final VoxelShape SHAPE = Block.box(2, 0, 2, 14, 15, 14);
    private static final int INTERVAL = 200;

    public FermenterBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(CLOSED, false).setValue(CONTENT, Content.VACIA));
    }

    static BlockState stateFor(BlockState state, Brew brew) {
        return state.setValue(CLOSED, brew.closed()).setValue(CONTENT, brew.content());
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CLOSED, CONTENT);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new FermenterBlockEntity(pos, state);
    }

    void schedule(Level level, BlockPos pos) {
        if (!level.isClientSide() && !level.getBlockTicks().hasScheduledTick(pos, this)) {
            level.scheduleTick(pos, this, INTERVAL);
        }
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean moving) {
        if (state.getValue(CONTENT) != Content.VACIA) schedule(level, pos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.getBlockEntity(pos) instanceof FermenterBlockEntity vessel) {
            vessel.refreshBlockState();
            if (vessel.brew().isActive()) schedule(level, pos);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof FermenterBlockEntity vessel)) return;
        Brew before = vessel.brew();
        float rate = RenacimientoConfig.FERMENTATION_RATE.get().floatValue();
        vessel.advance(Environment.at(level, pos).temperature(), INTERVAL / 20f * rate);
        // Burbujas mientras las levaduras trabajan.
        if (before.closed() && vessel.brew().alcohol() > before.alcohol()) {
            level.sendParticles(ParticleTypes.BUBBLE_POP, pos.getX() + 0.5, pos.getY() + 1.05, pos.getZ() + 0.5,
                    6, 0.15, 0.05, 0.15, 0.01);
            level.playSound(null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, SoundSource.BLOCKS, 0.4f, 0.8f);
        }
        if (vessel.brew().isActive()) schedule(level, pos);
    }

    /** Clic con agua, algo dulce, una muestra, un hisopo o un cuenco vacío. */
    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
            Player player, InteractionHand hand, BlockHitResult hit) {
        if (!FermenterActions.handles(stack)) return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof FermenterBlockEntity vessel) {
            FermenterActions.use(vessel, stack, player, hand);
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    /** Mano vacía: mirar; agachado, tapar o destapar. */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty()) return InteractionResult.PASS;
        if (level instanceof ServerLevel server && level.getBlockEntity(pos) instanceof FermenterBlockEntity vessel) {
            if (player.isShiftKeyDown()) {
                boolean close = !vessel.brew().closed();
                vessel.setBrew(vessel.brew().withClosed(close));
                level.playSound(null, pos, close ? SoundEvents.BARREL_CLOSE : SoundEvents.BARREL_OPEN,
                        SoundSource.BLOCKS, 0.7f, 1.2f);
                player.displayClientMessage(Component.translatable(
                        close ? "message.renacimiento.tinaja_tapada" : "message.renacimiento.tinaja_destapada"), true);
            } else {
                BrewReport.status(vessel.brew(), Environment.at(server, pos).temperature())
                        .forEach(line -> player.displayClientMessage(line, false));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
