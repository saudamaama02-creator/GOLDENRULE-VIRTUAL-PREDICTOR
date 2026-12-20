package com.goldenrule.predictor;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;

public class MainActivity extends Activity {

    int gold = Color.rgb(212, 175, 55);
    int black = Color.rgb(12, 12, 16);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setPadding(24, 35, 24, 24);
        screen.setBackgroundColor(black);

        TextView title = new TextView(this);
        title.setText("GOLDENRULE");
        title.setTextColor(gold);
        title.setTextSize(30);
        title.setGravity(Gravity.CENTER);
        title.setTypeface(null, 1);
        screen.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("VIRTUAL PREDICTOR  |  V1.0");
        subtitle.setTextColor(Color.WHITE);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 8, 0, 30);
        screen.addView(subtitle);

        addSection(screen, "LIVE VISION AI",
                "Watch and analyse virtual football games.");

        addSection(screen, "IMAGE LEARNING",
                "Upload screenshots of matches and results.");

        addSection(screen, "MATCH ANALYSIS",
                "Analyse historical results from leagues 10839 and 10840.");

        addSection(screen, "PREDICTION CENTRE",
                "Review possible selections and uncertainty.");

        TextView status = new TextView(this);
        status.setText("SYSTEM STATUS: INITIALISING");
        status.setTextColor(gold);
        status.setGravity(Gravity.CENTER);
        status.setPadding(0, 30, 0, 0);
        screen.addView(status);

        setContentView(screen);
    }

    private void addSection(LinearLayout screen, String heading,
                            String description) {
        TextView item = new TextView(this);
        item.setText(heading + "\n" + description);
        item.setTextColor(Color.WHITE);
        item.setTextSize(16);
        item.setPadding(18, 20, 18, 20);
        item.setBackgroundColor(Color.rgb(32, 32, 38));

        LinearLayout.LayoutParams params =
            new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 8, 0, 8);
        screen.addView(item, params);
    }
}
