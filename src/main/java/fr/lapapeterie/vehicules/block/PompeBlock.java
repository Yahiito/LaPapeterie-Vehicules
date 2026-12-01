package fr.lapapeterie.vehicules.block;

import fr.lapapeterie.vehicules.service.PumpService;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * Pompe à essence payante. Clic droit : faire le plein.
 * Accroupi + clic droit (gérant ou opérateur) : régler les prix.
 */
public class PompeBlock extends FacingEntityBlock {
    public PompeBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new PompeBlockEntity(pos, state);
    }

    @Override
    @SuppressWarnings("deprecation")
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos) instanceof PompeBlockEntity pump) {
            if (player.isShiftKeyDown() && pump.canManage(serverPlayer)) {
                PumpService.openConfig(serverPlayer, pump);
            } else {
                PumpService.open(serverPlayer, pump, "", false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
