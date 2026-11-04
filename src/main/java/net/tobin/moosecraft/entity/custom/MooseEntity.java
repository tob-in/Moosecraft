package net.tobin.moosecraft.entity.custom;

import net.minecraft.entity.AnimationState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.Hoglin;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.TimeHelper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.World;
import net.tobin.moosecraft.util.ModTags;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class MooseEntity extends AnimalEntity implements Angerable {

    //animations
    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState buckAnimationState = new AnimationState();
    public final AnimationState chargeAnimationState = new AnimationState();
    private int idleAnimationTimeout = 0;
    private static final byte BUCK_ANIMATION_STATUS = 61;

    //anger
    private static final TrackedData<Boolean> WARNING = DataTracker.registerData(MooseEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> CHARGING = DataTracker.registerData(MooseEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final float field_30352 = 6.0F;
    private float lastWarningAnimationProgress;
    private float warningAnimationProgress;
    private boolean chargeAnimationPlaying;
    private int warningSoundCooldown;
    private static final UniformIntProvider ANGER_TIME_RANGE = TimeHelper.betweenSeconds(20, 39);
    private int angerTime;
    @Nullable
    private UUID angryAt;


    protected MooseEntity(EntityType<? extends AnimalEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    public boolean canFreeze() {
        return false;
    }

    @Override
    public float getPathfindingPenalty(PathNodeType nodeType) {
        if (nodeType == PathNodeType.POWDER_SNOW) {
            return 0.0F;
        }

        return super.getPathfindingPenalty(nodeType);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(WARNING, false);
        builder.add(CHARGING, false);
    }

    public static DefaultAttributeContainer.Builder createMooseAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23)
                .add(EntityAttributes.GENERIC_MOVEMENT_EFFICIENCY, 1.0)
                .add(EntityAttributes.GENERIC_WATER_MOVEMENT_EFFICIENCY, 1.0)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1.0)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 6.0);
    }

    @Override
    public boolean tryAttack(Entity target) {
        return target instanceof LivingEntity livingTarget && Hoglin.tryAttack(this, livingTarget);
    }

    @Override
    protected void knockback(LivingEntity target) {
        if (!this.isBaby()) {
            Hoglin.knockback(this, target);
        }
    }

    private void setupAnimationStates() {
        if(this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = 140;
            this.idleAnimationState.start(this.age);
        } else {
            --this.idleAnimationTimeout;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            if (this.warningAnimationProgress != this.lastWarningAnimationProgress) {
                this.calculateDimensions();
            }

            this.lastWarningAnimationProgress = this.warningAnimationProgress;
            if (this.isWarning()) {
                this.warningAnimationProgress = MathHelper.clamp(this.warningAnimationProgress + 1.0F, 0.0F, 6.0F);
            } else {
                this.warningAnimationProgress = MathHelper.clamp(this.warningAnimationProgress - 1.0F, 0.0F, 6.0F);
            }

            boolean charging = this.dataTracker.get(CHARGING);
            if (charging != this.chargeAnimationPlaying) {
                if (charging) {
                    this.chargeAnimationState.start(this.age);
                } else {
                    this.chargeAnimationState.stop();
                }
                this.chargeAnimationPlaying = charging;
            }
        }

        if (this.warningSoundCooldown > 0) {
            this.warningSoundCooldown--;
        }

        if (!this.getWorld().isClient) {
            this.tickAngerLogic((ServerWorld)this.getWorld(), true);
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == BUCK_ANIMATION_STATUS) {
            this.buckAnimationState.start(this.age);
        } else {
            super.handleStatus(status);
        }
    }

    private void playBuckAnimation() {
        this.getWorld().sendEntityStatus(this, BUCK_ANIMATION_STATUS);
    }

    private void setChargeAnimation(boolean charging) {
        this.dataTracker.set(CHARGING, charging);
    }

    @Override
    protected void initGoals() {

        this.goalSelector.add(0, new SwimGoal(this));
        this.goalSelector.add(1, new EscapeDangerGoal(this, 2.0, moose ->
                moose.isBaby()
                        ? DamageTypeTags.PANIC_CAUSES
                        : DamageTypeTags.PANIC_ENVIRONMENTAL_CAUSES
        ));
        this.goalSelector.add(1, new MooseEntity.AttackGoal());

        this.goalSelector.add(2, new FleeEntityGoal<>(
                this,
                WolfEntity.class,
                16.0F,
                1.0,
                1.0,
                wolf -> wolf instanceof WolfEntity wolfEntity
                        && !wolfEntity.isTamed()
                        && MooseEntity.this.squaredDistanceTo(wolf) >= 36.0
        ));
        this.goalSelector.add(2, new AnimalMateGoal(this, 1.0));
        this.goalSelector.add(3, new TemptGoal(this, 1.25, stack -> stack.isIn(ModTags.Items.MOOSE_FOOD), false));
        this.goalSelector.add(4, new FollowParentGoal(this, 1.25));

        this.goalSelector.add(5, new WanderAroundGoal(this, 1.0) {
            @Override
            public boolean canStart() {
                return MooseEntity.this.random.nextInt(3) == 0 && super.canStart();
            }
        });
        this.goalSelector.add(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.add(7, new LookAroundGoal(this));

        this.targetSelector.add(1, new MooseEntity.MooseRevengeGoal());
        this.targetSelector.add(2, new MooseEntity.ProtectBabiesGoal());
        this.targetSelector.add(3, new ActiveTargetGoal<>(this, PlayerEntity.class, 10, true, false, this::shouldAngerAt));
        this.targetSelector.add(4, new ActiveTargetGoal<>(this, WolfEntity.class, 10, true, true,
                wolf -> wolf instanceof WolfEntity wolfEntity && !wolfEntity.isTamed()) {
            @Override
            protected double getFollowRange() {
                return 6.0;
            }
        });

        this.targetSelector.add(5, new UniversalAngerGoal<>(this, false));

    }

        @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.isIn(ModTags.Items.MOOSE_FOOD);
    }

    @Override
    public @Nullable PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        return ModEntities.MOOSE.create(world);
    }

    @Override
    public void chooseRandomAngerTime() {
        this.setAngerTime(ANGER_TIME_RANGE.get(this.random));
    }

    @Override
    public void setAngerTime(int angerTime) {
        this.angerTime = angerTime;
    }

    @Override
    public int getAngerTime() {
        return this.angerTime;
    }

    @Override
    public void setAngryAt(@Nullable UUID angryAt) {
        this.angryAt = angryAt;
    }

    @Nullable
    @Override
    public UUID getAngryAt() {
        return this.angryAt;
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.readAngerFromNbt(this.getWorld(), nbt);
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        this.writeAngerToNbt(nbt);
    }

    public boolean isWarning() {
        return this.dataTracker.get(WARNING);
    }

    public void setWarning(boolean warning) {
        this.dataTracker.set(WARNING, warning);
    }

    protected void playWarningSound() {
        if (this.warningSoundCooldown <= 0) {
            this.playSound(SoundEvents.BLOCK_BELL_USE, 0.15F, 1.0F);
            this.warningSoundCooldown = 40;
        }
    }

    class AttackGoal extends MeleeAttackGoal {
        public AttackGoal() {
            super(MooseEntity.this, 1.50, true);
        }

        @Override
        public void start() {
            super.start();
            MooseEntity.this.setChargeAnimation(MooseEntity.this.getTarget() != null
                    && MooseEntity.this.squaredDistanceTo(MooseEntity.this.getTarget()) <= 25.0D);
        }

        @Override
        public void tick() {
            super.tick();
            LivingEntity target = MooseEntity.this.getTarget();
            MooseEntity.this.setChargeAnimation(target != null && MooseEntity.this.squaredDistanceTo(target) <= 25.0D);
        }

        @Override
        protected void attack(LivingEntity target) {
            if (this.canAttack(target)) {
                this.resetCooldown();
                MooseEntity.this.playBuckAnimation();
                this.mob.tryAttack(target);
                MooseEntity.this.setWarning(false);
            } else if (this.mob.squaredDistanceTo(target) < (target.getWidth() + 3.0F) * (target.getWidth() + 3.0F)) {
                if (this.isCooledDown()) {
                    MooseEntity.this.setWarning(false);
                    this.resetCooldown();
                }

                if (this.getCooldown() <= 10) {
                    MooseEntity.this.setWarning(true);
                    MooseEntity.this.playWarningSound();
                }
            } else {
                this.resetCooldown();
                MooseEntity.this.setWarning(false);
            }
        }

        @Override
        public void stop() {
            MooseEntity.this.setWarning(false);
            MooseEntity.this.setChargeAnimation(false);
            super.stop();
        }
    }

    class MooseRevengeGoal extends RevengeGoal {
        public MooseRevengeGoal() {
            super(MooseEntity.this);
        }

        @Override
        public void start() {
            super.start();
            if (MooseEntity.this.isBaby()) {
                this.callSameTypeForRevenge();
                this.stop();
            }
        }

        @Override
        protected void setMobEntityTarget(MobEntity mob, LivingEntity target) {
            if (mob instanceof MooseEntity && !mob.isBaby()) {
                super.setMobEntityTarget(mob, target);
            }
        }
    }



    /**
     * A target goal on players when this moose is near a baby moose.
     */
    class ProtectBabiesGoal extends ActiveTargetGoal<PlayerEntity> {
        public ProtectBabiesGoal() {
            super(MooseEntity.this, PlayerEntity.class, 20, true, true, null);
        }

        @Override
        public boolean canStart() {
            if (MooseEntity.this.isBaby()) {
                return false;
            }

            if (super.canStart()) {
                for (MooseEntity mooseEntity : MooseEntity.this.getWorld()
                        .getNonSpectatingEntities(MooseEntity.class, MooseEntity.this.getBoundingBox().expand(8.0, 4.0, 8.0))) {
                    if (mooseEntity.isBaby()) {
                        return true;
                    }
                }
            }

            return false;
        }

        @Override
        protected double getFollowRange() {
            return super.getFollowRange() * 0.5;
        }
    }
}
