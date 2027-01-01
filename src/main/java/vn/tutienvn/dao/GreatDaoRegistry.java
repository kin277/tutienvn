package vn.tutienvn.dao;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Loads and validates the bundled 30-file, 3,000-entry Great Dao catalogue. */
public final class GreatDaoRegistry {
    public static final int EXPECTED_COUNT = 3_000;
    private static final String ROOT = "/data/tutienvn/daos/";
    private static final String[] GROUP_FILES = {
            "01_elemental.json", "02_yinyang.json", "03_life_death.json",
            "04_reincarnation.json", "05_karma.json", "06_time.json", "07_space.json",
            "08_sword.json", "09_weapon.json", "10_elemental_ext.json", "11_blood.json",
            "12_devour.json", "13_body.json", "14_soul.json", "15_mind_dream.json",
            "16_formation.json", "17_alchemy.json", "18_craft.json", "19_talisman.json",
            "20_beast.json", "21_dragon_phoenix.json", "22_demon.json", "23_void.json",
            "24_chaos.json", "25_destruction.json", "26_creation.json", "27_heaven.json",
            "28_origin.json", "29_eternity.json", "30_transcendence.json"
    };

    private final List<GreatDaoDefinition> daos;
    private GreatDaoRegistry(List<GreatDaoDefinition> daos) { this.daos = List.copyOf(daos); }

    public static GreatDaoRegistry load() throws IOException {
        List<GreatDaoDefinition> result = new ArrayList<>(EXPECTED_COUNT);
        for (String file : GROUP_FILES) {
            try (InputStream stream = GreatDaoRegistry.class.getResourceAsStream(ROOT + file)) {
                if (stream == null) throw new IOException("Missing Great Dao resource: " + file);
                JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                for (JsonElement entry : root.getAsJsonArray("daos")) result.add(parse(entry.getAsJsonObject()));
            } catch (IllegalStateException | ClassCastException | NullPointerException ex) {
                throw new IOException("Invalid Great Dao JSON structure in " + file, ex);
            }
        }
        validate(result, EXPECTED_COUNT);
        return new GreatDaoRegistry(result);
    }

    private static GreatDaoDefinition parse(JsonObject o) {
        return new GreatDaoDefinition(str(o,"id"), str(o,"name"), str(o,"group"), str(o,"grade"),
                str(o,"branch"), str(o,"core_law"), str(o,"rarity"), str(o,"comprehension"),
                strings(o,"resources"), strings(o,"techniques"), strings(o,"skills"),
                str(o,"combat_effects"), strings(o,"synergies"), strings(o,"counters"),
                str(o,"evolution"), str(o,"limits"), str(o,"plane_law"), str(o,"status"), str(o,"path"));
    }

    private static String str(JsonObject o, String key) { return o.get(key).getAsString(); }
    private static List<String> strings(JsonObject o, String key) {
        List<String> values = new ArrayList<>();
        for (JsonElement e : o.getAsJsonArray(key)) values.add(e.getAsString());
        return List.copyOf(values);
    }

    public static void validate(List<GreatDaoDefinition> entries, int expected) throws IOException {
        if (expected != EXPECTED_COUNT) throw new IOException("Catalogue expected_count must be " + EXPECTED_COUNT);
        if (entries.size() != expected) throw new IOException("Expected " + expected + " Great Daos, found " + entries.size());
        Set<String> ids = new HashSet<>(), names = new HashSet<>();
        for (GreatDaoDefinition dao : entries) {
            if (dao == null) throw new IOException("Null Great Dao entry");
            if (blank(dao.id()) || !ids.add(dao.id())) throw new IOException("Missing or duplicate Great Dao id: " + dao.id());
            if (blank(dao.name()) || !names.add(dao.name())) throw new IOException("Missing or duplicate Great Dao name: " + dao.name());
            if (blank(dao.group()) || blank(dao.grade()) || blank(dao.branch()) || blank(dao.coreLaw())
                    || blank(dao.rarity()) || blank(dao.comprehension()) || blank(dao.combatEffects())
                    || blank(dao.evolution()) || blank(dao.limits()) || blank(dao.planeLaw())
                    || blank(dao.status()) || blank(dao.path())) throw new IOException("Incomplete Great Dao: " + dao.id());
            if (dao.resources().isEmpty() || dao.techniques().isEmpty() || dao.skills().isEmpty())
                throw new IOException("Missing resources, techniques or skills for " + dao.id());
            if (dao.synergies().contains(dao.id()) || dao.counters().contains(dao.id()))
                throw new IOException("Self-referential relationship for " + dao.id());
        }
        for (GreatDaoDefinition dao : entries) {
            for (String related : dao.synergies()) {
                if (!resolvesRelationship(related, ids))
                    throw new IOException("Unknown synergy " + related + " in " + dao.id());
            }
            for (String related : dao.counters()) {
                if (!resolvesRelationship(related, ids))
                    throw new IOException("Unknown counter " + related + " in " + dao.id());
            }
        }
    }

    /**
     * Relationship data may name either one concrete Dao ID or a group alias.
     * A group alias (for example tutienvn:yinyang) resolves to entries whose
     * IDs start with that alias followed by the underscore and numeric suffix.
     */
    private static boolean resolvesRelationship(String related, Set<String> ids) {
        if (blank(related)) return false;
        if (ids.contains(related)) return true;
        String groupPrefix = related + "_";
        return ids.stream().anyMatch(id -> id.startsWith(groupPrefix));
    }

    private static boolean blank(String value) { return value == null || value.isBlank(); }
    public List<GreatDaoDefinition> all() { return daos; }
    public int size() { return daos.size(); }
    public List<GreatDaoDefinition> byGroup(String group) { return daos.stream().filter(d -> d.group().equalsIgnoreCase(group)).toList(); }
    public List<GreatDaoDefinition> byGrade(String grade) { return daos.stream().filter(d -> d.grade().equalsIgnoreCase(grade)).toList(); }
    public GreatDaoDefinition find(String id) { return daos.stream().filter(d -> d.id().equals(id)).findFirst().orElse(null); }
}
