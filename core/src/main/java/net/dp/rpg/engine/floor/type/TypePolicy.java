package net.dp.rpg.engine.floor.type;

public sealed interface TypePolicy permits Exactly, AtMost, PerFloorChance, FillerWeight, Disabled, Expected {
}
