package net.kdt.pojavlaunch.customcontrols.theme;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

/** Framed d-pad style backdrop for the joystick. */
public final class McJoystickDrawable extends Drawable {
    private final Paint mPaint = new Paint();
    private Bitmap mBitmap;
    private int mW, mH;

    public McJoystickDrawable() {
        mPaint.setFilterBitmap(false);
    }

    @Override
    public void draw(Canvas canvas) {
        Rect b = getBounds();
        int w = b.width(), h = b.height();
        if (w < 12 || h < 12) return;
        if (mBitmap == null || w != mW || h != mH) {
            mW = w;
            mH = h;
            mBitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
            mBitmap.setPixels(McRaster.joystick(w, h), 0, w, 0, 0, w, h);
        }
        canvas.drawBitmap(mBitmap, b.left, b.top, mPaint);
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
