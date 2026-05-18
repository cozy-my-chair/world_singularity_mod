package com.coji.world_singularity.block;

import com.coji.world_singularity.blockentity.SpatialShrinkerBlockEntity;
import com.coji.world_singularity.registry.ModItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;



public class SpatialShrinkerBlock extends Block implements EntityBlock {
    
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final Pattern NUMBER_PATTERN = Pattern.compile("-?\\d+");
    private static final int MIN_XZ = -30000000;
    private static final int MAX_XZ = 30000000;
    private static final int MIN_Y = -63;
    private static final int MAX_Y = 320;
    private static final long SHRINKER_COOLDOWN_TICKS = 40;
    private static final Map<BlockPos, Long> SHRINKER_COOLDOWNS = new HashMap<>();
    public SpatialShrinkerBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(POWERED, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(POWERED);
    }

    @Override
    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        if (level.isClientSide) return;

        boolean poweredNow = level.hasNeighborSignal(pos);
        boolean poweredBefore = state.getValue(POWERED);

        if (poweredNow && !poweredBefore) {
            tryTeleport(level, pos);
        }

        if (poweredNow != poweredBefore) {
            level.setBlock(pos, state.setValue(POWERED, poweredNow), 3);
        }
    }

    private void tryTeleport(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel)) return;
        long gameTime = level.getGameTime();
        Long lastUse = SHRINKER_COOLDOWNS.get(pos);

        if (lastUse != null && gameTime - lastUse < SHRINKER_COOLDOWN_TICKS) {
            return;
        }

        SHRINKER_COOLDOWNS.put(pos.immutable(), gameTime);

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SpatialShrinkerBlockEntity shrinker)) return;

        ItemStack stack = shrinker.getItem();
        if (stack.isEmpty()) return;

        if (stack.is(ModItems.SINGULARITY_GRAPH.get())) {
        TargetPos target = parseGraphTarget(serverLevel, stack);
        if (target != null) {
            teleportEntitiesAbove(serverLevel, pos, target.x(), target.y(), target.z());
        }
        return;
    }

        // 지금 단계: 이름 바꾼 종이만 지원
        if (!stack.is(Items.PAPER)) return;
        if (!stack.has(DataComponents.CUSTOM_NAME)) return;

        TargetPos target = parsePaperTarget(stack);
        if (target == null) return;

        teleportEntitiesAbove(serverLevel, pos, target.x(), target.y(), target.z());
    }


    private TargetPos parsePaperTarget(ItemStack stack) {
        String name = stack.getHoverName().getString();

        Matcher matcher = NUMBER_PATTERN.matcher(name);
        List<Integer> numbers = new ArrayList<>();

        while (matcher.find()) {
            try {
                numbers.add(Integer.parseInt(matcher.group()));
            } catch (NumberFormatException e) {
                return null;
            }
        }

            if (numbers.size() == 3) {
                return validateTarget(numbers.get(0), numbers.get(1), numbers.get(2));
            }

        return null;
    }

    private TargetPos parseGraphTarget(ServerLevel level, ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) return null;

        var tag = data.copyTag();

        if (!tag.contains("x") || !tag.contains("z")) return null;

        if (tag.contains("dimension")) {
            String dimension = tag.getString("dimension");
            if (!dimension.equals(level.dimension().location().toString())) {
                return null;
            }
        }

        int x = tag.getInt("x");
        int z = tag.getInt("z");
        int y = tag.contains("y") ? tag.getInt("y") : 320;

        return validateTarget(x, y, z);
        }
        private TargetPos validateTarget(int x, int y, int z) {
        if (x < MIN_XZ || x > MAX_XZ) return null;
        if (z < MIN_XZ || z > MAX_XZ) return null;
        if (y < MIN_Y || y > MAX_Y) return null;

        return new TargetPos(x, y, z);
    }
    private void teleportEntitiesAbove(ServerLevel level, BlockPos pos, int targetX, int targetY, int targetZ) {
        AABB area = new AABB(
                pos.getX() - 1, pos.getY() + 1, pos.getZ() - 1,
                pos.getX() + 2, pos.getY() + 4, pos.getZ() + 2
        );

        double x = targetX + 0.5;
        double y = targetY;
        double z = targetZ + 0.5;

        List<Entity> entities = level.getEntities((Entity) null, area, entity -> !entity.isRemoved());

        for (Entity entity : entities) {
            entity.teleportTo(x, y, z);
            entity.setDeltaMovement(0, 0, 0);
        }
        level.playSound(
                null,
                pos,
                SoundEvents.PORTAL_TRAVEL,
                SoundSource.BLOCKS,
                0.6F,
                1.0F
        );
        level.playSound(
                null,
                new BlockPos(targetX, targetY, targetZ),
                SoundEvents.PORTAL_TRAVEL,
                SoundSource.BLOCKS,
                0.35F,
                1.0F
        );
    }

    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                            Player player, BlockHitResult hit) {
        if (level.isClientSide) return InteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SpatialShrinkerBlockEntity shrinker)) return InteractionResult.PASS;

        if (player.isShiftKeyDown()) {
            ItemStack extracted = shrinker.removeItem();
            if (!extracted.isEmpty()) {
                if (!player.getInventory().add(extracted)) {
                    player.drop(extracted, false);
                }
            }
            return InteractionResult.SUCCESS;
        }

        return InteractionResult.PASS;
    }

    @Override
    public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                           Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide) return ItemInteractionResult.SUCCESS;

        BlockEntity be = level.getBlockEntity(pos);
        if (!(be instanceof SpatialShrinkerBlockEntity shrinker)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }

        if (!player.isShiftKeyDown() && !stack.isEmpty() && shrinker.isEmpty()) {
            shrinker.setItem(stack);
            stack.shrink(1);
            return ItemInteractionResult.SUCCESS;
        }

        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SpatialShrinkerBlockEntity(pos, state);
    }

    private record TargetPos(int x, int y, int z) {}
}