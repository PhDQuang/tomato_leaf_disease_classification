package com.group7.tomatoleaf;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class HistoryStore {
    private static final String HISTORY_FILE = "history.json";

    public synchronized HistoryRecord save(Context context, AnalysisResult result) throws IOException {
        long now = System.currentTimeMillis();
        String id = String.format(Locale.US, "%d", now);
        File analysisDir = ImageUtils.getAnalysisDir(context);
        File originalFile = new File(analysisDir, "original_" + id + ".jpg");
        File resultFile = new File(analysisDir, "result_" + id + ".jpg");

        ImageUtils.saveJpeg(result.originalBitmap, originalFile, 88);
        ImageUtils.saveJpeg(result.annotatedBitmap, resultFile, 90);

        HistoryRecord record = new HistoryRecord(
                id,
                now,
                originalFile.getAbsolutePath(),
                resultFile.getAbsolutePath(),
                result.mode,
                result.detections,
                result.note
        );

        List<HistoryRecord> records = loadAll(context);
        records.add(record);
        writeAll(context, records);
        return record;
    }

    public synchronized List<HistoryRecord> loadAll(Context context) {
        File file = getHistoryFile(context);
        if (!file.exists()) {
            return new ArrayList<>();
        }
        try {
            byte[] bytes = readBytes(file);
            JSONArray array = new JSONArray(new String(bytes, StandardCharsets.UTF_8));
            List<HistoryRecord> records = new ArrayList<>();
            for (int i = 0; i < array.length(); i++) {
                records.add(HistoryRecord.fromJson(array.getJSONObject(i)));
            }
            Collections.sort(records, new Comparator<HistoryRecord>() {
                @Override
                public int compare(HistoryRecord left, HistoryRecord right) {
                    return Long.compare(right.timestamp, left.timestamp);
                }
            });
            return records;
        } catch (IOException | JSONException ignored) {
            return new ArrayList<>();
        }
    }

    public synchronized HistoryRecord loadById(Context context, String id) {
        for (HistoryRecord record : loadAll(context)) {
            if (record.id.equals(id)) {
                return record;
            }
        }
        return null;
    }

    private void writeAll(Context context, List<HistoryRecord> records) throws IOException {
        JSONArray array = new JSONArray();
        try {
            for (HistoryRecord record : records) {
                array.put(record.toJson());
            }
        } catch (JSONException exception) {
            throw new IOException("Không ghi được lịch sử.", exception);
        }

        File file = getHistoryFile(context);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Không tạo được thư mục lịch sử.");
        }
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            outputStream.write(array.toString(2).getBytes(StandardCharsets.UTF_8));
        } catch (JSONException exception) {
            throw new IOException("Không định dạng được lịch sử.", exception);
        }
    }

    private static File getHistoryFile(Context context) {
        return new File(ImageUtils.getAnalysisDir(context), HISTORY_FILE);
    }

    private static byte[] readBytes(File file) throws IOException {
        long length = file.length();
        if (length <= 0 || length > Integer.MAX_VALUE) {
            return new byte[0];
        }
        byte[] bytes = new byte[(int) length];
        try (FileInputStream inputStream = new FileInputStream(file)) {
            int offset = 0;
            while (offset < bytes.length) {
                int read = inputStream.read(bytes, offset, bytes.length - offset);
                if (read < 0) {
                    break;
                }
                offset += read;
            }
        }
        return bytes;
    }
}
