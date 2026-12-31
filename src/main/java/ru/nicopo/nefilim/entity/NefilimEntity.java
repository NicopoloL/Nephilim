package ru.nicopo.nefilim.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.core.object.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NefilimEntity extends Mob implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private static final RawAnimation WALK = RawAnimation.begin().thenLoop("animation.nefilim.walk");

    public NefilimEntity(EntityType<? extends Mob> type, Level level) { super(type, level); this.setPersistenceRequired(); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 200.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ATTACK_DAMAGE, 12.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "movement", 3, state -> state.isMoving() ? state.setAndContinue(WALK) : PlayState.STOP));
    }
    @Override public AnimatableInstanceCache getAnimatableInstanceCache() { return cache; }

    @Override public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.isShiftKeyDown()) return super.mobInteract(player, hand);
        if (!level().isClientSide) {
            if (player.getVehicle() == this) {
                double exitX = getX();
                double exitY = getY();
                double exitZ = getZ();
                player.stopRiding();
                player.teleportTo(exitX, exitY, exitZ);
            } else if (getPassengers().isEmpty() && player.startRiding(this)) {
                setYRot(player.getYRot());
                yRotO = getYRot();
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override protected boolean canAddPassenger(net.minecraft.world.entity.Entity passenger) { return getPassengers().isEmpty() && super.canAddPassenger(passenger); }
    @Override public double getPassengersRidingOffset() { return 3.35; }
    @Override public boolean isPushable() { return false; }
    @Override public boolean canBeLeashed() { return false; }

    @Override public void tick() {
        super.tick();
        if (!level().isClientSide && getControllingPassenger() instanceof Player rider) {
            setYRot(rider.getYRot()); yRotO = getYRot();
            float forward = rider.zza;
            float strafe = rider.xxa;
            Vec3 input = new Vec3(strafe, 0, forward);
            if (input.lengthSqr() > 1.0E-5) {
                float speed = rider.isSprinting() ? 0.38f : 0.25f;
                moveRelative(speed, input);
            }
            setDeltaMovement(getDeltaMovement().multiply(0.72, 0.0, 0.72));
            move(MoverType.SELF, getDeltaMovement());
        }
    }

    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        boolean hurt = super.hurt(source, amount);
        if (hurt && !isAlive()) {
            // Eject every rider at the exact last position of the robot.
            for (net.minecraft.world.entity.Entity passenger : getPassengers()) {
                passenger.stopRiding();
                passenger.teleportTo(getX(), getY(), getZ());
            }
        }
        return hurt;
    }
}
