package net.dp.rpg.engine.floor.io;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import net.dp.rpg.engine.tile.room.RoomCell;

final class FloorDocumentMigration {
  private FloorDocumentMigration() {
  }

  static FloorDocument toCurrent(FloorDocument document, List<String> warnings) {
    if (document.format() == FloorDocument.FORMAT) {
      return document;
    }

    if (document.format() == 1) {
      warnings.add("format 1 (rows counted downwards) converted to format %d".formatted(FloorDocument.FORMAT));

      return fromFormat1(document);
    }

    throw new IllegalArgumentException(
        "Floor format %d is not supported, expected 1 to %d".formatted(document.format(), FloorDocument.FORMAT));
  }

  private static FloorDocument fromFormat1(FloorDocument document) {
    FloorMirror mirror = FloorMirror.of(document);
    Map<String, String> anchors = new LinkedHashMap<>();
    List<RoomDoc> rooms = new ArrayList<>();

    for (RoomDoc room : document.rooms()) {
      List<RoomCell> cells = new ArrayList<>();

      Cells.read(room.cells()).forEach(cell -> cells.add(mirror.apply(cell)));

      String anchor = Cells.write(cells.stream().min(Cells.ROW_ORDER)
          .orElseThrow(() -> new NoSuchElementException("Room document lists no cells")));

      anchors.put(room.at(), anchor);
      rooms.add(
          new RoomDoc(anchor, Cells.write(cells), room.shape(), room.rot(), room.type(), room.phase(), room.quest()));
    }

    rooms.sort(Comparator.comparing(RoomDoc::at, FloorMirror::compareCells));

    List<DoorDoc> doors = new ArrayList<>();

    for (DoorDoc door : document.doors()) {
      doors.add(new DoorDoc(Cells.write(mirror.apply(Cells.read(door.at()))), door.dir(), door.type()));
    }

    doors.sort(Comparator.comparing(DoorDoc::at, FloorMirror::compareCells).thenComparing(DoorDoc::dir));

    List<QuestDoc> quests = new ArrayList<>();

    for (QuestDoc quest : document.quests()) {
      quests.add(new QuestDoc(quest.id(), renamed(quest.rooms(), anchors)));
    }

    StateDoc state = document.state() == null ? StateDoc.empty()
        : new StateDoc(renamed(document.state().visited(), anchors), renamed(document.state().cleared(), anchors),
            renamed(document.state().opened(), anchors));

    return new FloorDocument(FloorDocument.FORMAT, document.generator(), document.content(), document.archetype(),
        document.seed(), document.descriptor(), document.attempt(), document.settings(), document.preview(), rooms,
        doors, quests, state);
  }

  private static List<String> renamed(List<String> oldAnchors, Map<String, String> anchors) {
    return oldAnchors.stream().map(anchor -> anchors.getOrDefault(anchor, anchor)).toList();
  }

}
