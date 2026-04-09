package mdg.mods.customweaponry.entity;

import mdg.mods.customweaponry.registry.EntityRegistry;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;

public class AnchorHookEntity extends AbstractArrow {
    private static final EntityDataAccessor<Float> LAUNCH_YAW = SynchedEntityData.defineId(AnchorHookEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> LAUNCH_PITCH = SynchedEntityData.defineId(AnchorHookEntity.class, EntityDataSerializers.FLOAT);

    private static final float BASE_CONSTANT_SPEED = 2.0F;
    private static final float BASE_SPEED_MULTIPLIER = 0.1F;
    private static final float BASE_DAMAGE = 2.0F;
    private Entity hitTarget = null;
    private static final double MAX_RANGE = 30.0D;

    private int ticksSinceThrown = 0;
    private float speedMultiplier = BASE_SPEED_MULTIPLIER;
    private float speed = 0.0F;

    public AnchorHookEntity(EntityType<? extends AbstractArrow> pEntityType, Level pLevel) { //copied from super
        super(pEntityType, pLevel);
    }

    public AnchorHookEntity(Level level, LivingEntity owner) {
        super(EntityRegistry.ANCHOR_HOOK.get(), owner, level);

        this.setOwner(owner);
        this.pickup = Pickup.DISALLOWED;
//        this.entityData.set(LAUNCH_YAW, owner.getYRot());
//        this.entityData.set(LAUNCH_PITCH, owner.getXRot());
        this.setNoGravity(true);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LAUNCH_YAW, 0.0F);
        this.entityData.define(LAUNCH_PITCH, 0.0F);
    }

    @Override
    public void tick() {
        Entity owner = this.getOwner();

        if (!this.level().isClientSide) {
            if (owner == null || !owner.isAlive()) {
                this.discard();
                return;
            }

            Vec3 vec3 = owner.getEyePosition().subtract(this.position());
            double distance = vec3.length();

            if (shouldReturn(distance)) {
                this.setNoPhysics(true);
                float returnSpeed = BASE_CONSTANT_SPEED / 5F;
                this.setDeltaMovement(vec3.normalize().scale(returnSpeed));
                if (distance < 1.0D) {
                    setTarget(null);
                    this.discard();
                }

            }

            if (++ticksSinceThrown >= 100) {
                this.setNoPhysics(true);
            }

            if (this.inGround && !shouldReturn(distance)) {
                float pullSpeed = BASE_CONSTANT_SPEED * 0.4F;
                owner.setDeltaMovement(owner.getDeltaMovement().add(vec3.normalize().scale(pullSpeed)));
                owner.fallDistance = 0.0F;
            }

            if (!this.inGround && !shouldReturn(distance)) {
                speedMultiplier = Math.min(ticksSinceThrown * BASE_SPEED_MULTIPLIER, 5.5F);
                speed = BASE_CONSTANT_SPEED * speedMultiplier;
                this.setDeltaMovement(this.getDeltaMovement().normalize().scale(Math.max(speed - BASE_SPEED_MULTIPLIER, BASE_CONSTANT_SPEED)));
            }
            else {
                speed = 0.0F;
            }
        }

        super.tick();
    }

    @Override
    public void setXRot(float pitch) {
        if (!this.inGround && !this.noPhysics && hitTarget == null) {
            super.setXRot(pitch);
        }
    }

    @Override
    public void setYRot(float yaw) {
        if (!this.inGround && !this.noPhysics && hitTarget == null) {
            super.setYRot(yaw);
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult hitResult) {
        Entity hitEntity = hitResult.getEntity();

        if (setTarget(hitEntity)) {
            float damage = calculateTotalDamage();
            hitEntity.hurt(this.damageSources().thrown(this, this.getOwner()), damage);
            this.setNoPhysics(true);

            if (hitEntity instanceof EnderMan
                    || hitEntity instanceof EnderDragon
                    || hitEntity instanceof Shulker) {
                return;
            }

            if (hitEntity instanceof LivingEntity) {
                applyReelingToTarget(hitEntity);
            }
        }
        this.playSound(SoundEvents.ANVIL_HIT, 1.0F, 1.0F);
        this.setDeltaMovement(Vec3.ZERO);
        super.onHitEntity(hitResult);
    }

    @Override
    protected ItemStack getPickupItem() {
        return null;
    }


    private void applyReelingToTarget(Entity entity) {
        float pullSpeed = speed * 0.2F;
        Entity owner = this.getOwner();
        Vec3 vec3 = this.position().subtract(owner.getEyePosition()).normalize();
        entity.setDeltaMovement(entity.getDeltaMovement().normalize().add(vec3.scale(pullSpeed)));
    }

    private float calculateTotalDamage() {
        float damage = BASE_DAMAGE + speed;
        damage = applyEnchantDamage(damage);
        return damage;
    }

    private float applyEnchantDamage(float calculatedDamage) { //no enchants yet
        return calculatedDamage;
    }

    private boolean setTarget(Entity target) {
        if (target == null)  {
            hitTarget = null;
            return false;
        }
        hitTarget = target;
        return true;
    }

    private Optional<Entity> tryGetTarget() {
        if (hitTarget == null) {
            return Optional.empty();
        }
        else {
            return Optional.of(hitTarget);
        }
    }

    private boolean shouldReturn(double distanceToOwner) {
        return tryGetTarget().isPresent() || this.noPhysics || distanceToOwner > MAX_RANGE;
    }

    public float getLaunchPitch() {
        return this.entityData.get(LAUNCH_PITCH);
    }

    public float getLaunchYaw() {
        return this.entityData.get(LAUNCH_YAW);
    }
}
