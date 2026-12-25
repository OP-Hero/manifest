package ro.ophe.manifest.enums;

import net.minecraft.util.StringIdentifiable;

public enum TripleBlockThird implements StringIdentifiable {
    UPPER,
    CENTER,
    LOWER;


    TripleBlockThird() {
    }

    public TripleBlockThird getPreviousThird() {
        return this == LOWER ? CENTER : (this == CENTER ? UPPER : LOWER);
    }

    @Override
    public String toString() {
        return this.asString();
    }

    @Override
    public String asString() {
        return this == UPPER ? "upper" : this == CENTER ? "center" : "lower";
    }

    public TripleBlockThird getNextThird() {
        return this == UPPER ? CENTER : (this == CENTER ? LOWER : UPPER);
    }
}
