package net.dp.rpg.engine.floor.phase;

import java.util.List;
import net.dp.rpg.engine.floor.type.RoomType;

public record RetrospectiveResult(List<RoomType> assigned, int relocated) {
}
