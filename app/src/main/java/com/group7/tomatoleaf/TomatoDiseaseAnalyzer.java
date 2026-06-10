package com.group7.tomatoleaf;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TomatoDiseaseAnalyzer {
    public static final int MODEL_SIZE = 640;

    private final YoloDetector detector;

    public TomatoDiseaseAnalyzer(YoloDetector detector) {
        this.detector = detector;
    }

    public AnalysisResult analyze(Bitmap sourceBitmap, AnalysisMode mode) {
        Bitmap original = ImageUtils.copyToArgb(sourceBitmap);
        List<Detection> detections = new ArrayList<>();

        if (detector.isReady()) {
            if (mode == AnalysisMode.MANY_LEAVES) {
                Rect[] tiles = buildQuadrants(original.getWidth(), original.getHeight());
                for (int i = 0; i < tiles.length; i++) {
                    detections.addAll(detectTile(original, tiles[i], i));
                }
            } else {
                Rect full = new Rect(0, 0, original.getWidth(), original.getHeight());
                detections.addAll(detectTile(original, full, -1));
            }
        }

        Bitmap annotated = original.copy(Bitmap.Config.ARGB_8888, true);
        drawAnnotations(annotated, detections, mode == AnalysisMode.MANY_LEAVES);

        String note = detector.isReady()
                ? "Đã phân tích bằng YOLO NCNN."
                : detector.getStatusMessage();

        return new AnalysisResult(original, annotated, mode, detections, note);
    }

    private List<Detection> detectTile(Bitmap source, Rect tile, int tileIndex) {
        Bitmap tileBitmap = Bitmap.createBitmap(source, tile.left, tile.top, tile.width(), tile.height());
        Bitmap input640 = Bitmap.createScaledBitmap(tileBitmap, MODEL_SIZE, MODEL_SIZE, true);
        if (tileBitmap != input640) {
            tileBitmap.recycle();
        }

        List<Detection> raw = detector.detect(input640);
        input640.recycle();

        List<Detection> mapped = new ArrayList<>(raw.size());
        float scaleX = tile.width() / (float) MODEL_SIZE;
        float scaleY = tile.height() / (float) MODEL_SIZE;
        for (Detection detection : raw) {
            RectF box = new RectF(
                    tile.left + detection.box.left * scaleX,
                    tile.top + detection.box.top * scaleY,
                    tile.left + detection.box.right * scaleX,
                    tile.top + detection.box.bottom * scaleY
            );
            mapped.add(new Detection(
                    detection.classId,
                    detection.label,
                    detection.confidence,
                    box,
                    tileIndex
            ));
        }
        return mapped;
    }

    private static Rect[] buildQuadrants(int width, int height) {
        int halfW = width / 2;
        int halfH = height / 2;
        return new Rect[]{
                new Rect(0, 0, halfW, halfH),
                new Rect(halfW, 0, width, halfH),
                new Rect(0, halfH, halfW, height),
                new Rect(halfW, halfH, width, height)
        };
    }

    private static void drawAnnotations(Bitmap bitmap, List<Detection> detections, boolean drawQuadrants) {
        Canvas canvas = new Canvas(bitmap);
        Paint boxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(Math.max(4, bitmap.getWidth() / 240f));

        Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(Math.max(28, bitmap.getWidth() / 28f));
        textPaint.setFakeBoldText(true);

        Paint fillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        fillPaint.setStyle(Paint.Style.FILL);

        if (drawQuadrants) {
            Paint gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            gridPaint.setColor(Color.argb(170, 255, 255, 255));
            gridPaint.setStrokeWidth(Math.max(3, bitmap.getWidth() / 260f));
            canvas.drawLine(bitmap.getWidth() / 2f, 0, bitmap.getWidth() / 2f, bitmap.getHeight(), gridPaint);
            canvas.drawLine(0, bitmap.getHeight() / 2f, bitmap.getWidth(), bitmap.getHeight() / 2f, gridPaint);
        }

        for (Detection detection : detections) {
            int color = LabelPalette.getColor(detection.classId);
            boxPaint.setColor(color);
            canvas.drawRect(detection.box, boxPaint);

            String label = String.format(
                    Locale.US,
                    "%d %s %.0f%%",
                    LabelPalette.getNumber(detection.classId),
                    detection.label,
                    detection.confidence * 100f
            );
            float padding = textPaint.getTextSize() * 0.25f;
            float textWidth = textPaint.measureText(label);
            float textHeight = textPaint.getTextSize() + padding * 2;
            float left = detection.box.left;
            float top = Math.max(0, detection.box.top - textHeight);
            RectF background = new RectF(left, top, left + textWidth + padding * 2, top + textHeight);

            fillPaint.setColor(color);
            canvas.drawRect(background, fillPaint);
            canvas.drawText(label, left + padding, top + textPaint.getTextSize() + padding * 0.2f, textPaint);
        }
    }
}
