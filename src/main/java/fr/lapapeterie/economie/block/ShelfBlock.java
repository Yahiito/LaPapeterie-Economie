package fr.lapapeterie.economie.block;

import fr.lapapeterie.economie.shop.ShelfBlockEntity;
import fr.lapapeterie.economie.shop.ShelfService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Étagère de magasin (3 colonnes × 2 niveaux). */
public class ShelfBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private final fr.lapapeterie.economie.shop.ShelfStyle style;

    public ShelfBlock(fr.lapapeterie.economie.shop.ShelfStyle style, Properties properties) {
        super(properties);
        this.style = style;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public fr.lapapeterie.economie.shop.ShelfStyle style() {
        return style;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ShelfBlockEntity(pos, state);
    }

    /** Case visée (0-2 en bas de gauche à droite, 3-5 en haut), ou -1. */
    public static int slotAt(BlockState state, BlockPos pos, Vec3 hit) {
        Direction facing = state.getValue(FACING);
        Direction right = facing.getCounterClockWise();
        double dx = hit.x - (pos.getX() + 0.5);
        double dz = hit.z - (pos.getZ() + 0.5);
        double local = dx * right.getStepX() + dz * right.getStepZ() + 0.5;
        double y = hit.y - pos.getY();
        if (local < 1 / 16.0 || local > 15 / 16.0) {
            return -1;
        }
        int col = Math.min(2, (int) ((local - 1 / 16.0) / (14 / 16.0) * 3));
        fr.lapapeterie.economie.shop.ShelfStyle st = state.getBlock() instanceof ShelfBlock sb ? sb.style : fr.lapapeterie.economie.shop.ShelfStyle.ETAGERE;
        return st.levelAt(y) * 3 + col;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide && placer instanceof ServerPlayer player && level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf) {
            ShelfService.placed(player, shelf);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        int slot = slotAt(state, pos, hit.getLocation());
        if (slot < 0) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer && level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf) {
            ShelfService.use(serverPlayer, shelf, slot);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ShelfBlockEntity shelf) {
            for (int i = 0; i < shelf.style().slots(); i++) {
                ItemStack out;
                while (!(out = shelf.take(i, 64)).isEmpty()) {
                    Containers.dropItemStack(level, pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() + 0.5, out);
                }
            }
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
