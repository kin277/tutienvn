# Progression foundation — prompt sections 5–7

This change adds a validated, code-level catalogue for the 18 plane-specific rank systems and the item taxonomy.

## Section 5: plane-specific cultivation ranks

`ProgressionCatalog.Plane` contains the 18 planes and the rank names specified by the design prompt. A rank is represented by `PlaneRank`, pairing a plane-local rank index with one of four minor stages: Sơ Kỳ, Trung Kỳ, Hậu Kỳ, and Đại Viên Mãn. The API intentionally does not assume that equal-looking rank indices across different planes mean equal power.

## Section 6: cross-plane power comparison

`PowerProfile` captures the dimensions required by the prompt: plane-local rank, cultivation, foundation, bloodline, physique, technique, law, skill, equipment, formation, counter bonus, and plane affinity. `estimatePower` provides a deterministic comparison estimate with a destination-plane pressure penalty. This is a balancing baseline, not a combat simulator or a guarantee of who wins: combat execution, AI, damage, resistances, and real dimension environmental effects remain future implementation work.

`planePressure` exposes the baseline for each plane. `canUseInPlane` provides an initial compatibility check for items entering a plane; it is a rule hook and is not yet connected to item instances or gameplay events.

## Section 7: item grades and equipment taxonomy

The catalogue includes all 18 requested item grades, each paired with the four quality levels (Sơ/Trung/Thượng/Cực Phẩm), all 15 weapon categories, and all nine equipment slots. `ItemRating.powerValue` gives a stable numeric value for balancing and comparison.

## Validation and boundaries

The catalogue validates its expected counts at class initialization. The mod startup logs the number of planes, grades, weapon types, and slots loaded.

This is the data/rules foundation for sections 5–7. It does **not** yet register 18 playable dimensions, implement 18 independent world generators, spawn bosses/NPCs, create actual weapon Item classes, or implement forging/evolution/awakening. Those are separate gameplay milestones and must not be represented as completed by this catalogue.
