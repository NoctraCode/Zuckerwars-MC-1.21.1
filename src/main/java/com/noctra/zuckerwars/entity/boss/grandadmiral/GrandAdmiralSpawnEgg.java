package com.noctra.zuckerwars.entity.boss.grandadmiral;

import com.mojang.logging.LogUtils;
import com.noctra.zuckerwars.registry.ModEntities;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Spawner;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;

public class GrandAdmiralSpawnEgg extends DeferredSpawnEggItem {
    public GrandAdmiralSpawnEgg(Item.Properties properties) {
        super(() -> ModEntities.ZUCKERBORG_GRAND_ADMIRAL.get(), 0x0b1020, 0x00d4ff, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        if (!(level instanceof ServerLevel sl)) return super.useOn(context);
        BlockPos pos = context.getClickedPos();
        if (level.getBlockEntity(pos) instanceof Spawner) return super.useOn(context);
        try {
            BlockState state = level.getBlockState(pos);
            Direction face = context.getClickedFace();
            BlockPos spot = state.getCollisionShape(level, pos).isEmpty() ? pos : pos.relative(face);
            InteractionResult r = cutscene(sl, context.getPlayer(), context.getItemInHand(), spot, face != Direction.UP && face != Direction.DOWN);
            if (r != null) return r;
        } catch (Throwable t) {
            LogUtils.getLogger().warn("Zuckerwars: spawn egg cutscene failed, spawning normally", t);
        }
        return super.useOn(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel sl) {
            try {
                BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
                if (hit.getType() == HitResult.Type.BLOCK && level.getBlockState(hit.getBlockPos()).getBlock() instanceof LiquidBlock
                    && level.mayInteract(player, hit.getBlockPos()) && player.mayUseItemAt(hit.getBlockPos(), hit.getDirection(), stack)) {
                    InteractionResult r = cutscene(sl, player, stack, hit.getBlockPos(), false);
                    if (r != null) {
                        if (r == InteractionResult.SUCCESS) player.awardStat(Stats.ITEM_USED.get(this));
                        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
                    }
                }
            } catch (Throwable t) {
                LogUtils.getLogger().warn("Zuckerwars: spawn egg (fluid) cutscene failed, spawning normally", t);
            }
        }
        return super.use(level, player, hand);
    }

    static InteractionResult cutscene(ServerLevel sl, LivingEntity user, ItemStack stack, BlockPos spot, boolean sideFace) {
        if (stack.isEmpty() || sl.getDifficulty() == Difficulty.PEACEFUL) return null;
        EggArrivals egg = EggArrivals.get(sl.getServer());
        if (egg.full()) return null;
        BlockPos at = spot;
        if (sideFace) {
            for (int i = 0; i < 6 && at.getY() > sl.getMinBuildHeight() + 1 && sl.getBlockState(at.below()).getCollisionShape(sl, at.below()).isEmpty(); i++) at = at.below();
        }
        ZuckerborgCube cube = ZuckerborgCube.createForEgg(sl, Vec3.atBottomCenterOf(at));
        float yaw = user != null ? user.getYRot() + 180f : 0f;
        cube.eggYaw = yaw;
        if (!sl.addFreshEntity(cube)) return null;
        egg.track(sl, cube, yaw, cube.cutsceneTicks());
        stack.consume(1, user);
        sl.gameEvent(user, GameEvent.ENTITY_PLACE, at);
        return InteractionResult.SUCCESS;
    }
}
