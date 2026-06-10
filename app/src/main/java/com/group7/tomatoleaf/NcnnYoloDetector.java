package com.group7.tomatoleaf;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.RectF;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class NcnnYoloDetector implements YoloDetector {
    private static final String PARAM_ASSET = "yolo11_tomato.param";
    private static final String BIN_ASSET = "yolo11_tomato.bin";
    private static final int MODEL_SIZE = 640;

    private final boolean modelAssetsPresent;
    private final boolean nativeLoaded;
    private final boolean initialized;
    private final String statusMessage;

    public NcnnYoloDetector(Context context) {
        AssetManager assets = context.getAssets();
        modelAssetsPresent = assetExists(assets, PARAM_ASSET) && assetExists(assets, BIN_ASSET);

        boolean loaded = false;
        try {
            System.loadLibrary("tomato_yolo_ncnn");
            loaded = true;
        } catch (UnsatisfiedLinkError ignored) {
            loaded = false;
        }
        nativeLoaded = loaded;

        boolean initOk = false;
        String message;
        if (!modelAssetsPresent) {
            message = "Chưa có model NCNN trong assets.";
        } else if (!nativeLoaded) {
            message = "Đã có assets model, nhưng chưa có thư viện native tomato_yolo_ncnn.";
        } else {
            try {
                initOk = nativeInit(assets, PARAM_ASSET, BIN_ASSET, MODEL_SIZE, LabelPalette.size());
                message = initOk ? "Model YOLO NCNN đã sẵn sàng." : "Không thể khởi tạo model YOLO NCNN.";
            } catch (UnsatisfiedLinkError error) {
                initOk = false;
                message = "Native bridge chưa được triển khai đầy đủ.";
            }
        }
        initialized = initOk;
        statusMessage = message;
    }

    @Override
    public boolean isReady() {
        return initialized;
    }

    @Override
    public String getStatusMessage() {
        return statusMessage;
    }

    @Override
    public List<Detection> detect(Bitmap input640) {
        if (!initialized || input640 == null) {
            return Collections.emptyList();
        }

        float[] raw;
        try {
            raw = nativeDetect(input640);
        } catch (UnsatisfiedLinkError error) {
            return Collections.emptyList();
        }

        if (raw == null || raw.length < 6) {
            return Collections.emptyList();
        }

        List<Detection> detections = new ArrayList<>();
        for (int i = 0; i + 5 < raw.length; i += 6) {
            int classId = Math.round(raw[i]);
            float confidence = raw[i + 1];
            RectF box = new RectF(
                    clamp(raw[i + 2], 0, MODEL_SIZE),
                    clamp(raw[i + 3], 0, MODEL_SIZE),
                    clamp(raw[i + 4], 0, MODEL_SIZE),
                    clamp(raw[i + 5], 0, MODEL_SIZE)
            );
            if (confidence > 0 && box.width() > 1 && box.height() > 1) {
                detections.add(new Detection(
                        classId,
                        LabelPalette.getLabel(classId),
                        confidence,
                        box,
                        -1
                ));
            }
        }
        return detections;
    }

    private static boolean assetExists(AssetManager assets, String name) {
        try (InputStream ignored = assets.open(name)) {
            return true;
        } catch (IOException ignored) {
            return false;
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    private static native boolean nativeInit(
            AssetManager assetManager,
            String paramAsset,
            String binAsset,
            int inputSize,
            int numClasses
    );

    private static native float[] nativeDetect(Bitmap bitmap640);
}
