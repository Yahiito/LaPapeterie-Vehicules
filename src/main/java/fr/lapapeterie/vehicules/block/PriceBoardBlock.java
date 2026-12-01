package fr.lapapeterie.vehicules.block;

import fr.lapapeterie.vehicules.service.PumpService;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Totem de prix de la station (2 blocs de large, 5 de haut).
 * Affiche en direct les prix ; accroupi + clic droit (gérant) pour les modifier.
 */
public class PriceBoardBlock extends FacingEntityBlock implements Multiblock.Master {
    public static final int WIDTH = 2;
    public static final int HEIGHT = 5;

    private static final VoxelShape POLE = Block.box(1, 0, 6, 7, 16, 10);
    private static final VoxelShape PANEL = Block.box(0, 0, 6.5, 16, 16, 9.5);

    public PriceBoardBlock(Properties properties) {
        super(properties);
    }

    @Override
    public int structureWidth() {
        return WIDTH;
    }

    @Override
    public int structureHeight() {
        return HEIGHT;
    }

    @Override
    public VoxelShape partShapeNorth(int dx, int dy) {
        if (dy >= 2) {
            return PANEL;
        }
        return dx == 0 ? POLE : Shapes.empty();
    }

    @Override
    @SuppressWarnings("deprecation")
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Multiblock.rotate(POLE, state.getValue(FACING));
    }

    @Override
    @SuppressWarnings("deprecation")
    public RenderShape getRenderShape(BlockState state) {
        // Tout est dessiné par le PriceBoardRenderer
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        return Multiblock.canPlace(context, facing, WIDTH, HEIGHT) ? defaultBlockState().setValue(FACING, facing) : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            Multiblock.placeParts(level, pos, state.getValue(FACING), WIDTH, HEIGHT);
            if (level.getBlockEntity(pos) instanceof PriceBoardBlockEntity totem) {
                totem.refreshDisplay();
                PumpService.refreshStation(level, pos);
            }
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock())) {
            Multiblock.removeParts(level, pos, state.getValue(FACING), WIDTH, HEIGHT);
            super.onRemove(state, level, pos, newState, moving);
            if (!level.isClientSide) {
                PumpService.refreshStation(level, pos);
            }
            return;
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PriceBoardBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof PriceBoardBlockEntity totem) {
            if (totem.canEditPrices(serverPlayer)) {
                PumpService.openTotemConfig(serverPlayer, totem);
            } else {
                serverPlayer.displayClientMessage(Component.literal("Station " + totem.getStationName()
                        + " — gérée par " + totem.getOwnerName()).withStyle(ChatFormatting.YELLOW), true);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
