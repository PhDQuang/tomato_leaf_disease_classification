package com.group7.tomatoleaf;

import android.graphics.Bitmap;

import java.util.List;

public interface YoloDetector {
    boolean isReady();

    String getStatusMessage();

    List<Detection> detect(Bitmap input640);
}
