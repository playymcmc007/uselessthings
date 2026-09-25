package com.playymcmc007.uselessthings.world.dualseed;

public record SeedPair(long seedA, long seedB, String source) {

    public static SeedPair of(long seedA, long seedB, String source) {
        return new SeedPair(seedA, seedB, source);
    }

    public String describe() {
        return "[A] " + seedA + "  |  [B] " + seedB + "   (" + source + ")";
    }

    public String sourceA() {
        int slash = this.source.indexOf(" / ");
        return slash < 0 ? this.source : this.source.substring(0, slash);
    }

    public String sourceB() {
        int slash = this.source.indexOf(" / ");
        return slash < 0 ? "" : this.source.substring(slash + 3);
    }

    public static String shortSeed(long seed) {
        String hex = Long.toHexString(Math.abs(seed)).toUpperCase();
        if (hex.length() > 8) {
            hex = hex.substring(hex.length() - 8);
        }
        return (seed < 0 ? "-" : "") + "0x" + hex;
    }
}
