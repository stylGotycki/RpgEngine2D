package net.dp.rpg.game.script;

import com.badlogic.gdx.graphics.g2d.Sprite;
import java.util.HashMap;
import java.util.Map;
import net.dp.rpg.engine.core.Engine;
import net.dp.rpg.engine.core.EntityScript;
import net.dp.rpg.engine.dialogue.Dialogue;
import net.dp.rpg.engine.dialogue.DialogueLibrary;
import net.dp.rpg.game.dialogue.DialogueController;
import net.dp.rpg.game.event.NpcActionEvent;

public class NpcScript extends EntityScript {
  public static final String ACCEPT = "quest-accept";

  public static final String DECLINE = "quest-decline";

  public static final String REWARD = "quest-reward";

  public static final String TALK_CORRECT = "talk-correct";

  public static final String TALK_WRONG = "talk-wrong";

  private final NpcRole role;

  private final String dialogueId;

  private final String questId;

  private final Map<String, String> variables = new HashMap<>();

  private NpcState state = NpcState.OFFERING;

  private Sprite marker;

  private String locked;

  private boolean talkDone;

  public NpcScript(NpcRole role, String name, String dialogueId, String questId) {
    this.role = role;
    this.dialogueId = dialogueId;
    this.questId = questId;
    variables.put("name", name);
  }

  public NpcRole role() {
    return role;
  }

  public String questId() {
    return questId;
  }

  public NpcState state() {
    return state;
  }

  public String name() {
    return variables.get("name");
  }

  public void setVariable(String key, String value) {
    variables.put(key, value);
  }

  public void setMarker(Sprite marker) {
    this.marker = marker;
    refreshMarker();
  }

  public void lock(String line) {
    locked = line;
    refreshMarker();
  }

  public void unlock() {
    locked = null;
    refreshMarker();
  }

  public boolean isLocked() {
    return locked != null;
  }

  public boolean isTalkDone() {
    return talkDone;
  }

  public void complete() {
    if (state == NpcState.ACCEPTED || state == NpcState.OFFERING) {
      state = NpcState.COMPLETED;
      refreshMarker();
    }
  }

  public void talk(DialogueController dialogues, DialogueLibrary library) {
    String id = switch (role) {
      case TALK -> locked != null ? "talk.locked" : talkDone ? "talk.done" : dialogueId;
      case QUEST_GIVER -> switch (state) {
        case OFFERING -> dialogueId;
        case ACCEPTED -> "giver.waiting";
        case COMPLETED -> "giver.done";
        case REWARDED -> "giver.finished";
      };
    };
    Dialogue dialogue = library.get(id);

    variables.put("locked", locked == null ? "" : locked);
    dialogues.open(dialogue, variables, this::onAction);
  }

  private void onAction(String action) {
    if (TALK_CORRECT.equals(action)) {
      talkDone = true;
    } else if (ACCEPT.equals(action) && state == NpcState.OFFERING) {
      state = NpcState.ACCEPTED;
    } else if (REWARD.equals(action) && state == NpcState.COMPLETED) {
      state = NpcState.REWARDED;
    }
    refreshMarker();

    Engine.eventBus.publish(NpcActionEvent.class, e -> {
      e.questId = questId;
      e.action = action;
      e.npcName = name();
    });
  }

  private void refreshMarker() {
    if (marker != null) {
      boolean shown = role == NpcRole.QUEST_GIVER ? state == NpcState.OFFERING || state == NpcState.COMPLETED
          : questId != null && locked == null && !talkDone;
      marker.setAlpha(shown ? 1f : 0f);
    }
  }

  @Override
  public void update(float delta) {
  }
}
