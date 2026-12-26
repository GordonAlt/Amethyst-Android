package net.kdt.pojavlaunch.utils;

import android.graphics.RenderEffect;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.Interpolator;
import android.view.animation.OvershootInterpolator;

/**
 * Small, dependency-free animation helpers used across the launcher UI.
 * All methods are safe to call from the UI thread on views that may already be animating.
 */
public final class AnimUtils {
    public static final long DURATION_SHORT = 140L;
    public static final long DURATION_MEDIUM = 260L;
    public static final long DURATION_LONG = 380L;

    private AnimUtils() {}

    /** Apply a blur effect where the platform supports it (Android 12+). */
    public static void applyFrostedGlass(View view, float radius) {
        if (view == null || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return;
        try {
            view.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, android.graphics.Shader.TileMode.CLAMP));
        } catch (Throwable ignored) {
        }
    }

    public static Interpolator spring() {
        return new OvershootInterpolator(1.35f);
    }

    public static Interpolator decelerate() {
        return new DecelerateInterpolator(1.8f);
    }

    /**
     * Add a springy press feedback to a view. The listener returns false, so
     * the normal click handling of the view keeps working.
     */
    public static void applySpringPress(View... views) {
        for (View view : views) applySpringPress(view, 0.93f);
    }

    public static void applySpringPress(final View view, final float pressedScale) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate().cancel();
                    v.animate()
                            .scaleX(pressedScale)
                            .scaleY(pressedScale)
                            .setDuration(DURATION_SHORT)
                            .setInterpolator(decelerate())
                            .start();
                    break;
                case MotionEvent.ACTION_MOVE: {
                    // Magnetic nudge toward the finger.
                    float cx = v.getWidth() / 2f;
                    float cy = v.getHeight() / 2f;
                    float dx = (event.getX() - cx) * 0.06f;
                    float dy = (event.getY() - cy) * 0.06f;
                    v.setTranslationX(dx);
                    v.setTranslationY(dy);
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().cancel();
                    v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .translationX(0f)
                            .translationY(0f)
                            .setDuration(DURATION_MEDIUM)
                            .setInterpolator(spring())
                            .start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    /**
     * Fade and slide a view in, with a staggered delay based on its index.
     */
    public static void fadeSlideIn(View view, int index) {
        if (view == null) return;
        float density = view.getResources().getDisplayMetrics().density;
        view.animate().cancel();
        view.setAlpha(0f);
        view.setTranslationY(20f * density);
        view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(Math.min(Math.max(index, 0), 12) * 60L)
                .setDuration(240L)
                .setInterpolator(decelerate())
                .start();
    }

    /**
     * Fade a view in with a staggered delay. Only alpha is touched, so views
     * placed with setX/setY (control buttons) keep their place.
     */
    public static void fadeIn(View view, int index) {
        if (view == null) return;
        view.animate().cancel();
        view.setAlpha(0f);
        view.animate()
                .alpha(1f)
                .setStartDelay(Math.min(Math.max(index, 0), 12) * 40L)
                .setDuration(180L)
                .setInterpolator(decelerate())
                .start();
    }

    /**
     * Magnetic button: nudge the view slightly toward the finger while it is near.
     * Lightweight touch listener; returns false so normal clicks still fire.
     */
    public static void applyMagnetic(final View view) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_MOVE: {
                    float cx = v.getWidth() / 2f;
                    float cy = v.getHeight() / 2f;
                    float dx = (event.getX() - cx) * 0.08f;
                    float dy = (event.getY() - cy) * 0.08f;
                    v.setTranslationX(dx);
                    v.setTranslationY(dy);
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().translationX(0f).translationY(0f)
                            .setDuration(DURATION_SHORT).setInterpolator(spring()).start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    /**
     * Origin-aware menu: scale + fade a view in from the tapped point.
     */
    public static void originAwareIn(View view, float originX, float originY) {
        if (view == null) return;
        view.animate().cancel();
        view.setAlpha(0f);
        view.setScaleX(0.85f);
        view.setScaleY(0.85f);
        view.setPivotX(originX);
        view.setPivotY(originY);
        view.animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(DURATION_SHORT)
                .setInterpolator(decelerate())
                .start();
    }

    /**
     * Search expand: grow a view's width smoothly and reveal a target.
     */
    public static void expandSearch(final View field, final View reveal, final int expandedWidthPx) {
        if (field == null) return;
        field.setOnClickListener(v -> {
            field.animate().cancel();
            field.animate()
                    .scaleX(1f)
                    .setDuration(DURATION_SHORT)
                    .start();
            if (reveal != null) {
                reveal.setVisibility(View.VISIBLE);
                reveal.setAlpha(0f);
                reveal.animate().alpha(1f).setDuration(DURATION_MEDIUM).start();
            }
        });
    }

    /**
     * Liquid heart: small squishy heart pop for favourite/like toggles.
     */
    public static void liquidHeart(View view) {
        if (view == null) return;
        view.animate().cancel();
        view.setScaleX(0.6f);
        view.setScaleY(0.6f);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(DURATION_MEDIUM)
                .setInterpolator(spring())
                .start();
    }

    /**
     * Skeleton handoff: shimmer a placeholder then fade into real content.
     */
    public static void skeletonHandoff(final View placeholder, final View content) {
        if (placeholder == null || content == null) return;
        placeholder.animate().cancel();
        content.setAlpha(0f);
        content.setVisibility(View.VISIBLE);
        placeholder.animate().alpha(0f).setDuration(DURATION_MEDIUM).withEndAction(() -> {
            placeholder.setVisibility(View.GONE);
            content.animate().alpha(1f).setDuration(DURATION_SHORT).start();
        }).start();
    }

    /**
     * Velocity tilt: slight rotation based on scroll/drag speed.
     */
    public static void velocityTilt(View view, float velocity) {
        if (view == null) return;
        float tilt = Math.max(-6f, Math.min(6f, velocity / 400f));
        view.animate().cancel();
        view.animate().rotation(tilt).setDuration(120L).setInterpolator(decelerate()).start();
    }

    /**
     * Hold to confirm: press and hold fills progress then confirms.
     * Uses the view's own alpha as a progress cue; calls onConfirm when held.
     */
    public static void applyHoldToConfirm(final View view, final long durationMs, final Runnable onConfirm) {
        if (view == null) return;
        view.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN: {
                    v.animate().cancel();
                    v.animate().alpha(0.6f).setDuration(durationMs).withEndAction(() -> {
                        if (onConfirm != null) onConfirm.run();
                        v.animate().alpha(1f).setDuration(DURATION_SHORT).start();
                    }).start();
                    break;
                }
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    v.animate().cancel();
                    v.animate().alpha(1f).setDuration(DURATION_SHORT).start();
                    break;
                default:
                    break;
            }
            return false;
        });
    }

    /**
     * Button to progress: morph a button into a progress state.
     */
    public static void buttonToProgress(View button, boolean inProgress) {
        if (button == null) return;
        button.animate().cancel();
        if (inProgress) {
            button.animate().scaleX(0.98f).scaleY(0.98f).alpha(0.7f)
                    .setDuration(DURATION_SHORT).start();
        } else {
            button.animate().scaleX(1f).scaleY(1f).alpha(1f)
                    .setDuration(DURATION_MEDIUM).setInterpolator(spring()).start();
        }
    }

    /**
     * Play a small scale "pop" on a view, useful after a toggle changes state.
     */
    public static void pop(View view) {
        if (view == null) return;
        view.animate().cancel();
        view.setScaleX(0.92f);
        view.setScaleY(0.92f);
        view.animate()
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(DURATION_MEDIUM)
                .setInterpolator(spring())
                .start();
    }
}
