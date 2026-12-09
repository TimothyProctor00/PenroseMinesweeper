package com.game.penrose.ui;


import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.HorizontalGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.Disposable;
import com.game.penrose.color.TilePalette;
import com.game.penrose.global.UITools;

public class ActiveGameHUD implements Disposable {
    private final Stage stage;
    private final TilePalette palette;
    public final HUDInfo hudInfo = new HUDInfo();
    private final Label timeLabel;
    private final Label mineInfo;
    private final String TAG = this.getClass().getSimpleName();

    public static class HUDInfo {
        public int flags = 0, mines = 0;
        public boolean gameStarted = false;
        public long startTime = 0;
        public Timer timer = new Timer();

        protected String getMineInfo() {
            return "" + (mines - flags) + "/" + mines;
        }

        protected String getTimePlayed() {

            if (gameStarted) {
                long t = timer.getTime();
                long h = TimeUnit.MILLISECONDS.toHours(t);
                long m = TimeUnit.MILLISECONDS.toMinutes(t) % 60;
                long s = TimeUnit.MILLISECONDS.toSeconds(t) % 60;
                // Time t = new Time(timer.getTime());
                // return t.toString();
                // return h + ":" + m + ":" + s;
                return String.format("%02d:%02d:%02d", h, m, s);
            }
            return "--:--:--";
        }

    }

    public static class Timer {
        private long t1;
        private ArrayList<Long> intervals = new ArrayList<>();
        private boolean started = false;
        private final String TAG = this.getClass().getSimpleName();

        public void start() {
            if (started)
                return;
            t1 = System.currentTimeMillis();
            // Gdx.app.log(TAG, "current time in millis: " + t1);
            started = true;
        }

        public void pause() {
            if (!started)
                return;
            intervals.add(System.currentTimeMillis() - t1);
            started = false;
        }

        private boolean b = false;

        public long getTime() {
            long result = 0;
            if (started) {
                result = System.currentTimeMillis() - t1;
            }
            for (Long interval : intervals) {
                result += interval;
            }
            if (!b) {
                b = true;
                // Gdx.app.log(TAG, "current time in millis: " + result);
            }

            return result;
        }

    }

    public ActiveGameHUD(Batch batch, TilePalette palette) {
        this.palette = palette;

        stage = new Stage(UITools.UI_VIEWPORT, UITools.UI_Batch);
        Table table = new Table(UITools.SKIN);
        table.align(Align.top);

        HorizontalGroup hGroup = new HorizontalGroup();
        hGroup.addActor(getSettingsButton());

        var mineCont = getLabel(""); // done twice to fix weird bug;
        mineCont = getLabel("Mines: 0/0");
        var timerCont = getLabel("Time: --:--:--");
        timeLabel = timerCont.getActor();
        mineInfo = mineCont.getActor();

        hGroup.addActor(timerCont);
        hGroup.addActor(mineCont);

        table.add(hGroup);
        table.setFillParent(true);
        stage.addActor(table);

    }

    public Stage getStage() {
        return stage;
    }

    private Container<Button> getSettingsButton() {
        var button = new Button(UITools.SKIN, "settings");
        // button.setColor(Helper.getComplement(palette.getBaseColor()));
        button.align(Align.center);

        // Container<Button> container = new Container<>(button);
        return UITools.putInContainer(button, 50, 50).align(Align.center).padTop(25);
    }

    private Container<Label> getLabel(String initText) {
        var label = new Label(initText, UITools.SKIN);
        label.getStyle().font = UITools.getFont(20);
        label.setAlignment(Align.center);
        // label.setColor(Helper.getComplement(palette.getBaseColor()));
        return UITools.putInContainer(label, 150, 50);
    }

    public void draw(float delta) {
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void dispose() {

        stage.dispose();
    }

    public void update() {
        timeLabel.setText("Time: " + hudInfo.getTimePlayed());
        mineInfo.setText("Mines: " + hudInfo.getMineInfo());
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }
}
