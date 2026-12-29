package com.skillissuelingo.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

/**
 * Starting-point picker for learners who already know Norwegian.
 * Picking a lesson unlocks everything up to it (progress is never taken away),
 * so an advanced user can jump straight in and still work backwards.
 */
public class StartPickerActivity extends Activity {

    private ProgressStore store;
    private boolean dark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new ProgressStore(this);
        dark = store.isDark();
        getWindow().setStatusBarColor(Ui.bg(dark));

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Ui.bg(dark));
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(Ui.dp(this, 16), Ui.statusBarHeight(this) + Ui.dp(this, 18),
                Ui.dp(this, 16), Ui.dp(this, 28));

        TextView title = Ui.label(this, dark, "Pick your starting point", 26, Ui.text(dark), true);
        TextView sub = Ui.label(this, dark,
                "Velg et startpunkt. Already speak some Norwegian? Skip ahead — "
                        + "picking a lesson unlocks it and everything before it. "
                        + "You can always go back and do the earlier lessons too.",
                15, Ui.muted(dark), false);
        Ui.margins(sub, this, 0, 8, 0, 16);
        root.addView(title);
        root.addView(sub);

        // Level presets
        TextView presetsLabel = Ui.label(this, dark, "BY LEVEL", 13, Ui.muted(dark), true);
        Ui.margins(presetsLabel, this, 0, 4, 0, 8);
        root.addView(presetsLabel);

        addPreset(root, "Beginner — start from the very beginning", 0, Ui.GREEN);
        addPreset(root, "Elementary — skip Unit 1 (greetings)", 3, Ui.BLUE);
        addPreset(root, "Intermediate — start at Unit 3 (gudstjeneste)", 6, Color.parseColor("#CE82FF"));
        addPreset(root, "Advanced — start at Unit 4 (everyday phrases)", 9, Color.parseColor("#FF9600"));
        addPreset(root, "Episode 3122 — jump to Unit 5 (åpningsmøtet)", 12, Color.parseColor("#FF4B8A"));

        // Every lesson, individually
        TextView allLabel = Ui.label(this, dark, "OR PICK ANY LESSON", 13, Ui.muted(dark), true);
        Ui.margins(allLabel, this, 0, 20, 0, 8);
        root.addView(allLabel);

        int flat = 0;
        for (Curriculum.Unit unit : Curriculum.UNITS) {
            TextView uh = Ui.label(this, dark, unit.title, 15, Color.parseColor(unit.color), true);
            Ui.margins(uh, this, 0, 12, 0, 6);
            root.addView(uh);
            for (Curriculum.Lesson lesson : unit.lessons) {
                final int idx = flat;
                final String lessonTitle = lesson.title;
                Button b = new Button(this);
                String state = store.isDone(lesson.id) ? "  ✓ done" : "";
                b.setText(lessonTitle + "  ·  lesson " + (idx + 1) + state);
                b.setTextSize(15);
                b.setTextColor(Ui.text(dark));
                b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
                b.setAllCaps(false);
                b.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 14)));
                b.setOnClickListener(v -> choose(idx));
                Ui.margins(b, this, 0, 0, 0, 8);
                root.addView(b);
                flat++;
            }
        }

        Button cancel = new Button(this);
        cancel.setText("Cancel");
        cancel.setTextColor(Ui.muted(dark));
        cancel.setAllCaps(false);
        cancel.setBackground(Ui.rounded(Ui.card2(dark), Ui.line(dark), Ui.dp(this, 14)));
        Ui.margins(cancel, this, 0, 16, 0, 0);
        cancel.setOnClickListener(v -> finish());
        root.addView(cancel);

        scroll.addView(root);
        setContentView(scroll);
    }

    private void addPreset(LinearLayout root, String text, int flatIndex, int color) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        b.setTextColor(Color.WHITE);
        b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        b.setAllCaps(false);
        b.setBackground(Ui.rounded(color, 0, Ui.dp(this, 16)));
        b.setOnClickListener(v -> choose(flatIndex));
        Ui.margins(b, this, 0, 0, 0, 10);
        root.addView(b);
    }

    private void choose(int flatIndex) {
        store.pickStartingPoint(flatIndex);
        if (store.getHearts() <= 0) store.setHearts(5);
        store.touchStreak();
        finish();
    }
}
