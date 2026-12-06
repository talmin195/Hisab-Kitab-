package com.example.hisabkitab;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

public class SpotlightView extends View {
    private View target;
    private final Paint clear = new Paint(Paint.ANTI_ALIAS_FLAG);

    public SpotlightView(Context c, AttributeSet a) {
        super(c, a);
        setLayerType(LAYER_TYPE_SOFTWARE, null);
        clear.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
    }

    public void setTarget(View t) {
        target = t;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        canvas.drawColor(0xB3000000);
        if (target == null) return;
        int[] a = new int[2], b = new int[2];
        getLocationInWindow(a);
        target.getLocationInWindow(b);
        float cx = b[0] - a[0] + target.getWidth() / 2f;
        float cy = b[1] - a[1] + target.getHeight() / 2f;
        float r = Math.max(target.getWidth(), target.getHeight()) / 2f + Store.dp(getContext(), 8);
        canvas.drawCircle(cx, cy, r, clear);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        return true;
    }
}