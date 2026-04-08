package mdg.mods.customweaponry.entity;

import mdg.mods.customweaponry.registry.EntityRegistry;
import mdg.mods.customweaponry.registry.ItemRegistry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class AnchorHookEntity extends ThrowableItemProjectile {
    private Entity hitTarget = null;

    private static final EntityDataAccessor<Boolean> LATCHED =
            SynchedEntityData.defineId(AnchorHookEntity.class, EntityDataSerializers.BOOLEAN);


    public AnchorHookEntity(EntityType<? extends AnchorHookEntity> type, Level level) {
        super(type, level);
    }

    public AnchorHookEntity(Level level, Player player) {
        super(EntityRegistry.ANCHOR_HOOK.get(), level);

        setOwner(player);
        setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
    }

    @Override
    protected Item getDefaultItem() {
        return ItemRegistry.ANCHOR.get();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(LATCHED, false);
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        setDeltaMovement(Vec3.ZERO);
        this.entityData.set(LATCHED, true);

        if (!this.level().isClientSide) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ITEM_BREAK, SoundSource.NEUTRAL, 0.5F, 1.2F);
        }
        this.generateParticles(ParticleTypes.DAMAGE_INDICATOR, result);

        if (getOwner() instanceof Player player) {
            Vec3 direction = position().subtract(player.position()).normalize();
            player.setDeltaMovement(direction.scale(1.1));
        }
    }

    private void generateParticles(SimpleParticleType particle, HitResult result) {
        if (this.level().isClientSide) {
            for (int i = 0; i < 8; ++i) {
                this.level().addParticle(particle,
                        result.getLocation().x, result.getLocation().y, result.getLocation().z,
                        (Math.random() - 0.5) * 0.2, Math.random() * 0.2, (Math.random() - 0.5) * 0.2);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (!this.level().isClientSide) {
            this.level().playSound(null, this.getX(), this.getY(), this.getZ(),
                    SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.5F, 1.0F);
        }
        this.generateParticles(ParticleTypes.SCRAPE, result);

        if (getOwner() instanceof Player player) {
            Entity target = result.getEntity();
            Vec3 direction = player.position().subtract(target.position()).normalize();
            target.setDeltaMovement(direction.scale(2.5));
            hitTarget = target;
        }
        discard();
    }

    @Override
    public void tick() {
        super.tick();

        // 1. Physics & Gravity
        if (!entityData.get(LATCHED)) {
            setDeltaMovement(getDeltaMovement().add(0, -0.02, 0));
        }

        // 2. Rotation Logic: Make the model face its travel direction
        Vec3 movement = getDeltaMovement();
        if (hitTarget == null) {
            // If flying, look where we are going
            double horizontalDistance = movement.horizontalDistance();
            this.setXRot((float)(Mth.atan2(movement.y, horizontalDistance) * (180F / (float)Math.PI)));
            this.setYRot((float)(Mth.atan2(movement.x, movement.z) * (180F / (float)Math.PI)));
        } else {
            // If attached to a mob/player, look toward them to keep the "tension" visual
            Vec3 directionToTarget = hitTarget.position().subtract(this.position());
            double horizontalDistance = directionToTarget.horizontalDistance();
            this.setXRot((float)(Mth.atan2(directionToTarget.y, horizontalDistance) * (180F / (float)Math.PI)));
            this.setYRot((float)(Mth.atan2(directionToTarget.x, directionToTarget.z) * (180F / (float)Math.PI)));
        }

        // 3. Grapple Logic
        if (getOwner() instanceof Player player) {
            if (hitTarget != null) {
                Vec3 toPlayer = player.position().subtract(position());
                double distance = toPlayer.length(); // Use actual length, not just normalized
                double force = Math.min(0.5 + (distance * 0.15), 3.5);

                hitTarget.setDeltaMovement(toPlayer.normalize().scale(force));

                if (distance < 1.0) { // Slightly larger threshold for better reliability
                    retract();
                }
            }
            else if (entityData.get(LATCHED)) {
                Vec3 toHook = position().subtract(player.position());
                double distance = toHook.length();

                if (distance > 2) { // Deadzone to prevent jitter
                    Vec3 direction = toHook.normalize();
                    double force = 0.5 + (distance * 0.01);
                    force = Math.min(force, 0.4);

                    player.setDeltaMovement(player.getDeltaMovement().add(direction.scale(force)));
                    player.fallDistance = 0;
                    player.setDeltaMovement(player.getDeltaMovement().scale(0.92));
                }
                else {
                    entityData.set(LATCHED, false);
                    retract();
                }
            }
        }
    }

    public void retract() {
        discard();
    }
}
