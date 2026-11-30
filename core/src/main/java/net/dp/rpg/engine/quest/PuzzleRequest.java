package net.dp.rpg.engine.quest;

import net.dp.rpg.engine.puzzle.PuzzleKind;

public record PuzzleRequest(String questId, PuzzleKind kind) {
}
