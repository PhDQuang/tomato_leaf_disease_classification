package com.group7.tomatoleaf;

import android.graphics.Bitmap;

import java.util.List;

public final class AnalysisResult {
    public final Bitmap originalBitmap;
    public final Bitmap annotatedBitmap;
    public final AnalysisMode mode;
    public final List<Detection> detections;
    public final String note;

    public AnalysisResult(
            Bitmap originalBitmap,
            Bitmap annotatedBitmap,
            AnalysisMode mode,
            List<Detection> detections,
            String note
    ) {
        this.originalBitmap = originalBitmap;
        this.annotatedBitmap = annotatedBitmap;
        this.mode = mode;
        this.detections = detections;
        this.note = note;
    }
}
