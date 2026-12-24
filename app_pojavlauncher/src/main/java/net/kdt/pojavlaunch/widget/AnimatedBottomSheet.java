package net.kdt.pojavlaunch.widget;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import net.kdt.pojavlaunch.utils.AnimUtils;

/**
 * A lightweight bottom sheet dialog with springy enter and smooth exit animations.
 * It does not require the Material library.
 */
public class AnimatedBottomSheet extends Dialog {
    private final View mContent;
    private boolean mDismissing = false;

    public AnimatedBottomSheet(Context context, View content) {
        super(context);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        mContent = content;
        setContentView(content, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setCanceledOnTouchOutside(true);
        Window window = getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.BOTTOM);
            window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            WindowManager.LayoutParams params = window.getAttributes();
            params.dimAmount = 0.6f;
            window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
            window.setAttributes(params);
        }
    }

    public static AnimatedBottomSheet show(Context context, View content) {
        AnimatedBottomSheet sheet = new AnimatedBottomSheet(context, content);
        sheet.show();
        return sheet;
    }

    @Override
    public void show() {
        super.show();
        if (mContent != null) {
            float density = mContent.getResources().getDisplayMetrics().density;
            mContent.animate().cancel();
            mContent.setTranslationY(72f * density);
            mContent.setAlpha(0f);
            mContent.animate()
                    .translationY(0f)
                    .alpha(1f)
                    .setDuration(AnimUtils.DURATION_LONG)
                    .setInterpolator(AnimUtils.spring())
                    .start();
        }
    }

    private void dismissImmediately() {
        super.dismiss();
    }

    @Override
    public void dismiss() {
        if (mDismissing || mContent == null || !isShowing()) {
            dismissImmediately();
            return;
        }
        mDismissing = true;
        float distance = mContent.getHeight() > 0 ? mContent.getHeight() : 240f;
        mContent.animate().cancel();
        mContent.animate()
                .translationY(distance)
                .alpha(0f)
                .setDuration(180L)
                .setInterpolator(AnimUtils.decelerate())
                .withEndAction(() -> {
                    mDismissing = false;
                    dismissImmediately();
                })
                .start();
    }
}
