package fr.lapapeterie.economie.block;

import fr.lapapeterie.economie.item.EtiqueteuseItem;
import fr.lapapeterie.economie.shop.FridgeBlockEntity;
import fr.lapapeterie.economie.shop.ShopService;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import org.jetbrains.annotations.Nullable;

/** Frigo vitré de magasin. */
public class FridgeBlock extends HorizontalDirectionalBlock implements EntityBlock {
    public static final net.minecraft.world.level.block.state.properties.EnumProperty<net.minecraft.world.level.block.state.properties.DoubleBlockHalf> HALF =
            net.minecraft.world.level.block.state.properties.BlockStateProperties.DOUBLE_BLOCK_HALF;

    public FridgeBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        if (pos.getY() >= context.getLevel().getMaxBuildHeight() - 1 || !context.getLevel().getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isLower(state) ? new FridgeBlockEntity(pos, state) : null;
    }

    private static boolean isLower(BlockState state) {
        return state.getValue(HALF) == net.minecraft.world.level.block.state.properties.DoubleBlockHalf.LOWER;
    }

    @Override
    @SuppressWarnings("deprecation")
    public net.minecraft.world.level.block.RenderShape getRenderShape(BlockState state) {
        return isLower(state) ? net.minecraft.world.level.block.RenderShape.MODEL : net.minecraft.world.level.block.RenderShape.INVISIBLE;
    }

    @Override
    @SuppressWarnings("deprecation")
    public BlockState updateShape(BlockState state, Direction dir, BlockState neighbor, net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (dir.getAxis() == Direction.Axis.Y && isLower(state) == (dir == Direction.UP)) {
            return neighbor.is(this) && neighbor.getValue(HALF) != state.getValue(HALF) ? state : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, dir, neighbor, level, pos, neighborPos);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, net.minecraft.world.level.block.state.properties.DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        if (!level.isClientSide && placer instanceof ServerPlayer player && level.getBlockEntity(pos) instanceof FridgeBlockEntity fridge) {
            ShopService.say(player, fridge.caisse() == null ? "Aucune caisse à moins de " + ShopService.LINK_RANGE + " blocs : posez d'abord la caisse."
                    : "Frigo relié à « " + ShopService.displayName(fridge.caisse()) + " ». Les articles au prix connu sont étiquetés en les rangeant.", fridge.caisse() == null);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.getItemInHand(hand).getItem() instanceof EtiqueteuseItem) {
            return InteractionResult.PASS;
        }
        BlockPos lower = isLower(state) ? pos : pos.below();
        if (!level.isClientSide && level.getBlockEntity(lower) instanceof FridgeBlockEntity fridge) {
            fridge.caisse();
            player.openMenu(fridge);
            level.playSound(null, lower, SoundEvents.IRON_DOOR_OPEN, SoundSource.BLOCKS, 0.5F, 1.6F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moved) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof FridgeBlockEntity fridge) {
            Containers.dropContents(level, pos, fridge);
        }
        super.onRemove(state, level, pos, newState, moved);
    }
}
