package com.cobbleverse.worldboss;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class BossState {
    private static final Logger LOGGER = LoggerFactory.getLogger("LegendaryWorldBoss");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public enum Phase {
        BATTLE,
        CATCHABLE
    }

    public static class ActiveBoss {
        public String bossId;
        public String speciesId;
        public String displayName;
        public String formName;
        public int level;
        public boolean bossShiny;
        public boolean isMythical;
        public boolean isRandomSpawn;

        public String entityUuid;
        public String pokemonUuid;

        public int spawnX;
        public int spawnY;
        public int spawnZ;
        public String biomeName;

        public Phase phase = Phase.BATTLE;
        public int baseMaxHp;
        public int maxHp;
        public int currentHp;
        public int hpMultiplier;
        public float bossScale = 10.0f;
        public int battleDurationMinutes = 60;

        public long spawnedAtMs;
        public long expiresAtMs;
        public boolean reminded15m;
        public boolean reminded5m;
        public boolean reminded1mCatch;

        public Map<String, Integer> damageByPlayer = new LinkedHashMap<>();
        public Map<String, String> playerNames = new LinkedHashMap<>();
        public Set<String> attemptedCatchers = new LinkedHashSet<>();
        public Set<String> caughtPlayers = new LinkedHashSet<>();

        public UUID getEntityUuidObj() {
            return entityUuid == null ? null : UUID.fromString(entityUuid);
        }

        public UUID getPokemonUuidObj() {
            return pokemonUuid == null ? null : UUID.fromString(pokemonUuid);
        }

        public int getTotalDamageDealt() {
            int sum = 0;
            for (int v : damageByPlayer.values()) sum += v;
            return sum;
        }
    }

    public long nextFixedSpawnAtMs = 0L;
    public long nextRandomCheckAtMs = 0L;
    public ActiveBoss activeBoss = null;
    public Set<String> expiredBossIds = new LinkedHashSet<>();

    public static BossState load(Path path) {
        if (Files.exists(path)) {
            try {
                String json = Files.readString(path, StandardCharsets.UTF_8);
                BossState loaded = GSON.fromJson(json, BossState.class);
                if (loaded != null) {
                    if (loaded.expiredBossIds == null) loaded.expiredBossIds = new LinkedHashSet<>();
                    if (loaded.activeBoss != null) {
                        if (loaded.activeBoss.damageByPlayer == null) loaded.activeBoss.damageByPlayer = new LinkedHashMap<>();
                        if (loaded.activeBoss.playerNames == null) loaded.activeBoss.playerNames = new LinkedHashMap<>();
                        if (loaded.activeBoss.attemptedCatchers == null) loaded.activeBoss.attemptedCatchers = new LinkedHashSet<>();
                        if (loaded.activeBoss.caughtPlayers == null) loaded.activeBoss.caughtPlayers = new LinkedHashSet<>();
                    }
                    return loaded;
                }
            } catch (Exception e) {
                LOGGER.warn("Could not load state file {}, creating fresh state: {}", path, e.getMessage());
            }
        }
        return new BossState();
    }

    public void save(Path path) {
        try {
            if (expiredBossIds.size() > 64) {
                Iterator<String> it = expiredBossIds.iterator();
                while (expiredBossIds.size() > 64 && it.hasNext()) {
                    it.next();
                    it.remove();
                }
            }
            Files.createDirectories(path.getParent());
            Files.writeString(path, GSON.toJson(this), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOGGER.error("Failed to save state file {}: {}", path, e.getMessage());
        }
    }
}
