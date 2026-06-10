package com.group7.tomatoleaf;

public enum AnalysisMode {
    FEW_LEAVES("có ít lá trong ảnh"),
    MANY_LEAVES("có nhiều lá trong ảnh");

    private final String title;

    AnalysisMode(String title) {
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public static AnalysisMode fromName(String value) {
        for (AnalysisMode mode : values()) {
            if (mode.name().equals(value)) {
                return mode;
            }
        }
        return FEW_LEAVES;
    }
}
