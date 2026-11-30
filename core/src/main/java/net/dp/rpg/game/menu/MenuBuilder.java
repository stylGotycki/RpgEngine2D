package net.dp.rpg.game.menu;

import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import net.dp.rpg.engine.core.EngineServices;
import net.dp.rpg.engine.core.Gui;
import net.dp.rpg.engine.core.Scene;

public class MenuBuilder {
  public void build(EngineServices engine, Scene scene) {
    Skin guiSkin = engine.getAssetManager().get("skins/default/default.json");
    ParticleEffect buttonParticle = engine.getAssetManager().get("particles/button_dust.p");
    ParticleEffect backgroundParticle = engine.getAssetManager().get("particles/menu_dust.p");

    Gui gui = scene.getGui();
    Table mainTable = gui.getMainTable();
    Stack mainStack = new MenuParticles(backgroundParticle);
    Table guiTable = new Table();

    guiTable.setFillParent(true);

    mainTable.add(mainStack).expand().fill();
    mainStack.add(guiTable);

    Label title = new Label("THE DUNGEON", guiSkin);

    ButtonTable buttonTable = new ButtonTable(engine, guiSkin, buttonParticle);

    guiTable.add(title).expandY().pad(90);
    guiTable.row();
    guiTable.add(buttonTable).expandY().top();

    scene.setSceneScript(new MenuScript(buttonTable));
  }
}
