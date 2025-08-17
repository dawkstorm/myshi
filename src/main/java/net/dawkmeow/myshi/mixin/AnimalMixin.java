package net.dawkmeow.myshi.mixin;

import net.dawkmeow.myshi.Myshi;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.mob.PathAwareEntity;
import net.minecraft.entity.passive.AnimalEntity;
import net.minecraft.entity.passive.CowEntity;
import net.minecraft.entity.passive.PassiveEntity;
import net.minecraft.predicate.entity.EntityPredicates;
import net.minecraft.util.TimeHelper;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnimalEntity.class)
public abstract class AnimalMixin extends PassiveEntity {
    protected AnimalMixin(EntityType<? extends PassiveEntity> entityType, World world) {
        super(entityType, world);
    }

    @Inject(method = "mobTick", at = @At("TAIL"))
    private void mobTickGetAGang(CallbackInfo info){
        if((AnimalEntity)(Object)this instanceof CowEntity){
            //Myshi.LOGGER.info("this is a cow");
            if (this.getTarget() != null) {
                this.tickAngerPassing();
            }
        }
    }

    private void angerNearbyCows() {
        PathAwareEntity self = (PathAwareEntity)(Object)this;
        double d = self.getAttributeValue(EntityAttributes.GENERIC_FOLLOW_RANGE);
        Box box = Box.from(self.getPos()).expand(d, 15.0d, d);
        self.getWorld()
                .getEntitiesByClass(CowEntity.class, box, EntityPredicates.EXCEPT_SPECTATOR)
                .stream()
                .filter(cowEntity -> cowEntity != self)
                .filter(cowEntity -> cowEntity.getTarget() == null)
                .filter(cowEntity -> !cowEntity.isTeammate(self.getTarget()))
                .forEach(cowEntity -> cowEntity.setTarget(self.getTarget()));
    }

    private int angerPassingCooldown;

    private void tickAngerPassing() {
        if (this.angerPassingCooldown > 0) {
            this.angerPassingCooldown--;
        } else {
            if (this.getVisibilityCache().canSee(this.getTarget())) {
                this.angerNearbyCows();
            }

            this.angerPassingCooldown = TimeHelper.betweenSeconds(5, 15).get(this.random);
        }
    }
}
