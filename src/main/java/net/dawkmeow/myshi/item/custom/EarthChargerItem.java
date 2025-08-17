package net.dawkmeow.myshi.item.custom;

import net.dawkmeow.myshi.Myshi;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSetType;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.apache.commons.compress.compressors.lz77support.LZ77Compressor;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class EarthChargerItem extends Item {
    public EarthChargerItem(Settings settings) {
        super(settings);
    }
    private int mode = 0;
    private int coolDown = 10;

    @Override
    public void inventoryTick(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.inventoryTick(stack, world, entity, slot, selected);
        if(coolDown > 0) { coolDown--; }
    }

    private final List<BlockState> breakableBlocks = List.of(
        Blocks.GRASS_BLOCK.getDefaultState(), Blocks.DIRT.getDefaultState(),
        Blocks.PODZOL.getDefaultState(), Blocks.CLAY.getDefaultState(),
        Blocks.COARSE_DIRT.getDefaultState(), Blocks.DIRT_PATH.getDefaultState(),
        Blocks.FARMLAND.getDefaultState(), Blocks.GRAVEL.getDefaultState(),
        Blocks.MUD.getDefaultState(), Blocks.MYCELIUM.getDefaultState(),
        Blocks.RED_SAND.getDefaultState(), Blocks.SAND.getDefaultState(),
        Blocks.ROOTED_DIRT.getDefaultState()
    );

    @Override
    public TypedActionResult<ItemStack> use(World world, PlayerEntity user, Hand hand) {
        if(user.isSneaking() && coolDown == 0) {
            mode++;
            coolDown = 10;
            if (mode > 2) {
                mode = 0;
            }
            Myshi.LOGGER.info("mode " + mode);
            return TypedActionResult.fail(user.getStackInHand(hand));
        }

        var stack = user.getStackInHand(Hand.MAIN_HAND);
        switch (mode){
            case 0:
                if(!user.isCreative()){
                    stack.damage(1, user, LivingEntity::baseTick);
                }
                Box box = Box.from(user.getPos()).expand(4, 2, 4);
                for (int i = (int)Math.round(box.minX); i < (int)Math.round(box.maxX); i++) {
                    for (int j = (int)Math.round(box.minZ); j < (int)Math.round(box.maxZ); j++) {
                        for (int k = (int)Math.round(box.minY); k < (int)Math.round(box.maxY); k++) {
                            BlockPos blockPos = new BlockPos(i, k, j);

                            if(Random.create().nextFloat() > .5d && breakableBlocks.contains(world.getBlockState(blockPos))) {
                                world.breakBlock(blockPos, false, user);
                            }

                        }
                    }
                }
                break;
        }
        return super.use(world, user, hand);
    }

    private FallingBlockEntity capturedBlock;
    private double distance;

    @Override
    public ActionResult useOnBlock(ItemUsageContext context) {

        var user = context.getPlayer();
        if(user.isSneaking() && coolDown == 0) {
            mode++;
            coolDown = 10;
            if (mode > 2) {
                mode = 0;
            }
            Myshi.LOGGER.info("mode " + mode);
            return ActionResult.FAIL;
        }
        var world = context.getWorld();
        var stack = user.getStackInHand(Hand.MAIN_HAND);
        if(!user.isCreative()){
            stack.damage(1, user, LivingEntity::baseTick);
        }
        switch (mode) {
            case 1:
                if(world instanceof ServerWorld serverWorld){

                    /* FallingBlockEntity falling = new FallingBlockEntity(
                            serverWorld,
                            context.getBlockPos().toCenterPos(),
                             context.getBlockPos().toCenterPos(),
                             context.getBlockPos().toCenterPos(),
                            serverWorld.getBlockState(context.getBlockPos())
                    ); */

                    FallingBlockEntity block = FallingBlockEntity.spawnFromBlock(serverWorld, context.getBlockPos(), serverWorld.getBlockState(context.getBlockPos()));
                    block.setNoGravity(true);

                    serverWorld.emitGameEvent(null, GameEvent.ENTITY_PLACE, block.getPos());
                    world.setBlockState(context.getBlockPos(), Blocks.AIR.getDefaultState(), 0);
                    capturedBlock = block;
                    distance = user.distanceTo(block);
                }
                break;
        }
        return super.useOnBlock(context);
    }

    @Override
    public int getMaxUseTime(ItemStack stack) {
        return 100000;
    }

    @Override
    public void usageTick(World world, LivingEntity user, ItemStack stack, int remainingUseTicks) {
        Myshi.LOGGER.info("kus'");
        super.usageTick(world, user, stack, remainingUseTicks);
        if(!world.isClient()){
            if(capturedBlock != null){
                Vec3d newPos = new Vec3d(user.getRotationVector().getX() * distance,
                        user.getRotationVector().getY() * distance,
                        user.getRotationVector().getZ() * distance);
                newPos = new Vec3d(newPos.getX() + user.getPos().getX(),
                        newPos.getY() + user.getPos().getY() + 0.5d,
                        newPos.getZ() + user.getPos().getZ());
                capturedBlock.requestTeleport(newPos.getX(), newPos.getY(), newPos.getZ());
                Myshi.LOGGER.info("kus'");
            }
        }
    }

    @Override
    public ItemStack finishUsing(ItemStack stack, World world, LivingEntity user) {
        capturedBlock.setNoGravity(false);
        capturedBlock = null;
        return super.finishUsing(stack, world, user);
    }
}
