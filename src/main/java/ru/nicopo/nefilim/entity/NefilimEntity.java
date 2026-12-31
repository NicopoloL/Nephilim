package ru.nicopo.nefilim.entity;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

public class NefilimEntity extends Mob implements GeoEntity, PlayerRideableJumping {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final RawAnimation WALK =
            RawAnimation.begin().thenLoop("animation.nefilim.walk");
    private static final RawAnimation ATTACK =
            RawAnimation.begin().thenPlay("animation.nefilim.attack");
    private static final RawAnimation JUMP =
            RawAnimation.begin().thenPlay("animation.nefilim.jump");
    private static final RawAnimation TELEPORT =
            RawAnimation.begin().thenPlay("animation.nefilim.teleport");

    private int jumpCooldown;
    private int attackCooldown;
    private int mountEffectTicks;

    public NefilimEntity(EntityType<? extends Mob> type, Level level) {
        super(type, level);
        this.setPersistenceRequired();
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 200.0)
                .add(Attributes.MOVEMENT_SPEED, 0.25)
                .add(Attributes.ATTACK_DAMAGE, 12.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.8)
                .add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        AnimationController<NefilimEntity> movement =
                new AnimationController<>(this, "movement", 3,
                        state -> getDeltaMovement().horizontalDistanceSqr() > 1.0E-4
                                ? state.setAndContinue(WALK)
                                : PlayState.STOP);

        movement.triggerableAnim("attack", ATTACK);
        movement.triggerableAnim("jump", JUMP);
        movement.triggerableAnim("teleport", TELEPORT);
        controllers.add(movement);
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void tick() {
        super.tick();
        if (jumpCooldown > 0) jumpCooldown--;
        if (attackCooldown > 0) attackCooldown--;
        if (!level().isClientSide && mountEffectTicks > 0) {
            spawnMountSpiral();
            mountEffectTicks--;
        }
    }

    private void spawnMountSpiral() {
        if (!(level() instanceof ServerLevel serverLevel)) return;

        float progress = (20 - mountEffectTicks) / 20.0F;
        double angleBase = progress * Math.PI * 4.0D;
        double y = getY() + 1.85D + (progress - 0.5D) * 2.2D;
        for (int band = 0; band < 5; band++) {
            double angle = angleBase + band * (Math.PI * 2.0D / 5.0D);
            double x = getX() + Math.cos(angle) * 0.62D;
            double z = getZ() + Math.sin(angle) * 0.62D;
            serverLevel.sendParticles(ParticleTypes.END_ROD, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (player.getVehicle() == this && player.isShiftKeyDown()) {
            if (!level().isClientSide) {
                player.stopRiding();
                player.teleportTo(getX() + getLookAngle().x * 1.5,
                        getY(), getZ() + getLookAngle().z * 1.5);
            }
            return InteractionResult.SUCCESS;
        }

        if (player.isShiftKeyDown()) {
            return super.mobInteract(player, hand);
        }

        if (!level().isClientSide && getPassengers().isEmpty()) {
            player.startRiding(this);
            setYRot(player.getYRot());
            yRotO = getYRot();
            triggerAnim("movement", "teleport");
            mountEffectTicks = 20;
        }

        return InteractionResult.SUCCESS;
    }

    @Override
    protected boolean canAddPassenger(Entity passenger) {
        return getPassengers().isEmpty() && super.canAddPassenger(passenger);
    }

    @Override
    public Vec3 getPassengerRidingPosition(Entity passenger) {
        Vec3 attachment = super.getPassengerRidingPosition(passenger);
        // Move the rider's camera toward the front of the head instead of inside the model.
        return attachment.add(getLookAngle().scale(0.45D));
    }

    @Override
    public Player getControllingPassenger() {
        return getFirstPassenger() instanceof Player player ? player : null;
    }

    @Override
    public void travel(Vec3 travelVector) {
        if (isAlive() && isVehicle() && getControllingPassenger() instanceof Player rider) {
            setYRot(rider.getYRot());
            yRotO = getYRot();
            setXRot(rider.getXRot() * 0.5F);
            setRot(getYRot(), getXRot());
            yBodyRot = getYRot();
            yHeadRot = getYRot();

            float forward = rider.zza;
            float strafe = rider.xxa;
            if (forward < 0.0F) forward *= 0.35F;

            float speed = (float) getAttributeValue(Attributes.MOVEMENT_SPEED);
            if (rider.isSprinting()) speed *= 1.45F;
            setSpeed(speed);
            super.travel(new Vec3(strafe, travelVector.y, forward));
            return;
        }
        super.travel(travelVector);
    }

    @Override
    public boolean canJump() {
        return isAlive() && onGround() && jumpCooldown == 0;
    }

    @Override
    public void handleStartJump(int jumpPower) {
        // The jump is applied by onPlayerJump when the rider releases the jump key.
    }

    @Override
    public void handleStopJump() {
        // No additional state is required between jump presses.
    }

    @Override
    public void onPlayerJump(int jumpPower) {
        if (!canJump()) return;
        float strength = 0.42F + (Math.min(jumpPower, 100) / 100.0F) * 0.38F;
        Vec3 motion = getDeltaMovement();
        setDeltaMovement(motion.x, strength, motion.z);
        hasImpulse = true;
        setOnGround(false);
        jumpCooldown = 12;
        triggerAnim("movement", "jump");
    }

    public void riderAttack(Entity target) {
        if (level().isClientSide || attackCooldown > 0 || !(target instanceof LivingEntity living)
                || !living.isAlive() || target == this || target == getControllingPassenger()
                || distanceTo(target) > 4.8F) {
            return;
        }

        triggerAnim("movement", "attack");
        if (level() instanceof ServerLevel serverLevel) {
            doHurtTarget(serverLevel, living);
        }
        attackCooldown = 18;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean canBeLeashed() {
        return false;
    }
}