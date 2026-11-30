package net.dp.rpg.engine.floor.type.policy;

public sealed interface TypePolicy permits Exactly, AtMost, PerFloorChance, FillerWeight, Disabled, Expected {
}
