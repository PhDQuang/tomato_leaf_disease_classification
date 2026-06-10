package com.group7.tomatoleaf;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class LegendView extends LinearLayout {
    public LegendView(Context context) {
        super(context);
        setOrientation(VERTICAL);
        setPadding(0, dp(8), 0, dp(8));

        TextView title = new TextView(context);
        title.setText("Chú thích label");
        title.setTextColor(Color.rgb(25, 55, 38));
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setTextSize(15);
        addView(title, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));

        for (int i = 0; i < LabelPalette.size(); i++) {
            addView(createRow(context, i), new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
        }
    }

    private View createRow(Context context, int classId) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(5), 0, dp(5));

        TextView badge = new TextView(context);
        badge.setText(String.valueOf(LabelPalette.getNumber(classId)));
        badge.setGravity(Gravity.CENTER);
        badge.setTextColor(Color.WHITE);
        badge.setTypeface(Typeface.DEFAULT_BOLD);
        badge.setTextSize(12);
        badge.setBackgroundColor(LabelPalette.getColor(classId));
        row.addView(badge, new LayoutParams(dp(26), dp(24)));

        TextView label = new TextView(context);
        label.setText(LabelPalette.getLabel(classId));
        label.setTextColor(Color.rgb(28, 45, 35));
        label.setTextSize(14);
        LayoutParams labelParams = new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1);
        labelParams.leftMargin = dp(10);
        row.addView(label, labelParams);

        return row;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
