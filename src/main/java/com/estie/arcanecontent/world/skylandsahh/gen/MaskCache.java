package com.estie.arcanecontent.world.skylandsahh.gen;

import java.util.concurrent.ConcurrentHashMap;

/** Per-world cache of raw per-quart biome-mask results. Holds only primitives (no references to world objects). */
public final class MaskCache {
    private static final int LIMIT = 262_144;
    private final ConcurrentHashMap<Long, Boolean> map = new ConcurrentHashMap<>();

    Boolean get(long key) {
        return map.get(key);
    }

    void put(long key, boolean value) {
        if (map.size() > LIMIT) map.clear();
        map.put(key, value);
    }
}