package net.kdt.pojavlaunch.widget;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/**
 * A blocky, Minecraft-styled progress bar with a smooth indeterminate animation.
 */
public class PixelProgressView extends View {
    private static final int BLOCK_COUNT = 18;
    private static final int TRACK_COLOR = Color.rgb(44, 44, 44);
    private static final int FILL_R = 73, FILL_G = 184, FILL_B = 73;
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float mProgress = -1f;
    private boolean mIndeterminate = false;

    public PixelProgressView(Context context) {
        this(context, null);
    }

    public PixelProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        mPaint.setStyle(Paint.Style.FILL);
    }

    public void setIndeterminate(boolean indeterminate) {
        mIndeterminate = indeterminate;
        if (indeterminate) postInvalidateOnAnimation();
        else invalidate();
    }

    /** Set progress between 0 and 100. Use -1 for unknown progress. */
    public void setProgress(int percent) {
        mIndeterminate = false;
        mProgress = Math.max(0f, Math.min(100f, percent)) / 100f;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int width = getWidth();
        int height = getHeight();
        if (width <= 0 || height <= 0) return;
        float gap = Math.max(2f, height * 0.25f);
        float blockWidth = (width - gap * (BLOCK_COUNT - 1)) / BLOCK_COUNT;
        if (blockWidth <= 0) return;

        int filledBlocks;
        float headPhase = 0f;
        if (mIndeterminate) {
            filledBlocks = 5;
            long time = System.currentTimeMillis() % 1800L;
            headPhase = (time / 1800f) * (BLOCK_COUNT + filledBlocks);
        } else {
            float progress = mProgress < 0f ? 0f : mProgress;
            filledBlocks = Math.round(progress * BLOCK_COUNT);
        }

        for (int i = 0; i < BLOCK_COUNT; i++) {
            float left = i * (blockWidth + gap);
            mPaint.setColor(TRACK_COLOR);
            canvas.drawRect(left, 0, left + blockWidth, height, mPaint);
            float intensity = 0f;
            if (mIndeterminate) {
                float distance = Math.abs(i - (headPhase - filledBlocks / 2f));
                if (distance < filledBlocks / 2f + 0.5f) intensity = 1f;
            } else if (i < filledBlocks) {
                intensity = 1f;
            }
            if (intensity > 0f) {
                int alpha = (int) (255 * Math.min(1f, 0.45f + 0.55f * intensity));
                mPaint.setColor(Color.argb(alpha, FILL_R, FILL_G, FILL_B));
                canvas.drawRect(left, 0, left + blockWidth, height, mPaint);
                // top highlight for the blocky bevel look
                mPaint.setColor(Color.argb(90, 255, 255, 255));
                canvas.drawRect(left, 0, left + blockWidth, Math.max(1.5f, height * 0.22f), mPaint);
            }
        }
        if (mIndeterminate && isShown()) {
            postInvalidateOnAnimation();
        }
    }
}
