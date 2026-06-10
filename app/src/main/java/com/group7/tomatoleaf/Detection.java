package com.group7.tomatoleaf;

import android.graphics.RectF;

import org.json.JSONException;
import org.json.JSONObject;

public final class Detection {
    public final int classId;
    public final String label;
    public final float confidence;
    public final RectF box;
    public final int tileIndex;

    public Detection(int classId, String label, float confidence, RectF box, int tileIndex) {
        this.classId = classId;
        this.label = label;
        this.confidence = confidence;
        this.box = new RectF(box);
        this.tileIndex = tileIndex;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject object = new JSONObject();
        object.put("classId", classId);
        object.put("label", label);
        object.put("confidence", confidence);
        object.put("left", box.left);
        object.put("top", box.top);
        object.put("right", box.right);
        object.put("bottom", box.bottom);
        object.put("tileIndex", tileIndex);
        return object;
    }

    public static Detection fromJson(JSONObject object) throws JSONException {
        RectF box = new RectF(
                (float) object.optDouble("left", 0),
                (float) object.optDouble("top", 0),
                (float) object.optDouble("right", 0),
                (float) object.optDouble("bottom", 0)
        );
        int classId = object.optInt("classId", 0);
        return new Detection(
                classId,
                object.optString("label", LabelPalette.getLabel(classId)),
                (float) object.optDouble("confidence", 0),
                box,
                object.optInt("tileIndex", -1)
        );
    }
}
