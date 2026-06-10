package com.group7.tomatoleaf;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

public final class ImageUtils {
    private ImageUtils() {
    }

    public static Bitmap decodeBitmapFromUri(Context context, Uri uri, int maxSide) throws IOException {
        ContentResolver resolver = context.getContentResolver();

        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream stream = resolver.openInputStream(uri)) {
            BitmapFactory.decodeStream(stream, null, bounds);
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        options.inSampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, maxSide);

        Bitmap decoded;
        try (InputStream stream = resolver.openInputStream(uri)) {
            decoded = BitmapFactory.decodeStream(stream, null, options);
        }
        if (decoded == null) {
            throw new IOException("Không đọc được ảnh.");
        }
        return rotateFromExifIfNeeded(context, uri, decoded);
    }

    public static Bitmap decodeFileSample(String path, int maxSide) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(path, bounds);

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inPreferredConfig = Bitmap.Config.RGB_565;
        options.inSampleSize = calculateSampleSize(bounds.outWidth, bounds.outHeight, maxSide);
        return BitmapFactory.decodeFile(path, options);
    }

    public static Bitmap copyToArgb(Bitmap source) {
        if (source.getConfig() == Bitmap.Config.ARGB_8888 && source.isMutable()) {
            return source;
        }
        return source.copy(Bitmap.Config.ARGB_8888, true);
    }

    public static void saveJpeg(Bitmap bitmap, File file, int quality) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Không tạo được thư mục: " + parent);
        }
        try (FileOutputStream outputStream = new FileOutputStream(file)) {
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)) {
                throw new IOException("Không lưu được ảnh.");
            }
        }
    }

    public static File getAnalysisDir(Context context) {
        return new File(context.getFilesDir(), "analysis");
    }

    private static int calculateSampleSize(int width, int height, int maxSide) {
        int sampleSize = 1;
        int largest = Math.max(width, height);
        if (largest <= 0) {
            return sampleSize;
        }
        while (largest / sampleSize > maxSide * 2) {
            sampleSize *= 2;
        }
        return Math.max(1, sampleSize);
    }

    private static Bitmap rotateFromExifIfNeeded(Context context, Uri uri, Bitmap bitmap) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return bitmap;
        }

        try (InputStream stream = context.getContentResolver().openInputStream(uri)) {
            if (stream == null) {
                return bitmap;
            }
            ExifInterface exif = new ExifInterface(stream);
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );
            int degrees = 0;
            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                degrees = 90;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                degrees = 180;
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                degrees = 270;
            }
            if (degrees == 0) {
                return bitmap;
            }
            Matrix matrix = new Matrix();
            matrix.postRotate(degrees);
            Bitmap rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
            if (rotated != bitmap) {
                bitmap.recycle();
            }
            return rotated;
        } catch (IOException ignored) {
            return bitmap;
        }
    }
}
