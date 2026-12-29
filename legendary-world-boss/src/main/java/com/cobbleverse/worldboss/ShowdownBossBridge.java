package com.cobbleverse.worldboss;

import com.cobblemon.mod.common.battles.runner.ShowdownService;
import com.cobblemon.mod.common.battles.runner.graal.GraalShowdownService;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.Value;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Installs a lightweight, non-invasive prototype wrapper inside Cobblemon's GraalJS Showdown engine
 * that scales ONLY the active World Boss's HP pool (20x-50x) and shares ONE live HP pool across ALL
 * simultaneous Co-op player battles while tracking per-player damage accurately!
 * Zero modification to battle-stream.js and zero conflict with Cobblemon Raid Dens.
 */
public final class ShowdownBossBridge {
    private static final Logger LOGGER = LoggerFactory.getLogger("LegendaryWorldBoss");
    private static boolean installed = false;

    public record ProgressSnapshot(int remainingHp, Map<String, Integer> dealtByPlayer) {}

    private static final String HOOK_JS = """
        (function() {
            if (globalThis.__lwbHookInstalled) return "ALREADY_INSTALLED";
            const PokemonMod = require('./sim/pokemon');
            const Pokemon = PokemonMod && PokemonMod.Pokemon;
            if (!Pokemon || !Pokemon.prototype) return "ERR_NO_POKEMON_CLASS";

            globalThis.__lwb = {
                bossId: "",
                uuids: {},
                hp: 0,
                maxHp: 0,
                dealtByPlayer: {}
            };

            function isBoss(mon) {
                return !!(mon && mon.uuid && globalThis.__lwb && globalThis.__lwb.uuids && globalThis.__lwb.uuids[mon.uuid]);
            }

            const BLOCKED_OHKO = {
                sheercold: true,
                fissure: true,
                guillotine: true,
                horndrill: true
            };

            const origDamage = Pokemon.prototype.damage;
            const origHeal = Pokemon.prototype.heal;
            const origSethp = Pokemon.prototype.sethp;
            const origFaint = Pokemon.prototype.faint;

            Pokemon.prototype.damage = function(d, source, effect) {
                if (!isBoss(this)) {
                    return origDamage.call(this, d, source, effect);
                }
                if (!this.hp || isNaN(d) || d <= 0) return 0;

                const effId = effect && effect.id ? String(effect.id) : "";
                if (BLOCKED_OHKO[effId] || (effect && effect.ohko)) {
                    if (this.battle && this.battle.add) {
                        this.battle.add('-immune', this);
                    }
                    return 0;
                }

                if (d < 1 && d > 0) d = 1;
                d = this.battle ? this.battle.trunc(d) : Math.floor(d);
                if (d <= 0) return 0;

                const st = globalThis.__lwb;
                const actual = Math.min(st.hp, d);
                st.hp = Math.max(0, st.hp - actual);

                // Attribute exact damage to the participating player's UUID (p1.name in Cobblemon Showdown)
                const attacker = (this.battle && this.battle.p1 && this.battle.p1.name)
                    ? String(this.battle.p1.name)
                    : "unknown";
                st.dealtByPlayer[attacker] = (st.dealtByPlayer[attacker] || 0) + actual;

                if (st.hp <= 0) {
                    return origDamage.call(this, this.hp, source, effect);
                }

                const targetShown = Math.max(1, Math.ceil((st.hp * this.maxhp) / st.maxHp));
                const delta = Math.max(0, this.hp - targetShown);
                if (delta <= 0) {
                    return 0;
                }
                const safeDelta = Math.min(delta, this.hp - 1);
                if (safeDelta <= 0) {
                    return 0;
                }
                return origDamage.call(this, safeDelta, source, effect);
            };

            Pokemon.prototype.heal = function(d, source, effect) {
                if (!isBoss(this)) {
                    return origHeal.call(this, d, source, effect);
                }
                if (!this.hp) return false;
                d = this.battle ? this.battle.trunc(d) : Math.floor(d);
                if (isNaN(d) || d <= 0) return false;

                const st = globalThis.__lwb;
                if (st.hp >= st.maxHp) return false;
                // Cap boss self-healing to 1/2 base scale so Recover/Roost doesn't restore massive chunks
                const capped = Math.min(d, Math.max(1, Math.floor(this.maxhp / 2)));
                const before = st.hp;
                st.hp = Math.min(st.maxHp, st.hp + capped);
                const healed = st.hp - before;
                if (healed <= 0) return false;

                const targetShown = Math.min(this.maxhp, Math.max(1, Math.ceil((st.hp * this.maxhp) / st.maxHp)));
                const delta = Math.max(0, targetShown - this.hp);
                if (delta > 0) {
                    return origHeal.call(this, delta, source, effect);
                }
                return false;
            };

            Pokemon.prototype.sethp = function(d) {
                if (!isBoss(this)) {
                    return origSethp.call(this, d);
                }
                if (!this.hp) return 0;
                d = this.battle ? this.battle.trunc(d) : Math.floor(d);
                if (isNaN(d)) return 0;
                // Prevent Endeavor / Pain Split from slashing huge Boss HP pools
                if (d < this.hp) {
                    const maxAllowedDrop = Math.max(1, Math.floor(this.maxhp / 4));
                    const drop = Math.min(this.hp - d, maxAllowedDrop);
                    return -this.damage(drop, null, { id: 'sethp' });
                }
                return 0;
            };

            Pokemon.prototype.faint = function(source, effect) {
                if (isBoss(this) && globalThis.__lwb.hp > 0) {
                    // Block Perish Song / Destiny Bond / Explosion / Final Gambit / Memento instant KO
                    if (this.battle && this.battle.add) {
                        this.battle.add('-immune', this);
                    }
                    return 0;
                }
                return origFaint.call(this, source, effect);
            };

            globalThis.__lwbHookInstalled = true;
            return "OK";
        })();
        """;

    private ShowdownBossBridge() {}

    private static Context getContext() {
        try {
            ShowdownService svc = ShowdownService.Companion.getService();
            if (svc instanceof GraalShowdownService graal) {
                return graal.getContext();
            }
        } catch (Throwable t) {
            LOGGER.debug("Showdown context not ready yet: {}", t.getMessage());
        }
        return null;
    }

    public static boolean ensureInstalled() {
        if (installed) return true;
        Context ctx = getContext();
        if (ctx == null) return false;
        try {
            Value res = ctx.eval("js", HOOK_JS);
            String status = res != null ? res.asString() : "NULL";
            if ("OK".equals(status) || "ALREADY_INSTALLED".equals(status)) {
                installed = true;
                LOGGER.info("[LegendaryWorldBoss] Showdown Co-op Boss HP hook status: {}", status);
                return true;
            }
            LOGGER.error("[LegendaryWorldBoss] Showdown hook failed: {}", status);
        } catch (Throwable t) {
            LOGGER.error("[LegendaryWorldBoss] Exception installing Showdown hook", t);
        }
        return false;
    }

    /**
     * Registers or merges Boss UUIDs into the shared live Boss HP pool.
     * When a 2nd/3rd/4th friend joins the SAME active Boss, live HP & pending per-player damage are preserved!
     */
    public static void registerBossTarget(String bossId, Collection<String> uuids, int currentHp, int maxHp) {
        if (!ensureInstalled() || bossId == null) return;
        Context ctx = getContext();
        if (ctx == null) return;
        try {
            String safeBossId = bossId.replace("'", "");
            StringBuilder mergeJs = new StringBuilder();
            mergeJs.append("(function(){ var st = globalThis.__lwb; if(!st) return; ");
            mergeJs.append("if(st.bossId !== '").append(safeBossId).append("') { ");
            mergeJs.append("st.bossId = '").append(safeBossId).append("'; ");
            mergeJs.append("st.uuids = {}; ");
            mergeJs.append("st.hp = ").append(Math.max(0, currentHp)).append("; ");
            mergeJs.append("st.maxHp = ").append(Math.max(1, maxHp)).append("; ");
            mergeJs.append("st.dealtByPlayer = {}; ");
            mergeJs.append("} ");
            for (String id : uuids) {
                if (id == null || id.isEmpty()) continue;
                mergeJs.append("st.uuids['").append(id.replace("'", "")).append("'] = true; ");
            }
            mergeJs.append("})();");
            ctx.eval("js", mergeJs.toString());
        } catch (Throwable t) {
            LOGGER.error("[LegendaryWorldBoss] Failed to sync co-op boss state to Showdown", t);
        }
    }

    public static void clearActiveBossTarget() {
        if (!installed) return;
        Context ctx = getContext();
        if (ctx == null) return;
        try {
            ctx.eval("js", "if (globalThis.__lwb) { globalThis.__lwb.bossId = ''; globalThis.__lwb.uuids = {}; globalThis.__lwb.hp = 0; globalThis.__lwb.maxHp = 0; globalThis.__lwb.dealtByPlayer = {}; }");
        } catch (Throwable t) {
            LOGGER.debug("Failed to clear Showdown boss state: {}", t.getMessage());
        }
    }

    /**
     * Pulls shared Boss remaining HP and drains per-player damage deltas atomically on the server thread.
     */
    public static ProgressSnapshot pullProgress() {
        if (!installed) return null;
        Context ctx = getContext();
        if (ctx == null) return null;
        try {
            Value res = ctx.eval("js",
                "(function(){ var st = globalThis.__lwb; if(!st || !st.bossId) return null; "
                + "var out = [st.hp|0]; "
                + "var map = st.dealtByPlayer || {}; "
                + "for (var k in map) { if (Object.prototype.hasOwnProperty.call(map, k) && map[k] > 0) { out.push(String(k)); out.push(map[k]|0); } } "
                + "st.dealtByPlayer = {}; "
                + "return out; })()");
            if (res != null && !res.isNull() && res.hasArrayElements()) {
                long len = res.getArraySize();
                if (len < 1) return null;
                int hp = res.getArrayElement(0).asInt();
                Map<String, Integer> dealt = new LinkedHashMap<>();
                for (long i = 1; i + 1 < len; i += 2) {
                    String pid = res.getArrayElement(i).asString();
                    int dmg = res.getArrayElement(i + 1).asInt();
                    if (pid != null && dmg > 0) {
                        dealt.put(pid, dmg);
                    }
                }
                return new ProgressSnapshot(hp, dealt);
            }
        } catch (Throwable t) {
            LOGGER.debug("Failed to pull Showdown co-op boss progress: {}", t.getMessage());
        }
        return null;
    }
}
