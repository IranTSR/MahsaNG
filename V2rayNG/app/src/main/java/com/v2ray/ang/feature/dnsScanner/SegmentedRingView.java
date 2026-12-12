package com.v2ray.ang.feature.dnsScanner;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/**
 * Reconstructed stub for the closed-source MahsaNG SegmentedRingView,
 * referenced by res/layout/activity_dns_scanner.xml (and the television
 * variant) as @id/radarProgress. Neither layout uses custom app:* attrs
 * on this view, so none are read here.
 *
 * Draws a segmented progress ring: a faint full ring of segments with the
 * completed fraction (set via {@link #setProgress(float)}) drawn in an
 * accent colour. With no progress set it draws just the faint ring.
 */
public class SegmentedRingView extends View {

    private static final int SEGMENTS = 48;
    private static final float SEGMENT_GAP_DEGREES = 2f;

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progressPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF ringBounds = new RectF();

    private float progress = 0f; // 0..1

    public SegmentedRingView(Context context) {
        super(context);
        init();
    }

    public SegmentedRingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SegmentedRingView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        float stroke = 6f * getResources().getDisplayMetrics().density;
        trackPaint.setStyle(Paint.Style.STROKE);
        trackPaint.setStrokeWidth(stroke);
        trackPaint.setColor(Color.argb(60, 128, 128, 128));
        progressPaint.setStyle(Paint.Style.STROKE);
        progressPaint.setStrokeWidth(stroke);
        progressPaint.setColor(Color.rgb(0, 170, 90));
    }

    /** @param fraction completed fraction, clamped to [0, 1]. */
    public void setProgress(float fraction) {
        float clamped = Math.max(0f, Math.min(1f, fraction));
        if (clamped != progress) {
            progress = clamped;
            invalidate();
        }
    }

    public float getProgress() {
        return progress;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float stroke = trackPaint.getStrokeWidth();
        float size = Math.min(getWidth(), getHeight());
        if (size <= stroke) {
            return;
        }
        float left = (getWidth() - size) / 2f + stroke / 2f;
        float top = (getHeight() - size) / 2f + stroke / 2f;
        ringBounds.set(left, top, left + size - stroke, top + size - stroke);

        float segmentSweep = 360f / SEGMENTS;
        int filled = Math.round(progress * SEGMENTS);
        for (int i = 0; i < SEGMENTS; i++) {
            float start = -90f + i * segmentSweep + SEGMENT_GAP_DEGREES / 2f;
            float sweep = segmentSweep - SEGMENT_GAP_DEGREES;
            canvas.drawArc(ringBounds, start, sweep, false,
                    i < filled ? progressPaint : trackPaint);
        }
    }
}
