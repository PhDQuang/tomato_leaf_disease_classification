package com.group7.tomatoleaf;

import android.graphics.Color;

public final class LabelPalette {
    private static final String[] LABELS = {
            "Early Blight",
            "Late Blight",
            "Leaf Miner",
            "Leaf Mold",
            "Mosaic Virus",
            "Septoria",
            "Spider Mites",
            "Yellow Leaf Curl Virus",
            "Healthy"
    };

    private static final int[] COLORS = {
            Color.rgb(214, 62, 57),
            Color.rgb(244, 143, 30),
            Color.rgb(42, 157, 143),
            Color.rgb(46, 125, 50),
            Color.rgb(123, 80, 164),
            Color.rgb(25, 118, 210),
            Color.rgb(233, 30, 99),
            Color.rgb(121, 85, 72),
            Color.rgb(76, 175, 80)
    };

    private LabelPalette() {
    }

    public static int size() {
        return LABELS.length;
    }

    public static String getLabel(int classId) {
        if (classId < 0 || classId >= LABELS.length) {
            return "Unknown";
        }
        return LABELS[classId];
    }

    public static int getColor(int classId) {
        if (classId < 0 || classId >= COLORS.length) {
            return Color.WHITE;
        }
        return COLORS[classId];
    }

    public static int getNumber(int classId) {
        return classId + 1;
    }
}
