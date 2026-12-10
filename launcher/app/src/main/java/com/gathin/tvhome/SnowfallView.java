package com.gathin.tvhome;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.view.View;

import java.util.Random;

/**
 * The Christmas skin's greeting for the first Home of the day: a transparent full-screen overlay where snow falls
 * for a few seconds. Each flake drifts down at its own speed, sways a little, and fades in at the top and out over
 * the last part of its fall; the bigger ones are nearer, so they fall faster and are brighter. Everything finishes
 * within the given duration, then the callback runs on the main thread. Takes no focus, clicks or accessibility,
 * and allocates nothing per frame.
 */
public final class SnowfallView extends View {

    private static final double TAU = 2 * Math.PI;

    private final float density;
    private final Random rnd = new Random();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private int count;
    private float[] xFrac = new float[0], delay = new float[0], life = new float[0], size = new float[0],
            swayAmp = new float[0], swayFreq = new float[0], swayPhase = new float[0], bright = new float[0];

    private boolean playing;
    private long start, duration;
    private Runnable onDone;
    private final Runnable finish = this::finish;

    public SnowfallView(Context context) {
        super(context);
        density = context.getResources().getDisplayMetrics().density;
        setFocusable(false);
        setClickable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        setWillNotDraw(false);
        paint.setColor(0xFFFFFFFF);
    }

    /** Plays {@code flakes} snowflakes for {@code durationMs}, then runs {@code done} on the main thread. */
    public void play(int flakes, long durationMs, Runnable done) {
        if (playing) {
            removeCallbacks(finish);
            finish();
        }
        int n = Math.max(0, flakes);
        if (xFrac.length < n) {
            xFrac = new float[n];
            delay = new float[n];
            life = new float[n];
            size = new float[n];
            swayAmp = new float[n];
            swayFreq = new float[n];
            swayPhase = new float[n];
            bright = new float[n];
        }
        count = n;
        duration = Math.max(1, durationMs);
        onDone = done;
        for (int i = 0; i < n; i++) {
            float near = rnd.nextFloat();                    // 0 far away, 1 close to the screen
            xFrac[i] = (i + rnd.nextFloat()) / n;
            delay[i] = rnd.nextFloat() * 0.35f;
            life[i] = (0.95f - 0.35f * near) * (1f - delay[i]);
            size[i] = 1.6f + near * 3.4f;                     // radius, dp
            swayAmp[i] = 6f + rnd.nextFloat() * 18f;          // dp
            swayFreq[i] = 0.3f + rnd.nextFloat() * 0.5f;      // Hz
            swayPhase[i] = rnd.nextFloat() * (float) TAU;
            bright[i] = 0.55f + 0.45f * near;
        }
        playing = true;
        start = SystemClock.uptimeMillis();
        postDelayed(finish, duration);
        postInvalidateOnAnimation();
    }

    private void finish() {
        if (!playing) return;
        playing = false;
        invalidate();
        Runnable done = onDone;
        onDone = null;
        if (done != null) done.run();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (playing) {
            removeCallbacks(finish);
            finish();
        }
    }

    @Override
    protected void onDraw(Canvas c) {
        if (!playing) return;
        long now = SystemClock.uptimeMillis();
        float elapsed = (now - start) / (float) duration;
        float secs = (now - start) / 1000f;
        float w = getWidth(), h = getHeight();
        for (int i = 0; i < count; i++) {
            float p = (elapsed - delay[i]) / life[i];
            if (p <= 0f || p >= 1f) continue;
            float r = size[i] * density;
            float y = -r * 2 + (h + r * 4) * p;
            float x = xFrac[i] * w + swayAmp[i] * density * (float) Math.sin(TAU * swayFreq[i] * secs + swayPhase[i]);
            float a = p < 0.1f ? p / 0.1f : p > 0.7f ? (1f - p) / 0.3f : 1f;
            paint.setAlpha(Math.round(255 * a * bright[i]));
            c.drawCircle(x, y, r, paint);
        }
        postInvalidateOnAnimation();
    }
}
