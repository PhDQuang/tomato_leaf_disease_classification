package com.group7.tomatoleaf;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.TextureView;
import android.view.View;
import android.widget.FrameLayout;

public final class SquareCameraFrame extends FrameLayout {
    private final TextureView textureView;

    public SquareCameraFrame(Context context) {
        super(context);
        setBackgroundColor(Color.BLACK);

        textureView = new TextureView(context);
        addView(textureView, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
        addView(new GridOverlayView(context), new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT));
    }

    public TextureView getTextureView() {
        return textureView;
    }

    public Bitmap captureBitmap() {
        int size = Math.min(1080, Math.max(640, getWidth()));
        return textureView.getBitmap(size, size);
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int height = MeasureSpec.getSize(heightMeasureSpec);
        int size = width;
        if (height > 0 && MeasureSpec.getMode(heightMeasureSpec) != MeasureSpec.UNSPECIFIED) {
            size = Math.min(width, height);
        }
        int squareSpec = MeasureSpec.makeMeasureSpec(size, MeasureSpec.EXACTLY);
        super.onMeasure(squareSpec, squareSpec);
    }

    private static final class GridOverlayView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        GridOverlayView(Context context) {
            super(context);
            paint.setColor(Color.argb(220, 255, 255, 255));
            paint.setStrokeWidth(3f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            canvas.drawLine(width / 2f, 0, width / 2f, height, paint);
            canvas.drawLine(0, height / 2f, width, height / 2f, paint);
        }
    }
}
