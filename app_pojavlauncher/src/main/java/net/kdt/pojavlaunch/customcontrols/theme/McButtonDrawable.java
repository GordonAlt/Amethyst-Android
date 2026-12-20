package net.kdt.pojavlaunch.customcontrols.theme;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/**
 * Minecraft stone button. Pre-renders an "up" and a "down" bitmap and swaps them when the view
 * becomes pressed or activated (toggle buttons stay activated while on, so they stay pressed in).
 */
public final class McButtonDrawable extends Drawable {
    private final Paint mPaint = new Paint();
    private String[] mIcon;
    private long mSeed;
    private Bitmap mUp, mDown;
    private int mW, mH;
    private boolean mPressed;

    public McButtonDrawable() {
        mPaint.setFilterBitmap(false);
        mPaint.setAntiAlias(false);
    }

    void configure(String[] icon, long seed) {
        if (mIcon == icon && mSeed == seed) return;
        mIcon = icon;
        mSeed = seed;
        release();
        invalidateSelf();
    }

    private void release() {
        // No recycle(): a bitmap still queued in a hardware display list must not be recycled under it.
        mUp = null;
        mDown = null;
    }

    private Bitmap bake(int w, int h, boolean pressed) {
        int[] px = McRaster.button(w, h, mIcon, mSeed, pressed);
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        bmp.setPixels(px, 0, w, 0, 0, w, h);
        return bmp;
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        int w = b.width(), h = b.height();
        if (w < 6 || h < 6) return;
        if (w != mW || h != mH) {
            release();
            mW = w;
            mH = h;
        }
        Bitmap bmp;
        if (mPressed) {
            if (mDown == null) mDown = bake(w, h, true);
            bmp = mDown;
        } else {
            if (mUp == null) mUp = bake(w, h, false);
            bmp = mUp;
        }
        canvas.drawBitmap(bmp, b.left, b.top, mPaint);
    }

    @Override
    public boolean isStateful() {
        return true;
    }

    @Override
    protected boolean onStateChange(int[] state) {
        boolean pressed = false;
        for (int s : state) {
            if (s == android.R.attr.state_pressed || s == android.R.attr.state_activated) {
                pressed = true;
                break;
            }
        }
        if (pressed == mPressed) return false;
        mPressed = pressed;
        invalidateSelf();
        return true;
    }

    @Override
    public void setAlpha(int alpha) {
        mPaint.setAlpha(alpha);
        invalidateSelf();
    }

    @Override
    public void setColorFilter(ColorFilter colorFilter) {
        mPaint.setColorFilter(colorFilter);
        invalidateSelf();
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
