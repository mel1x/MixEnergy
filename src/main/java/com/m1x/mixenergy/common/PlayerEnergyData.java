package com.m1x.mixenergy.common;

import static com.m1x.mixenergy.common.CompatibilityMath.clamp;

import com.m1x.mixenergy.common.config.MixEnergyConfig;
//? if forge {
import net.minecraft.nbt.CompoundTag;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
//?} else {
/*import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
*///?}

//? if forge {
@AutoRegisterCapability
//?}
public class PlayerEnergyData {
    //? if forge {
    private static final String ENERGY_TAG = "energy";
    private static final String MAX_ENERGY_TAG = "maxEnergy";
    private static final String LAST_ACTION_TICK_TAG = "lastActionTick";
    private static final String LAST_REGEN_TICK_TAG = "lastRegenTick";
    private static final String MAX_ENERGY_MIGRATED_TAG = "maxEnergyMigrated";
    //?} else {
    /*/^*
     * Persistence format for the data attachment this class is stored in. The attachment
     * builder took a Codec until 1.21.5 and takes a MapCodec from 1.21.6, so the map codec
     * is the definition and {@link PlayerEnergyProvider} wraps it where a Codec is needed.
     ^/
    public static final MapCodec<PlayerEnergyData> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.FLOAT.fieldOf("energy").forGetter(PlayerEnergyData::getEnergy),
            Codec.FLOAT.fieldOf("maxEnergy").forGetter(PlayerEnergyData::getMaxEnergy),
            Codec.LONG.fieldOf("lastActionTick").forGetter(PlayerEnergyData::getLastActionTick),
            Codec.LONG.fieldOf("lastRegenTick").forGetter(PlayerEnergyData::getLastRegenTick),
            Codec.BOOL.optionalFieldOf("maxEnergyMigrated", false).forGetter(PlayerEnergyData::isMaxEnergyMigrated)
    ).apply(instance, PlayerEnergyData::new));
    *///?}

    private float energy;
    private float maxEnergy;
    private long lastActionTick;
    private long lastRegenTick;
    private boolean maxEnergyMigrated;

    public PlayerEnergyData() {
        maxEnergy = MixEnergyConfig.DEFAULT_MAX_ENERGY.get().floatValue();
        energy = maxEnergy;
    }

    //? if neoforge {
    /*private PlayerEnergyData(
            float energy,
            float maxEnergy,
            long lastActionTick,
            long lastRegenTick,
            boolean maxEnergyMigrated
    ) {
        setMaxEnergy(maxEnergy);
        setEnergy(energy);
        setLastActionTick(lastActionTick);
        setLastRegenTick(lastRegenTick);
        setMaxEnergyMigrated(maxEnergyMigrated);
    }
    *///?}

    public float getEnergy() {
        return energy;
    }

    public float getMaxEnergy() {
        return maxEnergy;
    }

    public long getLastActionTick() {
        return lastActionTick;
    }

    public long getLastRegenTick() {
        return lastRegenTick;
    }

    public boolean isMaxEnergyMigrated() {
        return maxEnergyMigrated;
    }

    public void setEnergy(float value) {
        energy = clamp(value, 0.0f, maxEnergy);
    }

    public void setMaxEnergy(float value) {
        maxEnergy = Math.max(1.0f, value);
        energy = Math.min(energy, maxEnergy);
    }

    public void setLastActionTick(long tick) {
        lastActionTick = Math.max(0L, tick);
    }

    public void setLastRegenTick(long tick) {
        lastRegenTick = Math.max(0L, tick);
    }

    public void setMaxEnergyMigrated(boolean migrated) {
        maxEnergyMigrated = migrated;
    }

    //? if forge {
    public void saveNBTData(CompoundTag tag) {
        tag.putFloat(ENERGY_TAG, energy);
        tag.putFloat(MAX_ENERGY_TAG, maxEnergy);
        tag.putLong(LAST_ACTION_TICK_TAG, lastActionTick);
        tag.putLong(LAST_REGEN_TICK_TAG, lastRegenTick);
        tag.putBoolean(MAX_ENERGY_MIGRATED_TAG, maxEnergyMigrated);
    }

    public void loadNBTData(CompoundTag tag) {
        //? if <1.21.5 {
        float loadedMaxEnergy = tag.contains(MAX_ENERGY_TAG)
                ? tag.getFloat(MAX_ENERGY_TAG)
                : MixEnergyConfig.DEFAULT_MAX_ENERGY.get().floatValue();

        setMaxEnergy(loadedMaxEnergy);
        setEnergy(tag.contains(ENERGY_TAG) ? tag.getFloat(ENERGY_TAG) : maxEnergy);
        setLastActionTick(tag.getLong(LAST_ACTION_TICK_TAG));
        setLastRegenTick(tag.getLong(LAST_REGEN_TICK_TAG));
        setMaxEnergyMigrated(tag.getBoolean(MAX_ENERGY_MIGRATED_TAG));
        //?} else {
        /*float loadedMaxEnergy = tag.getFloatOr(
                MAX_ENERGY_TAG,
                MixEnergyConfig.DEFAULT_MAX_ENERGY.get().floatValue()
        );

        setMaxEnergy(loadedMaxEnergy);
        setEnergy(tag.getFloatOr(ENERGY_TAG, maxEnergy));
        setLastActionTick(tag.getLongOr(LAST_ACTION_TICK_TAG, 0L));
        setLastRegenTick(tag.getLongOr(LAST_REGEN_TICK_TAG, 0L));
        setMaxEnergyMigrated(tag.getBooleanOr(MAX_ENERGY_MIGRATED_TAG, false));
        *///?}
    }
    //?}

    public void copyFrom(PlayerEnergyData source) {
        setMaxEnergy(source.getMaxEnergy());
        setEnergy(source.getEnergy());
        setLastActionTick(source.getLastActionTick());
        setLastRegenTick(source.getLastRegenTick());
        setMaxEnergyMigrated(source.isMaxEnergyMigrated());
    }
}
