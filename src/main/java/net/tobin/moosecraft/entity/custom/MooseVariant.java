package net.tobin.moosecraft.entity.custom;

import java.util.Arrays;
import java.util.Comparator;

public enum MooseVariant {
    BROWN(0),
    BLACK_LEGS(1),
    WHITE_LEGS(2),
    LIGHT(3);

    private static final MooseVariant[] BY_ID = Arrays.stream(values()).sorted(Comparator.comparingInt(
            MooseVariant::getId)).toArray(MooseVariant[]::new);

    private final int id;

    MooseVariant(int id) {
        this.id = id;
    }

    public int getId() {
        return this.id;
    }

    public static MooseVariant byId(int id) {
        return BY_ID[id % BY_ID.length];
    }
}
