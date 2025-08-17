package net.dawkmeow.myshi.item.custom;

import net.dawkmeow.myshi.Myshi;
import net.minecraft.block.BlockState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class WindChargerItem extends Item {
    public WindChargerItem(Settings settings) {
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
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        Vec3d entityVelocity = new Vec3d(
                user.getRotationVector().getX() * 3,
                user.getRotationVector().getY() * 3 + 1,
                user.getRotationVector().getZ() * 3
        );
        entity.addVelocity(entityVelocity);
        Myshi.LOGGER.info(user.getRotationVector().toString());
        if(!user.isCreative()){
            stack.damage(1, user, LivingEntity::baseTick);
        }
        return super.useOnEntity(stack, user, entity, hand);
    }
}
