package com.gathin.tvhome;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/**
 * A small fir tree for the network pill while the Christmas skin is on: its string lights are lit while the TV is
 * online and go out when the connection drops. How many lights shine follows the signal level (1 to 4) and they
 * twinkle one after another while started; Ethernet keeps them all on, breathing slowly. The star on top stays
 * lit while there is any connection. Drawn in code (no pictures), about 15 fps only while the lights twinkle or
 * fade; nothing is allocated per frame.
 */
public final class ChristmasTreeDrawable extends Drawable implements FestiveLamp {

    private static final float BOX_DP = 24f;
    private static final long FRAME_MS = 66, FADE_MS = 350;
    /** Share of the lights that shine at each level; index 0 is dark. */
    private static final float[] LEVEL_SHARE = {0f, 0.4f, 0.6f, 0.8f, 1f};
    private static final int[] BULBS = {0xFFFF4D4D, 0xFFFFD34D, 0xFF5AB8FF, 0xFFFF8FD0, 0xFFFFFFFF};
    /** Light positions on a 0-1 box, top to bottom. */
    private static final float[] LX = {0.47f, 0.56f, 0.38f, 0.62f, 0.45f, 0.30f, 0.70f, 0.55f, 0.24f, 0.40f, 0.76f, 0.62f};
    private static final float[] LY = {0.30f, 0.38f, 0.45f, 0.52f, 0.56f, 0.66f, 0.64f, 0.70f, 0.80f, 0.79f, 0.79f, 0.82f};

    private final float density;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path tree = new Path(), star = new Path();
    private final RectF trunk = new RectF();
    private final long epoch = SystemClock.uptimeMillis();

    private int level = 4;
    private boolean primed, running, steady, reduced;
    private float shareFrom = 1f, shareTo = 1f;
    private long fadeStart;
    private int alpha = 255;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            invalidateSelf();
            if (wantsFrames()) scheduleSelf(this, SystemClock.uptimeMillis() + FRAME_MS);
        }
    };

    public ChristmasTreeDrawable(float density) {
        this.density = density;
    }

    @Override
    protected void onBoundsChange(@NonNull android.graphics.Rect b) {
        float w = b.width(), h = b.height(), x = b.left, y = b.top;
        tree.reset();
        // three tiers, each a little wider than the one above
        float[][] tiers = {{0.18f, 0.44f, 0.20f}, {0.32f, 0.64f, 0.29f}, {0.46f, 0.86f, 0.38f}};
        for (float[] t : tiers) {
            tree.moveTo(x + 0.5f * w, y + t[0] * h);
            tree.lineTo(x + (0.5f + t[2]) * w, y + t[1] * h);
            tree.lineTo(x + (0.5f - t[2]) * w, y + t[1] * h);
            tree.close();
        }
        trunk.set(x + 0.43f * w, y + 0.85f * h, x + 0.57f * w, y + 0.97f * h);
        star.reset();
        float cx = x + 0.5f * w, cy = y + 0.13f * h, ro = 0.11f * w, ri = 0.045f * w;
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
    public void setFlame(int newLevel) {
        int lvl = Math.max(0, Math.min(4, newLevel));
        long now = SystemClock.uptimeMillis();
        if (!primed || reduced) {
            primed = true;
            level = lvl;
            shareFrom = shareTo = LEVEL_SHARE[lvl];
            kick();
            return;
        }
        if (lvl == level) return;
        shareFrom = share(now);
        shareTo = LEVEL_SHARE[lvl];
        fadeStart = now;
        level = lvl;
        kick();
    }

    @Override
    public void setSteady(boolean steady) {
        if (this.steady == steady) return;
        this.steady = steady;
        invalidateSelf();
    }

    @Override
    public void setReducedMotion(boolean reducedMotion) {
        if (reduced == reducedMotion) return;
        reduced = reducedMotion;
        if (reduced) shareFrom = shareTo;
        kick();
    }

    @Override
    public void start() {
        if (running) return;
        running = true;
        kick();
    }

    @Override
    public void stop() {
        if (!running) return;
        running = false;
        shareFrom = shareTo;
        kick();
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean setVisible(boolean visible, boolean restart) {
        boolean changed = super.setVisible(visible, restart);
        if (changed) kick();
        return changed;
    }

    private boolean fading(long now) {
        return shareFrom != shareTo && now - fadeStart < FADE_MS;
    }

    private boolean wantsFrames() {
        return running && isVisible() && !reduced && (level > 0 || fading(SystemClock.uptimeMillis()));
    }

    private void kick() {
        unscheduleSelf(tick);
        if (wantsFrames()) scheduleSelf(tick, SystemClock.uptimeMillis() + FRAME_MS);
        invalidateSelf();
    }

    private float share(long now) {
        float p = Math.min(1f, Math.max(0f, (now - fadeStart) / (float) FADE_MS));
        float e = 1f - (1f - p) * (1f - p);
        return shareFrom + (shareTo - shareFrom) * e;
    }

    /** One light's brightness: a slow wave running down the string, or a gentle breath on Ethernet. */
    private float twinkle(int i, long now) {
        if (!running || reduced) return 1f;
        float t = (now - epoch) / 1000f;
        if (steady) return 0.85f + 0.15f * (float) Math.sin(t * 1.6f);
        return 0.45f + 0.55f * (0.5f + 0.5f * (float) Math.sin(t * 3.1f - i * 1.7f));
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        long now = SystemClock.uptimeMillis();
        float w = getBounds().width(), x = getBounds().left, y = getBounds().top, h = getBounds().height();
        float lit = share(now);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF6B4226);
        paint.setAlpha(alpha);
        canvas.drawRect(trunk, paint);
        paint.setColor(lit > 0.01f ? 0xFF2E9E56 : 0xFF2D5A3C);
        paint.setAlpha(alpha);
        canvas.drawPath(tree, paint);
        paint.setColor(lit > 0.01f ? 0xFFFFD34D : 0xFF8A7A4A);
        paint.setAlpha(alpha);
        canvas.drawPath(star, paint);

        float r = Math.max(1f, 0.045f * w);
        int on = Math.round(lit * LX.length);
        for (int i = 0; i < LX.length; i++) {
            float cx = x + LX[i] * w, cy = y + LY[i] * h;
            boolean shining = i < on;
            int c = BULBS[i % BULBS.length];
            if (shining) {
                float g = twinkle(i, now);
                paint.setColor(c);
                paint.setAlpha(Math.round(alpha * 0.35f * g));
                canvas.drawCircle(cx, cy, r * 2.1f, paint);
                paint.setAlpha(Math.round(alpha * (0.55f + 0.45f * g)));
                canvas.drawCircle(cx, cy, r, paint);
            } else {
                paint.setColor(0xFF1E3A28);
                paint.setAlpha(alpha);
                canvas.drawCircle(cx, cy, r * 0.8f, paint);
            }
        }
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
        if (this.alpha == alpha) return;
        this.alpha = alpha;
        invalidateSelf();
    }

    @Override
    public int getAlpha() {
        return alpha;
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter filter) {
        paint.setColorFilter(filter);
        invalidateSelf();
    }

    @Override
    @SuppressWarnings("deprecation")
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
