package com.weka.island;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.MotionEvent;
import android.view.View;
import android.view.HapticFeedbackConstants;

public class RotaryDialView extends View {

    public interface OnValueChanged {
        void onChanged(int value);
    }

    private final Paint paint = new Paint(3);
    private int min = 0, max = 100, value = 50;
    private float lastAngle;
    private boolean tracking;
    private OnValueChanged listener;

    public RotaryDialView(Context context) {
        super(context);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void configure(int min, int max, int value,
                          OnValueChanged listener) {
        this.min = min;
        this.max = max;
        this.value = Math.max(min, Math.min(max, value));
        this.listener = listener;
        invalidate();
    }

    public void setValue(int value) {
        this.value = Math.max(min, Math.min(max, value));
        invalidate();
    }

    public int getValue() {
        return value;
    }

    public void changeBy(int amount) {
        updateValue(value + amount, true);
    }

    private void updateValue(int next, boolean vibrate) {
        next = Math.max(min, Math.min(max, next));
        if (next == value) return;
        value = next;
        if (vibrate) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
        if (listener != null) listener.onChanged(value);
        invalidate();
    }

    private float angle(float x, float y) {
        return (float) Math.toDegrees(Math.atan2(
            y - getHeight() / 2f, x - getWidth() / 2f
        ));
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float cx = getWidth() / 2f;
        float cy = getHeight() / 2f;
        float radius = Math.min(cx, cy) * 0.72f;

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(9);
        paint.setColor(0xFF343943);
        canvas.drawCircle(cx, cy, radius, paint);

        float progress = max == min ? 0 :
            (float)(value - min) / (max - min);

        paint.setColor(0xFF70D6FF);
        paint.setStrokeCap(Paint.Cap.ROUND);
        canvas.drawArc(
            new RectF(cx-radius, cy-radius, cx+radius, cy+radius),
            135, progress * 270, false, paint
        );

        for (int i = 0; i <= 20; i++) {
            float a = (float)Math.toRadians(135 + i * 13.5);
            float inner = radius - 13;
            float outer = radius - 4;
            paint.setStrokeWidth(2);
            paint.setColor(i / 20f <= progress
                ? 0xFF70D6FF : 0xFF59616E);
            canvas.drawLine(
                cx + (float)Math.cos(a) * inner,
                cy + (float)Math.sin(a) * inner,
                cx + (float)Math.cos(a) * outer,
                cy + (float)Math.sin(a) * outer,
                paint
            );
        }

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF171B24);
        canvas.drawCircle(cx, cy, radius - 18, paint);

        paint.setColor(0xFFFFFFFF);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setTextSize(25);
        paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        canvas.drawText(String.valueOf(value), cx, cy + 9, paint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float a = angle(event.getX(), event.getY());

        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                lastAngle = a;
                tracking = true;
                return true;

            case MotionEvent.ACTION_MOVE:
                if (tracking) {
                    float delta = a - lastAngle;
                    if (delta > 180) delta -= 360;
                    if (delta < -180) delta += 360;

                    int steps = (int)(delta / 12f);
                    if (steps != 0) {
                        updateValue(value + steps, true);
                        lastAngle += steps * 12f;
                    }
                }
                return true;

            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                tracking = false;
                performClick();
                return true;
        }
        return true;
    }

    @Override
    public boolean performClick() {
        super.performClick();
        return true;
    }
}
