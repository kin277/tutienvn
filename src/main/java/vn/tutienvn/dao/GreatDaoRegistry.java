package vn.tutienvn.dao;

import com.google.gson.JsonArray;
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

/** Loads and validates the bundled Great Dao catalogue. */
public final class GreatDaoRegistry {
    public static final int EXPECTED_COUNT = 3_000;
    public static final String RESOURCE = "/data/tutienvn/daos/great_daos.json";
    private final List<GreatDaoDefinition> daos;

    private GreatDaoRegistry(List<GreatDaoDefinition> daos) { this.daos = List.copyOf(daos); }

    public static GreatDaoRegistry load() throws IOException {
        try (InputStream stream = GreatDaoRegistry.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) throw new IOException("Missing Great Dao data resource: " + RESOURCE);
            JsonObject root = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            int expected = root.get("expected_count").getAsInt();
            JsonArray entries = root.getAsJsonArray("daos");
            List<GreatDaoDefinition> result = new ArrayList<>(entries.size());
            for (JsonElement element : entries) result.add(parse(element.getAsJsonObject()));
            validate(result, expected);
            return new GreatDaoRegistry(result);
        } catch (IllegalStateException | ClassCastException | NullPointerException ex) {
            throw new IOException("Invalid Great Dao JSON structure", ex);
        }
    }

    private static GreatDaoDefinition parse(JsonObject o) {
        return new GreatDaoDefinition(
                str(o,"id"), str(o,"name"), str(o,"group"), str(o,"grade"), str(o,"branch"),
                str(o,"core_law"), str(o,"rarity"), str(o,"comprehension"), strings(o,"resources"),
                strings(o,"techniques"), strings(o,"skills"), str(o,"combat_effects"),
                strings(o,"synergies"), strings(o,"counters"), str(o,"evolution"),
                str(o,"limits"), str(o,"plane_law"), str(o,"status"), str(o,"path"));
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
        Set<String> ids = new HashSet<>();
        Set<String> names = new HashSet<>();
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
            for (String related : dao.synergies()) if (!ids.contains(related)) throw new IOException("Unknown synergy " + related + " in " + dao.id());
            for (String related : dao.counters()) if (!ids.contains(related)) throw new IOException("Unknown counter " + related + " in " + dao.id());
        }
    }

    private static boolean blank(String value) { return value == null || value.isBlank(); }
    public List<GreatDaoDefinition> all() { return daos; }
    public int size() { return daos.size(); }
    public List<GreatDaoDefinition> byGroup(String group) { return daos.stream().filter(d -> d.group().equalsIgnoreCase(group)).toList(); }
    public List<GreatDaoDefinition> byGrade(String grade) { return daos.stream().filter(d -> d.grade().equalsIgnoreCase(grade)).toList(); }
    public GreatDaoDefinition find(String id) { return daos.stream().filter(d -> d.id().equals(id)).findFirst().orElse(null); }
}
