package net.dawkmeow.myshi.item.custom;

import net.dawkmeow.myshi.Myshi;
import net.minecraft.block.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;

public class FireChargerItem extends Item {
    public FireChargerItem(Settings settings) {
        super(settings);
    }

    @Override
    public boolean canMine(BlockState state, World world, BlockPos pos, PlayerEntity miner) {
        if(miner.isCreative()){
            return false;
        }
        else{
            return true;
        }
    }

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        var stack = user.getStackInHand(Hand.MAIN_HAND);
        if(!user.isCreative()){
            stack.damage(1, user, LivingEntity::baseTick);
        }
        Vec3d fireballVelocity = new Vec3d(
                user.getRotationVector().getX() * 3,
                user.getRotationVector().getY() * 3,
                user.getRotationVector().getZ() * 3
        );
        Vec3i fireballPos = new Vec3i(
                (int)user.getRotationVector().getX() * 3 + user.getBlockPos().getX(),
                (int)user.getRotationVector().getY() * 3 + user.getBlockPos().getY() + 1,
                (int)user.getRotationVector().getZ() * 3 + user.getBlockPos().getZ()
        );
        if(user.getWorld() instanceof ServerWorld serverWorld){
            Entity fireball = EntityType.FIREBALL.spawn(serverWorld, new BlockPos(fireballPos), SpawnReason.MOB_SUMMONED);
            serverWorld.emitGameEvent(null, GameEvent.ENTITY_PLACE, fireball.getPos());
            fireball.setVelocity(fireballVelocity);
        }
        return TypedActionResult.fail(stack);
    }
}
