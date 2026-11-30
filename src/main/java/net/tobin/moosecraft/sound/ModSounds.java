package net.tobin.moosecraft.sound;

import net.tobin.moosecraft.Moosecraft;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public class ModSounds {

    public static final SoundEvent MOOSE_AMBIENT = registerSoundEvent("moose_ambient");
    public static final SoundEvent MOOSE_STEP = registerSoundEvent("moose_step");
    public static final SoundEvent MOOSE_STEP_THROUGH_SNOW = registerSoundEvent("moose_step_through_snow");
    public static final SoundEvent MOOSE_HURT = registerSoundEvent("moose_hurt");
    public static final SoundEvent MOOSE_ANGRY = registerSoundEvent("moose_angry");
    public static final SoundEvent MOOSE_BUCK = registerSoundEvent("moose_buck");
    public static final SoundEvent MOOSE_DEATH = registerSoundEvent("moose_death");
    public static final SoundEvent MOOSE_EAT = registerSoundEvent("moose_eat");
    public static final SoundEvent MOOSE_SHED_ANTLERS = registerSoundEvent("moose_shed_antlers");
    public static final SoundEvent MOOSE_GROW_ANTLERS = registerSoundEvent("moose_grow_antlers");
    public static final SoundEvent MOOSE_SHEAR = registerSoundEvent("moose_shear");
    public static final SoundEvent BABY_MOOSE_AMBIENT = registerSoundEvent("baby_moose_ambient");
    public static final SoundEvent BABY_MOOSE_HURT = registerSoundEvent("baby_moose_hurt");
    public static final SoundEvent BABY_MOOSE_DEATH = registerSoundEvent("baby_moose_death");

    private static SoundEvent registerSoundEvent(String name) {
        return Registry.register(Registries.SOUND_EVENT, Identifier.of(Moosecraft.MOD_ID, name),
                SoundEvent.of(Identifier.of(Moosecraft.MOD_ID, name)));
    }

    public static void registerSounds() {
        Moosecraft.LOGGER.info("Registering Mod Sounds for " + Moosecraft.MOD_ID);
    }
}