package net.kdt.pojavlaunch.customcontrols.theme;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;

import java.util.Objects;

/** Backdrop for the joystick, drawn from one of the looks in {@link McJoystickLooks} (null = default frame). */
public final class McJoystickDrawable extends Drawable {
    private final Paint mPaint = new Paint();
    private Bitmap mBitmap;
    private int mW, mH;
    private String mLook;

    public McJoystickDrawable() {
        this(null);
    }

    public McJoystickDrawable(String look) {
        mLook = look;
        mPaint.setFilterBitmap(false);
    }

    void setLook(String look) {
        if (Objects.equals(mLook, look)) return;
        mLook = look;
        mBitmap = null;
        invalidateSelf();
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
            mBitmap.setPixels(McJoystickLooks.render(mLook, w, h), 0, w, 0, 0, w, h);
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
