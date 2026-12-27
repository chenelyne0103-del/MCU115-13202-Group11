package com.example.hw6;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.SweepGradient;
import android.util.AttributeSet;
import android.view.View;

public class CircleProgressView extends View {
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private SweepGradient gradient;
    private int progress;
    private final float dp;
    public CircleProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
        dp = getResources().getDisplayMetrics().density;
        ring.setStyle(Paint.Style.STROKE);
        ring.setStrokeWidth(15f * dp);
        ring.setStrokeCap(Paint.Cap.ROUND);
        text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(android.graphics.Typeface.create("sans-serif-medium", 0));
        text.setTextSize(40f * getResources().getDisplayMetrics().scaledDensity);
        text.setColor(Color.parseColor("#211B2A"));
        setContentDescription("0%");
    }

    public void setProgress(int value) {
        progress = Math.max(0, Math.min(100, value));
        setContentDescription(progress + "%");
        invalidate();
    }

    @Override protected void onSizeChanged(int w, int h, int oldW, int oldH) {
        super.onSizeChanged(w,h,oldW,oldH);
        float cx = w / 2f, cy = h / 2f, r = Math.max(0f, Math.min(w, h) / 2f - 13f * dp);
        rect.set(cx-r,cy-r,cx+r,cy+r);
        gradient = new SweepGradient(cx,cy,new int[] {0xff17b6c5,0xff4279d9,0xff7640cb,0xff17b6c5},null);
        Matrix mat = new Matrix();
        mat.setRotate(-90, cx,cy);
        gradient.setLocalMatrix(mat);
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        ring.setShader(null);
        ring.setColor(Color.parseColor("#DDD6E3"));
        canvas.drawOval(rect,ring);
        if (progress > 0) {
            ring.setShader(gradient);
            canvas.drawArc(rect,-90,360f * progress / 100f,false,ring);
            ring.setShader(null);
        }
        float baseline = rect.centerY() - (text.ascent() + text.descent()) / 2f;
        canvas.drawText(progress + "%",rect.centerX(),baseline,text);
    }
}
