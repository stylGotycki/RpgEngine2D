package net.dp.rpg.game.hud;

import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import net.dp.rpg.engine.core.Engine;
import net.dp.rpg.engine.gui.ChangeAction;
import net.dp.rpg.game.event.SkillPointUsedEvent;
import net.dp.rpg.game.item.SkillType;

public class SkillField extends ImageButton {
  int skillLevel;
  SkillType skillType;
  SkillField parent;

  public SkillField(Skin skin, SkillType skillType, int skillLevel, SkillField parent) {
    super(skin, "skill-" + skillType.getColorString());

    this.skillType = skillType;
    this.skillLevel = skillLevel;
    this.parent = parent;

    getImageCell().expand().fill();

    addListener(new ChangeAction(actor -> {
      actor.setTouchable(Touchable.disabled);
      Engine.eventBus.publish(SkillPointUsedEvent.class, e -> {
        e.level = skillLevel;
        e.skillType = skillType;
      });
    }));
  }

  public void updateState(int availablePoints) {
    if (!isChecked() && (parent == null || parent.isChecked()) && availablePoints > 0) {
      this.setTouchable(Touchable.enabled);
    } else {
      this.setTouchable(Touchable.disabled);
    }
  }
}
