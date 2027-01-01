package vn.tutienvn.dao;

import java.util.List;

/** Immutable data definition for one registered Great Dao. */
public record GreatDaoDefinition(
        String id, String name, String group, String grade, String branch,
        String coreLaw, String rarity, String comprehension,
        List<String> resources, List<String> techniques, List<String> skills,
        String combatEffects, List<String> synergies, List<String> counters,
        String evolution, String limits, String planeLaw, String status, String path
) {}
