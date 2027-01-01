# Perception and world-lore foundation

This batch implements prompts 2–4 from the project specification.

## 2. Concealment and appraisal artefacts
- Seven concealment artefacts and five appraisal artefacts have stable registry IDs.
- Concealment can mask selected fields, spatial traces and causality traces.
- Appraisal compares detection power against concealment power and returns visible and hidden fields separately.
- Artefacts declare grade, cost/backlash or range and explicit limitations.
- The registry does not reveal target fields that the observer failed to detect.

## 3. Spiritual sense
- The scan helper caps range at 256 blocks and computes a simple fatigue cost from stage and range.
- Forbidden zones return no scan results.
- It accepts candidates supplied by the caller; it does not scan every entity or chunk each tick. A later gameplay integration should query only loaded entities in the bounded area and schedule scans on demand.

## 4. Regions and races
- 20 named regions and 25 race definitions are catalogued.
- Race records include lifespan, forms, bloodline, talent, cultivation, culture, diplomacy, strengths, weaknesses and evolution.
- Region records include dominant race, terrain, resources, ruling powers, danger and a history hook.
- Race/region data is lore metadata; it does not create Minecraft dimensions, mobs, AI, or settlements by itself.

## Integration status
TuTienVN initializes the Great Dao catalogue and reports the perception/world-lore catalogue sizes at startup. These are data and rules foundations, not yet complete in-world item registrations, GUI screens, entity AI or Forge event handlers.
