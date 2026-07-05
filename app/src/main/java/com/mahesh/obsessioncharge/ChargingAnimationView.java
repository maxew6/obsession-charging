package com.mahesh.obsessioncharge;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;

public class ChargingAnimationView extends View {

    private static final int RED = Color.parseColor("#B71C1C");
    private static final int BLACK_SCRIM = Color.parseColor("#DD111111");
    private static final int CREAM = Color.parseColor("#FFF2E1");
    private static final int DARKRED = Color.parseColor("#7A1E1E");
    private static final int LIGHTGRAY = Color.parseColor("#EDEDED");

    private final Paint scrimPaint = new Paint();
    private final Paint heartPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint crackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint starPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private ValueAnimator pulseAnimator;
    private ValueAnimator entranceAnimator;
    private float pulseScale = 1f;
    private float entranceProgress = 0f;
    private final int batteryPct;

    public ChargingAnimationView(Context context, int batteryPct) {
        super(context);
        this.batteryPct = batteryPct;
        setupPaints();
        setClickable(true);
    }

    private void setupPaints() {
        scrimPaint.setColor(BLACK_SCRIM);

        heartPaint.setColor(CREAM);
        heartPaint.setStyle(Paint.Style.FILL);

        crackPaint.setColor(DARKRED);
        crackPaint.setStyle(Paint.Style.STROKE);
        crackPaint.setStrokeWidth(10f);
        crackPaint.setStrokeJoin(Paint.Join.ROUND);
        crackPaint.setStrokeCap(Paint.Cap.ROUND);

        Typeface font;
        try {
            font = getResources().getFont(R.font.poppins_bold);
        } catch (Exception e) {
            font = Typeface.DEFAULT_BOLD;
        }

        textPaint.setColor(CREAM);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(font);

        labelPaint.setColor(LIGHTGRAY);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(font);

        starPaint.setColor(RED);
        starPaint.setStyle(Paint.Style.FILL);
    }

    public void startAnimating() {
        pulseAnimator = ValueAnimator.ofFloat(0.92f, 1.08f);
        pulseAnimator.setDuration(900);
        pulseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        pulseAnimator.setRepeatMode(ValueAnimator.REVERSE);
        pulseAnimator.setInterpolator(new AccelerateDecelerateInterpolator());
        pulseAnimator.addUpdateListener(a -> {
            pulseScale = (float) a.getAnimatedValue();
            invalidate();
        });
        pulseAnimator.start();

        entranceAnimator = ValueAnimator.ofFloat(0f, 1f);
        entranceAnimator.setDuration(500);
        entranceAnimator.setInterpolator(new LinearInterpolator());
        entranceAnimator.addUpdateListener(a -> {
            entranceProgress = (float) a.getAnimatedValue();
            invalidate();
        });
        entranceAnimator.start();
    }

    public void stopAnimating() {
        if (pulseAnimator != null) pulseAnimator.cancel();
        if (entranceAnimator != null) entranceAnimator.cancel();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        float cx = w / 2f;
        float cy = h / 2f - 60;

        canvas.drawRect(0, 0, w, h, scrimPaint);

        canvas.save();
        float scale = pulseScale * (0.6f + 0.4f * entranceProgress);
        canvas.scale(scale, scale, cx, cy);

        float r = Math.min(w, h) * 0.16f;
        drawHeart(canvas, cx, cy, r);
        drawCrack(canvas, cx, cy, r);

        canvas.restore();

        drawStars(canvas, w, h, entranceProgress);

        textPaint.setAlpha((int) (255 * entranceProgress));
        textPaint.setTextSize(Math.min(w, h) * 0.16f);
        canvas.drawText(batteryPct >= 0 ? batteryPct + "%" : "", cx, cy + r * 2.2f, textPaint);

        labelPaint.setAlpha((int) (200 * entranceProgress));
        labelPaint.setTextSize(Math.min(w, h) * 0.045f);
        canvas.drawText("CHARGING", cx, cy + r * 2.2f + 70, labelPaint);
    }

    private void drawHeart(Canvas canvas, float cx, float cy, float r) {
        Path path = new Path();
        path.moveTo(cx, cy + r * 0.9f);
        path.cubicTo(cx - r * 1.6f, cy - r * 0.4f, cx - r * 0.6f, cy - r * 1.5f, cx, cy - r * 0.5f);
        path.cubicTo(cx + r * 0.6f, cy - r * 1.5f, cx + r * 1.6f, cy - r * 0.4f, cx, cy + r * 0.9f);
        path.close();
        canvas.drawPath(path, heartPaint);
    }

    private void drawCrack(Canvas canvas, float cx, float cy, float r) {
        Path path = new Path();
        path.moveTo(cx - r * 0.15f, cy - r * 0.7f);
        path.lineTo(cx + r * 0.1f, cy - r * 0.1f);
        path.lineTo(cx - r * 0.1f, cy + r * 0.15f);
        path.lineTo(cx + r * 0.15f, cy + r * 0.7f);
        canvas.drawPath(path, crackPaint);
    }

    private void drawStars(Canvas canvas, int w, int h, float alphaProgress) {
        float[][] positions = {
                {0.2f, 0.25f}, {0.8f, 0.22f}, {0.15f, 0.65f}, {0.85f, 0.68f}
        };
        starPaint.setAlpha((int) (220 * alphaProgress));
        for (float[] pos : positions) {
            float x = w * pos[0];
            float y = h * pos[1];
            float s = Math.min(w, h) * 0.02f;
            drawStarShape(canvas, x, y, s);
        }
    }

    private void drawStarShape(Canvas canvas, float cx, float cy, float r) {
        Path path = new Path();
        for (int i = 0; i < 8; i++) {
            double angle = Math.toRadians(i * 45);
            float radius = (i % 2 == 0) ? r : r * 0.4f;
            float x = (float) (cx + radius * Math.sin(angle));
            float y = (float) (cy - radius * Math.cos(angle));
            if (i == 0) path.moveTo(x, y);
            else path.lineTo(x, y);
        }
        path.close();
        canvas.drawPath(path, starPaint);
    }
}
