package com.group7.tomatoleaf;

import android.app.Activity;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class ResultActivity extends Activity {
    public static final String EXTRA_RECORD_ID = "record_id";

    private final HistoryStore historyStore = new HistoryStore();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        String id = getIntent().getStringExtra(EXTRA_RECORD_ID);
        HistoryRecord record = historyStore.loadById(this, id);
        if (record == null) {
            showMissing();
        } else {
            showRecord(record);
        }
    }

    private void showRecord(HistoryRecord record) {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setBackgroundColor(Color.rgb(245, 247, 239));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));
        scrollView.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        Button back = new Button(this);
        back.setText("Quay lại");
        back.setAllCaps(false);
        back.setTextColor(Color.WHITE);
        back.setBackgroundColor(Color.rgb(46, 125, 50));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                finish();
            }
        });
        root.addView(back, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(46)
        ));

        TextView title = new TextView(this);
        title.setText("Kết quả phân tích");
        title.setTextColor(Color.rgb(21, 64, 38));
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, dp(16), 0, dp(8));
        root.addView(title);

        TextView meta = new TextView(this);
        meta.setText(dateFormat.format(new Date(record.timestamp))
                + "\n" + record.mode.getTitle()
                + "\n" + record.detections.size() + " vùng phát hiện"
                + "\n" + record.note);
        meta.setTextColor(Color.rgb(45, 65, 52));
        meta.setTextSize(14);
        meta.setPadding(0, 0, 0, dp(12));
        root.addView(meta);

        ImageView resultImage = new ImageView(this);
        resultImage.setAdjustViewBounds(true);
        resultImage.setScaleType(ImageView.ScaleType.FIT_CENTER);
        resultImage.setImageBitmap(BitmapFactory.decodeFile(record.resultPath));
        root.addView(resultImage, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        root.addView(new LegendView(this));
        setContentView(scrollView);
    }

    private void showMissing() {
        TextView textView = new TextView(this);
        textView.setText("Không tìm thấy kết quả.");
        textView.setGravity(android.view.Gravity.CENTER);
        textView.setTextSize(18);
        setContentView(textView);
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
