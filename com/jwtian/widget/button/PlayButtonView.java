package com.jwtian.widget.button;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

/* loaded from: classes.dex */
public class PlayButtonView extends View {
    private int RectBottom;
    private int RectLeft;
    private int RectRight;
    private int RectTOP;
    private int color;
    private boolean isMeasured;
    private boolean isPlaying;
    private OnStatusChangeListener onStatusChangeListener;
    private Paint paintA;
    private Paint paintB;
    private Paint paintC;
    private Path path;
    private Point pointA;
    private Point pointB;
    private Point pointC;
    private int progress;
    private RectF rectF;
    private RectF rectF2;
    private int viewCenterX;
    private int viewCenterY;
    private int viewHalfLength;

    public interface OnStatusChangeListener {
        void pause();

        void play();
    }

    public PlayButtonView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.pointA = new Point();
        this.pointB = new Point();
        this.pointC = new Point();
        this.path = new Path();
        this.rectF = new RectF();
        this.rectF2 = new RectF();
        this.isPlaying = false;
        this.isMeasured = false;
        this.color = -65383;
        this.paintA = new Paint();
        this.paintB = new Paint();
        this.paintC = new Paint();
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        super.onMeasure(i, i2);
        if (this.isMeasured) {
            return;
        }
        getWidthAndHeight();
        this.isMeasured = true;
    }

    private void getWidthAndHeight() {
        int measuredHeight = getMeasuredHeight();
        int measuredWidth = getMeasuredWidth();
        int i = measuredWidth / 2;
        this.viewCenterX = i;
        int i2 = measuredHeight / 2;
        this.viewCenterY = i2;
        if (measuredHeight >= measuredWidth) {
            i2 = i;
        }
        this.viewHalfLength = i2;
        int i3 = i2 / 15;
        int i4 = i2 / 8;
        int i5 = i3 / 2;
        this.rectF.left = i - (i2 - i5);
        this.rectF.top = this.viewCenterY - (this.viewHalfLength - i5);
        this.rectF.right = this.viewCenterX + (this.viewHalfLength - i5);
        this.rectF.bottom = this.viewCenterY + (this.viewHalfLength - i5);
        int i6 = i4 / 2;
        this.rectF2.left = this.viewCenterX - (this.viewHalfLength - i6);
        this.rectF2.top = this.viewCenterY - (this.viewHalfLength - i6);
        this.rectF2.right = this.viewCenterX + (this.viewHalfLength - i6);
        this.rectF2.bottom = this.viewCenterY + (this.viewHalfLength - i6);
        this.paintA.setColor(this.color);
        this.paintA.setStrokeWidth(i3);
        this.paintA.setAntiAlias(true);
        this.paintA.setStyle(Paint.Style.STROKE);
        this.paintB.setColor(this.color);
        this.paintB.setStrokeWidth(i4);
        this.paintB.setAntiAlias(true);
        this.paintB.setStyle(Paint.Style.STROKE);
        this.paintC.setColor(this.color);
        this.paintC.setStrokeWidth(1.0f);
        this.paintC.setAntiAlias(true);
        this.paintC.setStyle(Paint.Style.FILL);
        this.pointA.x = this.viewCenterX + (this.viewHalfLength / 2);
        this.pointA.y = this.viewCenterY;
        double dSin = Math.sin(Math.toRadians(60.0d));
        double dCos = Math.cos(Math.toRadians(60.0d));
        Point point = this.pointB;
        int i7 = this.viewCenterX;
        double d = i7;
        double d2 = this.viewHalfLength;
        Double.isNaN(d2);
        Double.isNaN(d);
        double d3 = d - (d2 * dCos);
        double d4 = i7;
        Double.isNaN(d4);
        point.x = (float) ((d3 + d4) / 2.0d);
        Point point2 = this.pointB;
        int i8 = this.viewCenterY;
        double d5 = i8;
        double d6 = this.viewHalfLength;
        Double.isNaN(d6);
        Double.isNaN(d5);
        double d7 = d5 - (d6 * dSin);
        double d8 = i8;
        Double.isNaN(d8);
        point2.y = (float) ((d7 + d8) / 2.0d);
        Point point3 = this.pointC;
        int i9 = this.viewCenterX;
        double d9 = i9;
        double d10 = this.viewHalfLength;
        Double.isNaN(d10);
        Double.isNaN(d9);
        double d11 = d9 - (dCos * d10);
        double d12 = i9;
        Double.isNaN(d12);
        point3.x = (float) ((d11 + d12) / 2.0d);
        Point point4 = this.pointC;
        int i10 = this.viewCenterY;
        double d13 = i10;
        double d14 = this.viewHalfLength;
        Double.isNaN(d14);
        Double.isNaN(d13);
        double d15 = i10;
        Double.isNaN(d15);
        point4.y = (float) (((d13 + (dSin * d14)) + d15) / 2.0d);
        int i11 = this.viewCenterX;
        int i12 = this.viewHalfLength;
        this.RectLeft = i11 - (i12 / 3);
        int i13 = this.viewCenterY;
        this.RectTOP = i13 - (i12 / 3);
        this.RectRight = i11 + (i12 / 3);
        this.RectBottom = i13 + (i12 / 3);
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawArc(this.rectF, 0.0f, 360.0f, false, this.paintA);
        canvas.drawArc(this.rectF2, -90.0f, this.progress * 3.6f, false, this.paintB);
        if (this.isPlaying) {
            canvas.drawRect(this.RectLeft, this.RectTOP, this.RectRight, this.RectBottom, this.paintC);
            return;
        }
        this.path.reset();
        this.path.moveTo(this.pointA.x, this.pointA.y);
        this.path.lineTo(this.pointB.x, this.pointB.y);
        this.path.lineTo(this.pointC.x, this.pointC.y);
        this.path.close();
        canvas.drawPath(this.path, this.paintC);
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            this.isPlaying = !this.isPlaying;
            invalidate();
            if (this.isPlaying) {
                this.onStatusChangeListener.play();
            } else {
                this.onStatusChangeListener.pause();
            }
        }
        return super.onTouchEvent(motionEvent);
    }

    public void setProgress(int i) {
        if (i < 0) {
            i = 0;
        }
        if (i > 100) {
            i = 100;
        }
        this.progress = i;
        invalidate();
    }

    public void setPlaying(boolean z) {
        this.isPlaying = z;
        invalidate();
    }

    public void setOnStatusChangeListener(OnStatusChangeListener onStatusChangeListener) {
        this.onStatusChangeListener = onStatusChangeListener;
    }

    private class Point {
        float x;
        float y;

        private Point() {
        }
    }
}
