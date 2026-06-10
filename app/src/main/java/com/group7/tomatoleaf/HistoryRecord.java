package com.group7.tomatoleaf;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class HistoryRecord {
    public final String id;
    public final long timestamp;
    public final String originalPath;
    public final String resultPath;
    public final AnalysisMode mode;
    public final List<Detection> detections;
    public final String note;

    public HistoryRecord(
            String id,
            long timestamp,
            String originalPath,
            String resultPath,
            AnalysisMode mode,
            List<Detection> detections,
            String note
    ) {
        this.id = id;
        this.timestamp = timestamp;
        this.originalPath = originalPath;
        this.resultPath = resultPath;
        this.mode = mode;
        this.detections = detections;
        this.note = note;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject object = new JSONObject();
        object.put("id", id);
        object.put("timestamp", timestamp);
        object.put("originalPath", originalPath);
        object.put("resultPath", resultPath);
        object.put("mode", mode.name());
        object.put("note", note);

        JSONArray detectionArray = new JSONArray();
        for (Detection detection : detections) {
            detectionArray.put(detection.toJson());
        }
        object.put("detections", detectionArray);
        return object;
    }

    public static HistoryRecord fromJson(JSONObject object) throws JSONException {
        JSONArray detectionArray = object.optJSONArray("detections");
        List<Detection> detections = new ArrayList<>();
        if (detectionArray != null) {
            for (int i = 0; i < detectionArray.length(); i++) {
                detections.add(Detection.fromJson(detectionArray.getJSONObject(i)));
            }
        }
        return new HistoryRecord(
                object.optString("id"),
                object.optLong("timestamp"),
                object.optString("originalPath"),
                object.optString("resultPath"),
                AnalysisMode.fromName(object.optString("mode")),
                detections,
                object.optString("note")
        );
    }
}
