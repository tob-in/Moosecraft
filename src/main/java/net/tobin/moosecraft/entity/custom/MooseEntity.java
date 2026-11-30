package net.tobin.moosecraft.entity.custom;

import net.minecraft.block.Blocks;
import net.minecraft.block.BlockState;
import net.minecraft.block.LeavesBlock;
import net.minecraft.entity.*;
import net.minecraft.entity.ai.goal.*;
import net.minecraft.entity.ai.pathing.PathNodeType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.mob.Angerable;
import net.minecraft.entity.mob.Hoglin;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.intprovider.UniformIntProvider;
import net.minecraft.world.GameRules;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.ServerWorldAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeKeys;
import net.tobin.moosecraft.block.ModBlocks;
import net.tobin.moosecraft.entity.ModEntities;
import net.tobin.moosecraft.item.ModItems;
import net.tobin.moosecraft.sound.ModSounds;
import net.tobin.moosecraft.util.ModTags;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class MooseEntity extends AnimalEntity implements Angerable {

    //variables

    private static final TrackedData<Integer> DATA_ID_TYPE_VARIANT = DataTracker.registerData(MooseEntity.class, TrackedDataHandlerRegistry.INTEGER);
    private static final TrackedData<Boolean> WARNING = DataTracker.registerData(MooseEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> CHARGING = DataTracker.registerData(MooseEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> EATING = DataTracker.registerData(MooseEntity.class, TrackedDataHandlerRegistry.BOOLEAN);
    private static final TrackedData<Boolean> HAS_ANTLERS = DataTracker.registerData(MooseEntity.class, TrackedDataHandlerRegistry.BOOLEAN);

    public final AnimationState idleAnimationState = new AnimationState();
    public final AnimationState buckAnimationState = new AnimationState();
    public final AnimationState lowerHeadAnimationState = new AnimationState();
    public final AnimationState chargeAnimationState = new AnimationState();
    public final AnimationState eatAnimationState = new AnimationState();
    public final AnimationState shedAntlersAnimationState = new AnimationState();

    private static final byte BUCK_ANIMATION_STATUS = 61;
    private static final byte SHED_ANTLERS_ANIMATION_STATUS = 62;
    private static final int SHED_ANTLERS_ANIMATION_TICKS = 55;
    private static final int LOWER_HEAD_ANIMATION_TICKS = 15;
    private static final int BUCK_ANIMATION_TICKS = 6;

    private int idleAnimationTimeout = 0;
    private float lastWarningAnimationProgress;
    private float warningAnimationProgress;
    private boolean lowerHeadAnimationPlaying;
    private boolean chargeAnimationPlaying;
    private int lowerHeadAnimationTicks;
    private int buckAnimationTicks;
    private boolean eatAnimationPlaying;
    private int shedAntlersAnimationTicks;
    private boolean shedAntlersAnimationFinished;

    private static final int MIN_ANTLER_CYCLE_TICKS = 144000;
    private static final int MAX_ANTLER_CYCLE_TICKS = 192000;
    private static final Identifier ANTLER_ATTACK_DAMAGE_BONUS_ID =
            Identifier.of("moosecraft", "antler_attack_damage_bonus");
    private static final EntityAttributeModifier ANTLER_ATTACK_DAMAGE_BONUS =
            new EntityAttributeModifier(
                    ANTLER_ATTACK_DAMAGE_BONUS_ID,
                    1.5,
                    EntityAttributeModifier.Operation.ADD_VALUE
            );

    private int antlerCycleTicks;
    private int antlerCycleDuration = MIN_ANTLER_CYCLE_TICKS;
    private int antlerSheddingTicks = -1;

    private int warningSoundCooldown;

    private static final UniformIntProvider ANGER_TIME_RANGE = TimeHelper.betweenSeconds(20, 39);
    private int angerTime;

    @Nullable
    private UUID angryAt;


    //constructor & initialization

    public MooseEntity(EntityType<? extends AnimalEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initDataTracker(DataTracker.Builder builder) {
        super.initDataTracker(builder);
        builder.add(DATA_ID_TYPE_VARIANT, 0);
        builder.add(WARNING, false);
        builder.add(CHARGING, false);
        builder.add(EATING, false);
        builder.add(HAS_ANTLERS, false);
    }

    @Override
    public @Nullable EntityData initialize(
            ServerWorldAccess world,
            LocalDifficulty difficulty,
            SpawnReason spawnReason,
            @Nullable EntityData entityData
    ) {
        if (entityData == null) {
            entityData = new PassiveEntity.PassiveData(1.0F);
        }
        if (spawnReason != SpawnReason.BREEDING) {
            this.setVariant(this.getBiomeSpawnVariant(world));
        }

        EntityData initializedData = super.initialize(world, difficulty, spawnReason, entityData);
        if (this.isBaby()) {
            this.setHasAntlers(false);
        } else {
            this.setHasAntlers(this.random.nextFloat() < 0.75F);
        }
        this.resetAntlerCycle();
        return initializedData;
    }

    private MooseVariant getBiomeSpawnVariant(ServerWorldAccess world) {
        var biome = world.getBiome(this.getBlockPos()).getKey().orElse(null);
        int roll = this.random.nextInt(100);

        if (biome == BiomeKeys.SNOWY_TAIGA
                || biome == BiomeKeys.GROVE) {
            if (roll < 15) return MooseVariant.BROWN;
            if (roll < 75) return MooseVariant.WHITE_LEGS;
            if (roll < 90) return MooseVariant.BLACK_LEGS;
            return MooseVariant.LIGHT;
        }

        if (biome == BiomeKeys.TAIGA) {
            if (roll < 40) return MooseVariant.BROWN;
            if (roll < 80) return MooseVariant.WHITE_LEGS;
            if (roll < 99) return MooseVariant.BLACK_LEGS;
            return MooseVariant.LIGHT;
        }

        if (biome == BiomeKeys.OLD_GROWTH_PINE_TAIGA
                || biome == BiomeKeys.OLD_GROWTH_SPRUCE_TAIGA) {
            if (roll < 40) return MooseVariant.BROWN;
            if (roll < 59) return MooseVariant.WHITE_LEGS;
            if (roll < 99) return MooseVariant.BLACK_LEGS;
            return MooseVariant.LIGHT;
        }

        if (roll < 33) return MooseVariant.BROWN;
        if (roll < 66) return MooseVariant.WHITE_LEGS;
        if (roll < 99) return MooseVariant.BLACK_LEGS;
        return MooseVariant.LIGHT;
    }

    public static DefaultAttributeContainer.Builder createMooseAttributes() {
        return MobEntity.createMobAttributes()
                .add(EntityAttributes.GENERIC_MAX_HEALTH, 30.0)
                .add(EntityAttributes.GENERIC_FOLLOW_RANGE, 20.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_SPEED, 0.23)
                .add(EntityAttributes.GENERIC_STEP_HEIGHT, 1.0)
                .add(EntityAttributes.GENERIC_MOVEMENT_EFFICIENCY, 1.0)
                .add(EntityAttributes.GENERIC_WATER_MOVEMENT_EFFICIENCY, 1.0)
                .add(EntityAttributes.GENERIC_ATTACK_KNOCKBACK, 1.0)
                .add(EntityAttributes.GENERIC_KNOCKBACK_RESISTANCE, 0.5)
                .add(EntityAttributes.GENERIC_ATTACK_DAMAGE, 4.0);
    }


    //model rendering and movement

    @Override
    public float getScaleFactor() {
        return this.isBaby() ? 0.7F : super.getScaleFactor();
    }

    @Override
    public float getTargetingMargin() {
        return this.isBaby() ? -0.09375F : .3F;
    }

    @Override
    public float getPathfindingPenalty(PathNodeType nodeType) {
        return nodeType == PathNodeType.POWDER_SNOW ? 0.0F : super.getPathfindingPenalty(nodeType);
    }

    @Override
    public float getStepHeight() {
        return this.moosecraft$hasLeavesAboveFeet() ? 0.0F : super.getStepHeight();
    }

    @Override
    public void jump() {
        if (!this.moosecraft$hasLeavesAboveFeet()) {
            super.jump();
        }
    }

    private boolean moosecraft$hasLeavesAboveFeet() {
        int y = this.getBlockY() + 2;
        Box boundingBox = this.getBoundingBox();
        int minX = MathHelper.floor(boundingBox.minX);
        int maxX = MathHelper.floor(boundingBox.maxX - 1.0E-7);
        int minZ = MathHelper.floor(boundingBox.minZ);
        int maxZ = MathHelper.floor(boundingBox.maxZ - 1.0E-7);
        BlockPos.Mutable blockPos = new BlockPos.Mutable();

        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                if (this.getWorld().getBlockState(blockPos.set(x, y, z)).getBlock() instanceof LeavesBlock) {
                    return true;
                }
            }
        }
        return false;
    }


    //ai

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
                20.0F,
                1.0,
                1.0,
                wolf -> wolf instanceof WolfEntity wolfEntity
                        && !wolfEntity.isTamed()
                        && MooseEntity.this.squaredDistanceTo(wolf) >= 36.0
        ));
        this.goalSelector.add(2, new AnimalMateGoal(this, 1.0));
        this.goalSelector.add(3, new TemptGoal(this, 1.25, stack -> stack.isIn(ModTags.Items.MOOSE_FOOD), false));
        this.goalSelector.add(4, new FollowParentGoal(this, 1.25));

        this.goalSelector.add(5, new EatCloverGoal());
        this.goalSelector.add(6, new WanderAroundGoal(this, 1.0) {
            @Override
            public boolean canStart() {
                return MooseEntity.this.random.nextInt(3) == 0 && super.canStart();
            }
        });
        this.goalSelector.add(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.add(8, new LookAroundGoal(this));

        this.targetSelector.add(1, new MooseEntity.MooseRevengeGoal());
        this.targetSelector.add(2, new MooseEntity.ProtectBabiesGoal());
        this.targetSelector.add(3, new ActiveTargetGoal<>(
                this,
                PlayerEntity.class,
                10,
                true,
                false,
                player -> !MooseEntity.this.isBaby() && MooseEntity.this.shouldAngerAt(player)
        ));
        this.targetSelector.add(4, new ActiveTargetGoal<>(
                this,
                WolfEntity.class,
                10,
                true,
                true,
                wolf -> !MooseEntity.this.isBaby()
                        && wolf instanceof WolfEntity wolfEntity
                        && !wolfEntity.isTamed()
        ) {
            @Override
            protected double getFollowRange() {
                return 6.0;
            }
        });

        this.targetSelector.add(5, new UniversalAngerGoal<>(this, false));
    }

    private class EatCloverGoal extends Goal {
        private int timer;

        EatCloverGoal() {
            this.setControls(java.util.EnumSet.of(Control.MOVE, Control.LOOK, Control.JUMP));
        }

        @Override
        public boolean canStart() {
            if (MooseEntity.this.random.nextInt(MooseEntity.this.isBaby() ? 50 : 1000) != 0) {
                return false;
            }

            return getCloverPos() != null;
        }

        @Override
        public void start() {
            this.timer = 0;
            MooseEntity.this.dataTracker.set(EATING, true);
            MooseEntity.this.getNavigation().stop();
        }

        @Override
        public boolean shouldContinue() {
            return this.timer < 31;
        }

        @Override
        public void tick() {
            this.timer++;
            if (this.timer == 10) {
                BlockPos cloverPos = getCloverPos();
                if (cloverPos != null
                        && MooseEntity.this.getWorld().getGameRules().getBoolean(GameRules.DO_MOB_GRIEFING)) {
                    MooseEntity.this.playSound(ModSounds.MOOSE_EAT, 1.0F, 1.0F);
                    MooseEntity.this.getWorld().breakBlock(cloverPos, false, MooseEntity.this);
                }
            }
        }

        @Override
        public void stop() {
            this.timer = 0;
            MooseEntity.this.dataTracker.set(EATING, false);
        }

        @Nullable
        private BlockPos getCloverPos() {
            BlockPos frontPos = MooseEntity.this.getBlockPos().offset(MooseEntity.this.getHorizontalFacing());
            if (MooseEntity.this.getWorld().getBlockState(frontPos).isOf(ModBlocks.CLOVER)) {
                return frontPos;
            }

            BlockPos belowFrontPos = frontPos.down();
            return MooseEntity.this.getWorld().getBlockState(belowFrontPos).isOf(ModBlocks.CLOVER)
                    ? belowFrontPos
                    : null;
        }
    }


    //aggro

    class AttackGoal extends MeleeAttackGoal {
        public AttackGoal() {
            super(MooseEntity.this, 1.50, true);
        }

        @Override
        public boolean canStart() {
            return !MooseEntity.this.isBaby() && super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            return !MooseEntity.this.isBaby() && super.shouldContinue();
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
            boolean wasCharging = MooseEntity.this.dataTracker.get(CHARGING);
            boolean charging = target != null && MooseEntity.this.squaredDistanceTo(target) <= 25.0D;
            if (wasCharging && !charging) {
                MooseEntity.this.playBuckAnimation();
            }
            MooseEntity.this.setChargeAnimation(charging);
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
            LivingEntity target = MooseEntity.this.getTarget();
            if (MooseEntity.this.dataTracker.get(CHARGING)
                    && (target == null || MooseEntity.this.squaredDistanceTo(target) > 25.0D)) {
                MooseEntity.this.playBuckAnimation();
            }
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
                        .getNonSpectatingEntities(
                                MooseEntity.class,
                                MooseEntity.this.getBoundingBox().expand(8.0, 4.0, 8.0)
                        )) {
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

    @Override
    public boolean tryAttack(Entity target) {
        if (!(target instanceof LivingEntity livingTarget)) {
            return false;
        }

        EntityAttributeInstance attackDamage =
                this.getAttributeInstance(EntityAttributes.GENERIC_ATTACK_DAMAGE);

        if (!this.hasAntlers() || attackDamage == null) {
            return Hoglin.tryAttack(this, livingTarget);
        }

        attackDamage.addTemporaryModifier(ANTLER_ATTACK_DAMAGE_BONUS);
        try {
            return Hoglin.tryAttack(this, livingTarget);
        } finally {
            attackDamage.removeModifier(ANTLER_ATTACK_DAMAGE_BONUS_ID);
        }
    }

    @Override
    protected void knockback(LivingEntity target) {
        if (!this.isBaby()) {
            Hoglin.knockback(this, target);
        }
    }

    public boolean isWarning() {
        return this.dataTracker.get(WARNING);
    }

    public void setWarning(boolean warning) {
        this.dataTracker.set(WARNING, warning);
    }

    protected void playWarningSound() {
        if (this.warningSoundCooldown <= 0) {
            this.playSound(ModSounds.MOOSE_ANGRY, 0.15F, 1.0F);
            this.warningSoundCooldown = 40;
        }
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


    //animation

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) {
            this.setupAnimationStates();
            if (this.warningAnimationProgress != this.lastWarningAnimationProgress) {
                this.calculateDimensions();
            }

            this.lastWarningAnimationProgress = this.warningAnimationProgress;
            if (this.isWarning()) {
                this.warningAnimationProgress = MathHelper.clamp(this.warningAnimationProgress + 1.0F, 0.0F, 6.0F);
            } else {
                this.warningAnimationProgress = MathHelper.clamp(this.warningAnimationProgress - 1.0F, 0.0F, 6.0F);
            }

            boolean charging = !this.isBaby() && this.dataTracker.get(CHARGING);
            if (this.buckAnimationTicks > 0) {
                this.lowerHeadAnimationState.stop();
                this.chargeAnimationState.stop();
                this.lowerHeadAnimationPlaying = false;
                this.chargeAnimationPlaying = false;
                this.lowerHeadAnimationTicks = 0;
                if (--this.buckAnimationTicks == 0) {
                    this.buckAnimationState.stop();
                }
            } else if (charging) {
                if (!this.lowerHeadAnimationPlaying && !this.chargeAnimationPlaying) {
                    this.lowerHeadAnimationState.start(this.age);
                    this.lowerHeadAnimationPlaying = true;
                    this.lowerHeadAnimationTicks = 0;
                } else if (this.lowerHeadAnimationPlaying
                        && ++this.lowerHeadAnimationTicks >= LOWER_HEAD_ANIMATION_TICKS) {
                    this.lowerHeadAnimationState.stop();
                    this.lowerHeadAnimationPlaying = false;
                    this.chargeAnimationState.start(this.age);
                    this.chargeAnimationPlaying = true;
                }
            } else {
                this.lowerHeadAnimationState.stop();
                this.chargeAnimationState.stop();
                this.lowerHeadAnimationPlaying = false;
                this.chargeAnimationPlaying = false;
                this.lowerHeadAnimationTicks = 0;
            }

            boolean eating = this.dataTracker.get(EATING);
            if (eating != this.eatAnimationPlaying) {
                if (eating) {
                    this.eatAnimationState.start(this.age);
                } else {
                    this.eatAnimationState.stop();
                }
                this.eatAnimationPlaying = eating;
            }

            if (this.shedAntlersAnimationTicks > 0 && --this.shedAntlersAnimationTicks == 0) {
                this.shedAntlersAnimationState.stop();
                this.shedAntlersAnimationFinished = true;
            }
            if (!this.hasAntlers()) {
                this.shedAntlersAnimationFinished = false;
            }
        }

        if (this.warningSoundCooldown > 0) {
            this.warningSoundCooldown--;
        }

        if (!this.getWorld().isClient) {
            this.tickAngerLogic((ServerWorld) this.getWorld(), true);
            this.tickAntlerCycle();
        }
    }

    private void setupAnimationStates() {
        if (this.idleAnimationTimeout <= 0) {
            this.idleAnimationTimeout = 140;
            this.idleAnimationState.start(this.age);
        } else {
            --this.idleAnimationTimeout;
        }
    }

    @Override
    public void handleStatus(byte status) {
        if (status == BUCK_ANIMATION_STATUS) {
            this.buckAnimationState.start(this.age);
            this.buckAnimationTicks = BUCK_ANIMATION_TICKS;
        } else if (status == SHED_ANTLERS_ANIMATION_STATUS) {
            this.shedAntlersAnimationState.start(this.age);
            this.shedAntlersAnimationTicks = SHED_ANTLERS_ANIMATION_TICKS;
            this.shedAntlersAnimationFinished = false;
        } else {
            super.handleStatus(status);
        }
    }

    private void playBuckAnimation() {
        this.playSound(ModSounds.MOOSE_BUCK, 1.0F, 1.0F);
        this.getWorld().sendEntityStatus(this, BUCK_ANIMATION_STATUS);
    }

    private void setChargeAnimation(boolean charging) {
        this.dataTracker.set(CHARGING, charging && !this.isBaby());
    }

    public boolean isShedAntlersAnimationFinished() {
        return this.shedAntlersAnimationFinished;
    }


    //antler cycle

    public boolean hasAntlers() {
        return this.dataTracker.get(HAS_ANTLERS);
    }

    public void setHasAntlers(boolean hasAntlers) {
        this.dataTracker.set(HAS_ANTLERS, hasAntlers);
    }

    public boolean toggleAntlersForDebug() {
        if (this.isBaby()) {
            return false;
        }

        if (this.hasAntlers()) {
            this.getWorld().sendEntityStatus(this, SHED_ANTLERS_ANIMATION_STATUS);
            this.antlerSheddingTicks = SHED_ANTLERS_ANIMATION_TICKS;
            return true;
        }

        this.antlerSheddingTicks = -1;
        this.setHasAntlers(true);
        this.resetAntlerCycle();
        this.playSound(ModSounds.MOOSE_GROW_ANTLERS, 1.0F, 1.0F);
        return false;
    }

    private void tickAntlerCycle() {
        if (this.isBaby()) {
            this.antlerCycleTicks = 0;
            this.antlerSheddingTicks = -1;
            this.setHasAntlers(false);
            return;
        }

        if (this.antlerSheddingTicks >= 0) {
            if (--this.antlerSheddingTicks == 0) {
                if (this.hasAntlers()) {
                    this.setHasAntlers(false);
                    this.resetAntlerCycle();
                    this.dropStack(new ItemStack(ModItems.ANTLER, this.random.nextBetween(1, 2)));
                    this.playSound(ModSounds.MOOSE_SHED_ANTLERS, 1.0F, 1.0F);
                }
                this.antlerSheddingTicks = -1;
            }
            return;
        }

        if (++this.antlerCycleTicks >= this.antlerCycleDuration) {
            this.antlerCycleTicks = 0;
            if (this.hasAntlers()) {
                this.getWorld().sendEntityStatus(this, SHED_ANTLERS_ANIMATION_STATUS);
                this.antlerSheddingTicks = SHED_ANTLERS_ANIMATION_TICKS;
            } else {
                this.setHasAntlers(true);
                this.resetAntlerCycle();
                this.playSound(ModSounds.MOOSE_GROW_ANTLERS, 1.0F, 1.0F);
            }
        }
    }

    private void resetAntlerCycle() {
        this.antlerCycleTicks = 0;
        this.antlerCycleDuration = this.getRandomAntlerCycleDuration();
    }

    @Override
    public ActionResult interactMob(PlayerEntity player, Hand hand) {
        ItemStack heldStack = player.getStackInHand(hand);
        if (!heldStack.isOf(Items.SHEARS) || !this.hasAntlers()) {
            return super.interactMob(player, hand);
        }

        if (!this.getWorld().isClient) {
            this.setHasAntlers(false);
            this.antlerCycleTicks = 0;
            this.resetAntlerCycle();
            this.antlerSheddingTicks = -1;
            this.dropStack(new ItemStack(ModItems.ANTLER, 2), this.getStandingEyeHeight());
            this.playSound(ModSounds.MOOSE_SHEAR, 1.0F, 1.0F);
            heldStack.damage(1, player, LivingEntity.getSlotForHand(hand));
        }

        return ActionResult.SUCCESS;
    }


    //breeding

    @Override
    public boolean isBreedingItem(ItemStack stack) {
        return stack.isIn(ModTags.Items.MOOSE_FOOD);
    }

    @Override
    public @Nullable PassiveEntity createChild(ServerWorld world, PassiveEntity entity) {
        MooseEntity child = ModEntities.MOOSE.create(world);
        if (child != null) {
            if (entity instanceof MooseEntity mate) {
                child.setVariant(this.getOffspringVariant(this.getVariant(), mate.getVariant()));
            }
            child.setHasAntlers(false);
        }
        return child;
    }

    private MooseVariant getOffspringVariant(MooseVariant first, MooseVariant second) {
        if (first == second) {
            return first;
        }
        if (first.getId() > second.getId()) {
            MooseVariant temporary = first;
            first = second;
            second = temporary;
        }

        int roll = this.random.nextInt(4);
        return switch (first) {
            case BROWN -> switch (second) {
                case BLACK_LEGS -> roll < 2 ? MooseVariant.BROWN : MooseVariant.BLACK_LEGS;
                case WHITE_LEGS -> roll < 2 ? MooseVariant.BROWN : MooseVariant.WHITE_LEGS;
                case LIGHT -> switch (roll) {
                    case 0 -> MooseVariant.BROWN;
                    case 1, 2 -> MooseVariant.WHITE_LEGS;
                    default -> MooseVariant.LIGHT;
                };
                default -> throw new IllegalStateException("Unexpected moose variant pairing");
            };
            case BLACK_LEGS -> switch (second) {
                case WHITE_LEGS -> switch (roll) {
                    case 0, 1 -> MooseVariant.BROWN;
                    case 2 -> MooseVariant.BLACK_LEGS;
                    default -> MooseVariant.WHITE_LEGS;
                };
                case LIGHT -> switch (roll) {
                    case 0 -> MooseVariant.BROWN;
                    case 1 -> MooseVariant.BLACK_LEGS;
                    case 2 -> MooseVariant.WHITE_LEGS;
                    default -> MooseVariant.LIGHT;
                };
                default -> throw new IllegalStateException("Unexpected moose variant pairing");
            };
            case WHITE_LEGS -> switch (second) {
                case LIGHT -> roll < 2 ? MooseVariant.WHITE_LEGS : MooseVariant.LIGHT;
                default -> throw new IllegalStateException("Unexpected moose variant pairing");
            };
            case LIGHT -> MooseVariant.LIGHT;
        };
    }

    private int getTypeVariant() {
        return this.dataTracker.get(DATA_ID_TYPE_VARIANT);
    }

    public MooseVariant getVariant() {
        return MooseVariant.byId(this.getTypeVariant() & 255);
    }

    public void setVariant(MooseVariant variant) {
        this.dataTracker.set(DATA_ID_TYPE_VARIANT, variant.getId() & 255);
    }


    //sound

    @Override
    protected void playStepSound(BlockPos pos, BlockState state) {
        SoundEvent sound = state.isIn(BlockTags.SNOW) || state.isOf(Blocks.POWDER_SNOW)
                ? ModSounds.MOOSE_STEP_THROUGH_SNOW
                : ModSounds.MOOSE_STEP;
        this.playSound(sound, 0.15F, 1.0F);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isBaby() ? ModSounds.BABY_MOOSE_AMBIENT : ModSounds.MOOSE_AMBIENT;
    }

    @Nullable
    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return this.isBaby() ? ModSounds.BABY_MOOSE_HURT : ModSounds.MOOSE_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return this.isBaby() ? ModSounds.BABY_MOOSE_DEATH : ModSounds.MOOSE_DEATH;
    }


    //nbt

    @Override
    public void readCustomDataFromNbt(NbtCompound nbt) {
        super.readCustomDataFromNbt(nbt);
        this.dataTracker.set(DATA_ID_TYPE_VARIANT, nbt.getInt("Variant"));
        this.readAngerFromNbt(this.getWorld(), nbt);
        this.setHasAntlers(!this.isBaby() && nbt.getBoolean("HasAntlers"));
        this.antlerCycleTicks = nbt.getInt("AntlerCycleTicks");
        this.antlerCycleDuration = nbt.contains("AntlerCycleDuration")
                ? nbt.getInt("AntlerCycleDuration")
                : this.getRandomAntlerCycleDuration();
        this.antlerSheddingTicks = nbt.getInt("AntlerSheddingTicks");
        if (this.antlerCycleDuration < MIN_ANTLER_CYCLE_TICKS
                || this.antlerCycleDuration > MAX_ANTLER_CYCLE_TICKS) {
            this.antlerCycleDuration = this.getRandomAntlerCycleDuration();
        }
        if (this.isBaby()) {
            this.antlerCycleTicks = 0;
            this.antlerSheddingTicks = -1;
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound nbt) {
        super.writeCustomDataToNbt(nbt);
        nbt.putInt("Variant", this.getTypeVariant());
        this.writeAngerToNbt(nbt);
        nbt.putBoolean("HasAntlers", this.hasAntlers());
        nbt.putInt("AntlerCycleTicks", this.antlerCycleTicks);
        nbt.putInt("AntlerCycleDuration", this.antlerCycleDuration);
        nbt.putInt("AntlerSheddingTicks", this.antlerSheddingTicks);
    }

    private int getRandomAntlerCycleDuration() {
        return this.random.nextBetween(MIN_ANTLER_CYCLE_TICKS, MAX_ANTLER_CYCLE_TICKS);
    }
}