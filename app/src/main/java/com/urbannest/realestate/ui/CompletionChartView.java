package com.urbannest.realestate.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.View;

import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.urbannest.realestate.R;

/** Simple donut chart of how many summary sections are complete. */
public class CompletionChartView extends View {

    private int completed;
    private int total = 5;
    private final Paint track = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint progress = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF arc = new RectF();

    public CompletionChartView(Context context) {
        this(context, null);
    }

    public CompletionChartView(Context context, @Nullable AttributeSet attrs) {
        this(context, attrs, 0);
    }

    public CompletionChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        float stroke = dp(14);
        track.setStyle(Paint.Style.STROKE);
        track.setStrokeWidth(stroke);
        track.setColor(ContextCompat.getColor(context, R.color.outline));
        progress.setStyle(Paint.Style.STROKE);
        progress.setStrokeCap(Paint.Cap.ROUND);
        progress.setStrokeWidth(stroke);
        progress.setColor(ContextCompat.getColor(context, R.color.teal));
        label.setColor(ContextCompat.getColor(context, R.color.navy));
        label.setTextAlign(Paint.Align.CENTER);
        label.setTextSize(dp(22));
        label.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
    }

    public void setCompleted(int completed, int total) {
        this.completed = Math.max(0, completed);
        this.total = Math.max(1, total);
        setContentDescription(this.completed + " of " + this.total + " sections complete");
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float stroke = progress.getStrokeWidth();
        float size = Math.min(getWidth(), getHeight());
        arc.set(stroke / 2f, stroke / 2f, size - stroke / 2f, size - stroke / 2f);
        canvas.drawArc(arc, 0, 360, false, track);
        float sweep = 360f * completed / total;
        if (sweep > 0f) {
            canvas.drawArc(arc, -90, sweep, false, progress);
        }
        String text = completed + "/" + total;
        float y = arc.centerY() - (label.descent() + label.ascent()) / 2f;
        canvas.drawText(text, arc.centerX(), y, label);
    }

    private float dp(float value) {
        return TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics());
    }
}
