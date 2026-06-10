package com.group7.tomatoleaf;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public final class HistoryActivity extends Activity {
    private final HistoryStore historyStore = new HistoryStore();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildUi();
    }

    private void buildUi() {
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
        title.setText("Kho ảnh đã phân tích");
        title.setTextColor(Color.rgb(21, 64, 38));
        title.setTextSize(22);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, dp(16), 0, dp(12));
        root.addView(title, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        List<HistoryRecord> records = historyStore.loadAll(this);
        if (records.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Chưa có ảnh nào trong kho.");
            empty.setTextSize(15);
            empty.setTextColor(Color.rgb(60, 75, 65));
            root.addView(empty, new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
        } else {
            for (HistoryRecord record : records) {
                root.addView(createRecordRow(record), new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                ));
            }
        }

        setContentView(scrollView);
    }

    private View createRecordRow(final HistoryRecord record) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(HistoryActivity.this, ResultActivity.class);
                intent.putExtra(ResultActivity.EXTRA_RECORD_ID, record.id);
                startActivity(intent);
            }
        });

        ImageView thumbnail = new ImageView(this);
        thumbnail.setScaleType(ImageView.ScaleType.CENTER_CROP);
        thumbnail.setBackgroundColor(Color.rgb(225, 230, 219));
        Bitmap bitmap = ImageUtils.decodeFileSample(record.resultPath, 260);
        thumbnail.setImageBitmap(bitmap);
        row.addView(thumbnail, new LinearLayout.LayoutParams(dp(86), dp(86)));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        texts.setPadding(dp(12), 0, 0, 0);
        row.addView(texts, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

        TextView time = new TextView(this);
        time.setText(dateFormat.format(new Date(record.timestamp)));
        time.setTextColor(Color.rgb(21, 64, 38));
        time.setTypeface(Typeface.DEFAULT_BOLD);
        time.setTextSize(15);
        texts.addView(time);

        TextView mode = new TextView(this);
        mode.setText(record.mode.getTitle());
        mode.setTextColor(Color.rgb(45, 65, 52));
        mode.setTextSize(14);
        texts.addView(mode);

        TextView count = new TextView(this);
        count.setText(record.detections.size() + " vùng phát hiện");
        count.setTextColor(Color.rgb(80, 95, 84));
        count.setTextSize(13);
        texts.addView(count);

        return row;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
