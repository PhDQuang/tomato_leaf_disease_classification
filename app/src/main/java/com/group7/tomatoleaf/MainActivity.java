package com.group7.tomatoleaf;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

public final class MainActivity extends Activity {
    private static final int REQUEST_CAMERA = 10;
    private static final int REQUEST_PICK_IMAGES = 20;

    private SquareCameraFrame cameraFrame;
    private CameraController cameraController;
    private RadioGroup modeGroup;
    private TextView statusView;
    private ImageView latestResultView;
    private TextView latestInfoView;

    private final AtomicInteger pendingJobs = new AtomicInteger(0);
    private final ExecutorService analysisExecutor = Executors.newSingleThreadExecutor();

    private TomatoDiseaseAnalyzer analyzer;
    private HistoryStore historyStore;
    private YoloDetector detector;
    private String latestRecordId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        detector = new NcnnYoloDetector(this);
        analyzer = new TomatoDiseaseAnalyzer(detector);
        historyStore = new HistoryStore();
        buildUi();
        updateStatus(detector.getStatusMessage());
        ensureCameraPermission();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (hasCameraPermission() && cameraController != null) {
            cameraController.start();
        }
    }

    @Override
    protected void onPause() {
        if (cameraController != null) {
            cameraController.stop();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        analysisExecutor.shutdownNow();
        super.onDestroy();
    }

    private void buildUi() {
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(false);
        scrollView.setBackgroundColor(Color.rgb(245, 247, 239));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(24));
        scrollView.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        TextView groupInfo = new TextView(this);
        groupInfo.setText("Nhóm 7:\nPhạm Đăng Quang 23110143\nTrần Đức Trường 23110164\nĐinh Lê Hoàng Danh 23110082");
        groupInfo.setTextColor(Color.rgb(21, 64, 38));
        groupInfo.setTextSize(15);
        groupInfo.setTypeface(Typeface.DEFAULT_BOLD);
        groupInfo.setGravity(Gravity.CENTER);
        root.addView(groupInfo, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        cameraFrame = new SquareCameraFrame(this);
        LinearLayout.LayoutParams cameraParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cameraParams.topMargin = dp(14);
        root.addView(cameraFrame, cameraParams);
        cameraController = new CameraController(this, cameraFrame.getTextureView());

        modeGroup = new RadioGroup(this);
        modeGroup.setOrientation(RadioGroup.HORIZONTAL);
        modeGroup.setGravity(Gravity.CENTER);
        modeGroup.setPadding(0, dp(10), 0, dp(4));
        RadioButton fewLeaves = createModeRadio(AnalysisMode.FEW_LEAVES.getTitle());
        RadioButton manyLeaves = createModeRadio(AnalysisMode.MANY_LEAVES.getTitle());
        fewLeaves.setId(View.generateViewId());
        manyLeaves.setId(View.generateViewId());
        modeGroup.addView(fewLeaves, new RadioGroup.LayoutParams(0, RadioGroup.LayoutParams.WRAP_CONTENT, 1));
        modeGroup.addView(manyLeaves, new RadioGroup.LayoutParams(0, RadioGroup.LayoutParams.WRAP_CONTENT, 1));
        modeGroup.check(fewLeaves.getId());
        root.addView(modeGroup, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER);
        root.addView(actions, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        Button captureButton = createButton("Chụp ảnh");
        captureButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                captureCurrentFrame();
            }
        });
        actions.addView(captureButton, actionButtonParams());

        Button pickButton = createButton("Chọn ảnh");
        pickButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                openImagePicker();
            }
        });
        actions.addView(pickButton, actionButtonParams());

        Button historyButton = createButton("Kho ảnh");
        historyButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(MainActivity.this, HistoryActivity.class));
            }
        });
        actions.addView(historyButton, actionButtonParams());

        statusView = new TextView(this);
        statusView.setTextColor(Color.rgb(52, 70, 58));
        statusView.setTextSize(14);
        statusView.setPadding(0, dp(10), 0, dp(8));
        root.addView(statusView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        latestInfoView = new TextView(this);
        latestInfoView.setTextColor(Color.rgb(21, 64, 38));
        latestInfoView.setTextSize(15);
        latestInfoView.setTypeface(Typeface.DEFAULT_BOLD);
        latestInfoView.setVisibility(View.GONE);
        root.addView(latestInfoView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        latestResultView = new ImageView(this);
        latestResultView.setAdjustViewBounds(true);
        latestResultView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        latestResultView.setBackgroundColor(Color.rgb(232, 236, 224));
        latestResultView.setVisibility(View.GONE);
        latestResultView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (latestRecordId != null) {
                    openResult(latestRecordId);
                }
            }
        });
        LinearLayout.LayoutParams latestParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        latestParams.topMargin = dp(8);
        root.addView(latestResultView, latestParams);

        root.addView(new LegendView(this), new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        setContentView(scrollView);
    }

    private RadioButton createModeRadio(String text) {
        RadioButton button = new RadioButton(this);
        button.setText(text);
        button.setTextSize(13);
        button.setTextColor(Color.rgb(25, 55, 38));
        button.setGravity(Gravity.CENTER);
        button.setSingleLine(false);
        return button;
    }

    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(13);
        button.setAllCaps(false);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.rgb(46, 125, 50));
        return button;
    }

    private LinearLayout.LayoutParams actionButtonParams() {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(48), 1);
        params.leftMargin = dp(4);
        params.rightMargin = dp(4);
        return params;
    }

    private void captureCurrentFrame() {
        if (!hasCameraPermission()) {
            ensureCameraPermission();
            return;
        }
        Bitmap bitmap = cameraFrame.captureBitmap();
        if (bitmap == null) {
            updateStatus("Camera chưa sẵn sàng, thử lại sau một chút.");
            return;
        }
        submitBitmap(bitmap);
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        startActivityForResult(intent, REQUEST_PICK_IMAGES);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PICK_IMAGES || resultCode != RESULT_OK || data == null) {
            return;
        }

        List<Uri> uris = new ArrayList<>();
        if (data.getClipData() != null) {
            for (int i = 0; i < data.getClipData().getItemCount(); i++) {
                uris.add(data.getClipData().getItemAt(i).getUri());
            }
        } else if (data.getData() != null) {
            uris.add(data.getData());
        }

        for (Uri uri : uris) {
            int flags = data.getFlags() & Intent.FLAG_GRANT_READ_URI_PERMISSION;
            try {
                getContentResolver().takePersistableUriPermission(uri, flags);
            } catch (SecurityException ignored) {
            }
            submitUri(uri);
        }
    }

    private void submitBitmap(final Bitmap bitmap) {
        final AnalysisMode mode = currentMode();
        int pending = pendingJobs.incrementAndGet();
        updateStatus("Đã thêm ảnh vào hàng đợi. Còn " + pending + " ảnh đang xử lý.");

        analysisExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    AnalysisResult result = analyzer.analyze(bitmap, mode);
                    final HistoryRecord record = historyStore.save(MainActivity.this, result);
                    showResult(record, result.annotatedBitmap);
                } catch (final IOException exception) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, exception.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                } finally {
                    finishOneJob();
                }
            }
        });
    }

    private void submitUri(final Uri uri) {
        final AnalysisMode mode = currentMode();
        int pending = pendingJobs.incrementAndGet();
        updateStatus("Đã thêm ảnh vào hàng đợi. Còn " + pending + " ảnh đang xử lý.");

        analysisExecutor.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    Bitmap bitmap = ImageUtils.decodeBitmapFromUri(MainActivity.this, uri, 1600);
                    AnalysisResult result = analyzer.analyze(bitmap, mode);
                    final HistoryRecord record = historyStore.save(MainActivity.this, result);
                    showResult(record, result.annotatedBitmap);
                } catch (final IOException exception) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Toast.makeText(MainActivity.this, exception.getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
                } finally {
                    finishOneJob();
                }
            }
        });
    }

    private void showResult(final HistoryRecord record, final Bitmap annotatedBitmap) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                latestRecordId = record.id;
                latestInfoView.setVisibility(View.VISIBLE);
                latestResultView.setVisibility(View.VISIBLE);
                latestInfoView.setText("Kết quả mới nhất: " + record.detections.size() + " vùng phát hiện");
                latestResultView.setImageBitmap(annotatedBitmap);
                updateStatus(record.note);
            }
        });
    }

    private void finishOneJob() {
        final int remaining = pendingJobs.decrementAndGet();
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (remaining > 0) {
                    updateStatus("Đang xử lý hàng đợi. Còn " + remaining + " ảnh.");
                } else {
                    updateStatus(detector.isReady() ? "Đã xử lý xong hàng đợi." : detector.getStatusMessage());
                }
            }
        });
    }

    private AnalysisMode currentMode() {
        int checkedId = modeGroup.getCheckedRadioButtonId();
        RadioButton checked = findViewById(checkedId);
        if (checked != null && AnalysisMode.MANY_LEAVES.getTitle().contentEquals(checked.getText())) {
            return AnalysisMode.MANY_LEAVES;
        }
        return AnalysisMode.FEW_LEAVES;
    }

    private void openResult(String recordId) {
        Intent intent = new Intent(this, ResultActivity.class);
        intent.putExtra(ResultActivity.EXTRA_RECORD_ID, recordId);
        startActivity(intent);
    }

    private void ensureCameraPermission() {
        if (!hasCameraPermission()) {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
        }
    }

    private boolean hasCameraPermission() {
        return checkSelfPermission(Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA
                && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED
                && cameraController != null) {
            cameraController.start();
        }
    }

    private void updateStatus(String message) {
        if (statusView != null) {
            statusView.setText(message);
        }
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
