package net.dawkmeow.myshi.mixin;

import net.dawkmeow.myshi.Myshi;
import net.minecraft.client.render.entity.feature.SkinOverlayOwner;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnReason;
import net.minecraft.entity.mob.CreeperEntity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.world.World;
import net.minecraft.world.event.GameEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CreeperEntity.class)
public abstract class CreeperMixin extends HostileEntity implements SkinOverlayOwner {
    protected CreeperMixin(EntityType<? extends HostileEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(method = "explode", at = @At("TAIL"))
    private void multiply(CallbackInfo ci){
        var self = (HostileEntity)(Object)this;
        EntityType<CreeperEntity> creeperEntityEntityType = EntityType.CREEPER;
        if(self.getWorld() instanceof ServerWorld serverWorld){
            for (int i = 0; i < 2; i++) {
                Entity creeper = creeperEntityEntityType.spawn(serverWorld, self.getBlockPos(), SpawnReason.BREEDING);
                serverWorld.emitGameEvent(null, GameEvent.ENTITY_PLACE, creeper.getPos());
                creeper.setVelocity(Math.pow(-1, i+1) * .4d, 0.5d, 0.0d);
            }
        }
        //self.getEntityWorld().spawnEntity(En);
    }
}
