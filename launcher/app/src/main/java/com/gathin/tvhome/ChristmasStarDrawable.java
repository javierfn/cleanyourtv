package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A golden five-pointed star for the Settings pill while the Christmas skin is on. {@link #twinkle()} (on focus)
 * turns it a fifth of a turn and lets it flash once, settling within about 700 ms. Drawn in code; frames run only
 * during a twinkle, and nothing is allocated per frame.
 */
public final class ChristmasStarDrawable extends Drawable {

    private static final float BOX_DP = 24f;
    private static final long TWINKLE_MS = 700;

    private final float density;
    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG), glow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path star = new Path();
    private long started = -TWINKLE_MS;
    private boolean reduced;
    private int alpha = 255;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            invalidateSelf();
            if (SystemClock.uptimeMillis() - started < TWINKLE_MS) scheduleSelf(this, SystemClock.uptimeMillis() + 16);
        }
    };

    public ChristmasStarDrawable(float density) {
        this.density = density;
        fill.setColor(0xFFFFC857);
        glow.setColor(0xFFFFE9A8);
    }

    /** Turns the star and lets it flash once. */
    public void twinkle() {
        if (reduced) return;
        started = SystemClock.uptimeMillis();
        unscheduleSelf(tick);
        scheduleSelf(tick, started + 16);
    }

    /** With reduced motion {@link #twinkle()} does nothing. */
    public void setReducedMotion(boolean reducedMotion) {
        reduced = reducedMotion;
        if (reduced) {
            started = -TWINKLE_MS;
            unscheduleSelf(tick);
            invalidateSelf();
        }
    }

    @Override
    protected void onBoundsChange(@NonNull Rect b) {
        star.reset();
        float cx = b.exactCenterX(), cy = b.exactCenterY() + 0.03f * b.height();
        float ro = 0.46f * Math.min(b.width(), b.height()), ri = ro * 0.42f;
        for (int i = 0; i < 10; i++) {
            double a = -Math.PI / 2 + i * Math.PI / 5;
            float r = i % 2 == 0 ? ro : ri;
            float px = cx + r * (float) Math.cos(a), py = cy + r * (float) Math.sin(a);
            if (i == 0) star.moveTo(px, py);
            else star.lineTo(px, py);
        }
        star.close();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        float p = Math.min(1f, (SystemClock.uptimeMillis() - started) / (float) TWINKLE_MS);
        float e = 1f - (1f - p) * (1f - p) * (1f - p);
        float flash = p < 1f ? (float) Math.sin(Math.PI * p) : 0f;
        Rect b = getBounds();
        canvas.save();
        canvas.rotate(72f * e, b.exactCenterX(), b.exactCenterY() + 0.03f * b.height());
        if (flash > 0.01f) {
            glow.setAlpha(Math.round(alpha * 0.6f * flash));
            float s = 1f + 0.25f * flash;
            canvas.save();
            canvas.scale(s, s, b.exactCenterX(), b.exactCenterY());
            canvas.drawPath(star, glow);
            canvas.restore();
        }
        fill.setAlpha(alpha);
        canvas.drawPath(star, fill);
        canvas.restore();
    }

    @Override
    public int getIntrinsicWidth() {
        return Math.round(BOX_DP * density);
    }

    @Override
    public int getIntrinsicHeight() {
        return Math.round(BOX_DP * density);
    }

    @Override
    public void setAlpha(int alpha) {
        this.alpha = alpha;
        invalidateSelf();
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {
        fill.setColorFilter(filter);
        glow.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
