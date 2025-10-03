package com.jwtian.view;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorMatrix;
import android.graphics.ComposeShader;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.SweepGradient;
import android.graphics.drawable.GradientDrawable;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Toast;
import androidx.core.internal.view.SupportMenu;
import androidx.core.view.InputDeviceCompat;
import androidx.core.view.ViewCompat;
import com.jwtian.smartbt.R;
import java.util.Calendar;

/* loaded from: classes.dex */
public class ColorPickerView extends View {
    private static final boolean[] ENABLED_METHODS;
    private static final int METHOD_HS_V_PALETTE = 0;
    private static int NUM_ENABLED_METHODS = 0;
    private static final float PI = 3.1415927f;
    private static final int TEXT_HALF_SIZE = 7;
    private static final int TEXT_SIZE = 14;
    private static final int TRACKED_NONE = -1;
    private static final int TRACK_HS_PALETTE = 30;
    private static final int TRACK_SWATCH_NEW = 11;
    private static final int TRACK_SWATCH_OLD = 10;
    private static final int TRACK_VER_VALUE_SLIDER = 31;
    private Rect mBSwatchRect;
    private int[] mCoord;
    private int mDiameter;
    private int mFocusedControl;
    private Rect mGSwatchRect;
    private float[] mHSV;
    private boolean mHSVenabled;
    private int mHeight;
    private String mHexStr;
    private boolean mHexenabled;
    private Rect mHorSliderRect;
    private OnColorChangedListener mListener;
    private int mMethod;
    private Rect mNewSwatchRect;
    private int mOriginalColor;
    private Paint mOvalHueSat;
    private Rect mPaletteRect;
    private Paint mPosMarker;
    private Paint mPosSolidMarker;
    private int[] mRGB;
    private boolean mRGBenabled;
    private Rect mRSwatchRect;
    private Paint mSatFader;
    private boolean mShownYUVWarnedAlready;
    private int[] mSpectrumColors;
    private int[] mSpectrumColorsRev;
    private Paint mSwatchB;
    private Paint mSwatchG;
    private Paint mSwatchNew;
    private Paint mSwatchR;
    private Paint mText;
    private long mTimeOfLastSliderSwitch;
    private int mTracking;
    private Paint mValDimmer;
    private Bitmap mVerSliderBM;
    private Canvas mVerSliderCv;
    private int mWidth;
    private float[] mYUV;
    private boolean mYUVenabled;
    private int paletteCenterX;
    private int paletteCenterY;
    private int paletteRadius;
    private int paletteX;
    private int paletteY;
    private int pointDim;
    private int sliderGap;
    private int sliderThickness;
    private int swatchHeight;
    private int swatchWidth;
    private int viewDimX;
    private int viewDimY;
    private static int[] TEXT_HSV_POS = new int[2];
    private static int[] TEXT_RGB_POS = new int[2];
    private static int[] TEXT_YUV_POS = new int[2];
    private static int[] TEXT_HEX_POS = new int[2];
    private static int[] TEXT_CON_POS = new int[2];

    public interface OnColorChangedListener {
        void onColorChanged(int i);
    }

    private void hilightFocusedOvalPalette(Canvas canvas) {
    }

    public static boolean isGray(int i) {
        int i2 = i & 255;
        return ((i >> 16) & 255) == i2 && ((i >> 8) & 255) == i2;
    }

    private float pin(float f, float f2) {
        if (f < 0.0f) {
            return 0.0f;
        }
        return f > f2 ? f2 : f;
    }

    private float pin(float f, float f2, float f3) {
        return f < f2 ? f2 : f > f3 ? f3 : f;
    }

    private int pinToByte(int i) {
        if (i < 0) {
            return 0;
        }
        if (i > 255) {
            return 255;
        }
        return i;
    }

    private float pinToUnit(float f) {
        if (f < 0.0f) {
            return 0.0f;
        }
        if (f > 1.0f) {
            return 1.0f;
        }
        return f;
    }

    static {
        boolean[] zArr = {true};
        ENABLED_METHODS = zArr;
        NUM_ENABLED_METHODS = zArr.length;
    }

    public ColorPickerView(Context context) {
        this(context, null);
    }

    public ColorPickerView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, R.attr.colorPickerStyle);
    }

    public ColorPickerView(Context context, AttributeSet attributeSet, int i) {
        boolean[] zArr;
        super(context, attributeSet, i);
        this.paletteX = 0;
        this.paletteY = this.swatchHeight + 50;
        this.mMethod = 0;
        this.mTracking = -1;
        this.mRSwatchRect = new Rect();
        this.mGSwatchRect = new Rect();
        this.mBSwatchRect = new Rect();
        this.mNewSwatchRect = new Rect();
        this.mPaletteRect = new Rect();
        this.mHorSliderRect = new Rect();
        this.mOriginalColor = -1;
        this.mHSV = new float[3];
        this.mRGB = new int[3];
        this.mYUV = new float[3];
        this.mHexStr = "";
        this.mHSVenabled = false;
        this.mRGBenabled = true;
        this.mYUVenabled = false;
        this.mHexenabled = false;
        this.mCoord = new int[3];
        this.mFocusedControl = -1;
        this.mTimeOfLastSliderSwitch = 0L;
        this.mShownYUVWarnedAlready = false;
        this.mDiameter = 0;
        this.mWidth = 0;
        this.mHeight = 0;
        TypedArray typedArrayObtainStyledAttributes = context.obtainStyledAttributes(attributeSet, R.styleable.ColorPickerView, i, 0);
        this.mDiameter = typedArrayObtainStyledAttributes.getDimensionPixelSize(0, 0);
        this.mWidth = typedArrayObtainStyledAttributes.getDimensionPixelSize(2, 0);
        this.mHeight = typedArrayObtainStyledAttributes.getDimensionPixelSize(1, 0);
        typedArrayObtainStyledAttributes.recycle();
        Log.d("ColorPicker", "mDiameter: " + this.mDiameter);
        Log.d("ColorPicker", "mWidth: " + this.mWidth);
        Log.d("ColorPicker", "mHeight: " + this.mHeight);
        setFocusable(true);
        invalidate();
        setLayerType(1, null);
        isFocusable();
        requestFocus();
        Color.colorToHSV(this.mOriginalColor, this.mHSV);
        if (isGray(this.mOriginalColor)) {
            this.mHSV[1] = 0.0f;
        }
        updateAllFromHSV();
        NUM_ENABLED_METHODS = 0;
        int i2 = 0;
        while (true) {
            zArr = ENABLED_METHODS;
            if (i2 >= zArr.length) {
                break;
            }
            if (zArr[i2]) {
                NUM_ENABLED_METHODS++;
            }
            i2++;
        }
        if (NUM_ENABLED_METHODS == 0) {
            Toast.makeText(getContext(), "No color picker methods enabled.", 0).show();
        }
        int i3 = this.mWidth;
        if (i3 <= this.mHeight) {
            int i4 = this.mDiameter;
            int i5 = i4 / 6;
            this.sliderThickness = i5;
            this.sliderGap = i5 / 2;
            int i6 = i4 / 2;
            this.paletteRadius = i6;
            this.pointDim = i4 / 10;
            this.paletteCenterX = i6;
            this.paletteCenterY = i6;
            this.paletteX = ((i3 - i4) / 2) + 0;
            int i7 = (i3 - i4) / 2;
            this.swatchHeight = i7;
            this.swatchWidth = i7;
            this.paletteY = 0;
            this.mHSVenabled = zArr[0];
            int i8 = i7 / 3;
            int i9 = 0 + i8;
            this.mRSwatchRect.set(0, 0, (i7 + 0) - 1, i9 - 1);
            int i10 = i9 + i8;
            this.mGSwatchRect.set(0, i9, (this.swatchWidth + 0) - 1, i10 - 1);
            this.mBSwatchRect.set(0, i10, (this.swatchWidth + 0) - 1, (i10 + i8) - 1);
            int i11 = i10 + 5 + i8;
            this.mNewSwatchRect.set(0, i11, (this.swatchWidth + 0) - 1, (this.swatchHeight + i11) - 1);
            Rect rect = this.mPaletteRect;
            int i12 = this.paletteX;
            int i13 = this.paletteY;
            int i14 = this.mDiameter;
            rect.set(i12, i13, i12 + i14, i14 + i13);
            Rect rect2 = this.mHorSliderRect;
            int i15 = this.paletteX;
            int i16 = this.paletteY;
            int i17 = this.mDiameter;
            int i18 = this.sliderGap;
            rect2.set(i15, i16 + i17 + i18, i15 + i17, i16 + i17 + this.sliderThickness + i18);
            int[] iArr = TEXT_RGB_POS;
            iArr[0] = 0;
            iArr[1] = this.paletteY;
            int[] iArr2 = TEXT_CON_POS;
            iArr2[0] = 0;
            iArr2[1] = 20;
            this.viewDimX = this.mWidth;
            this.viewDimY = this.mHeight;
        } else {
            this.swatchWidth = 110;
            this.paletteX = 110;
            this.paletteY = 0;
            this.mHSVenabled = zArr[0];
            Math.ceil(NUM_ENABLED_METHODS / 4.0f);
            Rect rect3 = this.mNewSwatchRect;
            int i19 = this.swatchHeight;
            rect3.set(0, i19 + 98, this.swatchWidth, (i19 * 2) + 98);
            Rect rect4 = this.mPaletteRect;
            int i20 = this.swatchWidth;
            int i21 = this.paletteY;
            int i22 = this.mDiameter;
            rect4.set(i20, i21, i20 + i22, i22 + i21);
            Rect rect5 = this.mHorSliderRect;
            int i23 = this.swatchWidth;
            int i24 = this.mDiameter;
            int i25 = this.paletteY;
            rect5.set(i23 + i24, i25, i23 + i24 + this.sliderThickness, i24 + i25);
            this.viewDimX = this.mWidth;
            this.viewDimY = this.mHeight;
        }
        this.mSpectrumColors = new int[]{SupportMenu.CATEGORY_MASK, InputDeviceCompat.SOURCE_ANY, -16711936, -16711681, -16776961, -65281, SupportMenu.CATEGORY_MASK};
        this.mSpectrumColorsRev = new int[]{SupportMenu.CATEGORY_MASK, -65281, -16776961, -16711681, -16711936, InputDeviceCompat.SOURCE_ANY, SupportMenu.CATEGORY_MASK};
        Paint paint = new Paint(1);
        this.mSwatchR = paint;
        paint.setStyle(Paint.Style.FILL);
        this.mSwatchR.setColor(SupportMenu.CATEGORY_MASK);
        Paint paint2 = new Paint(1);
        this.mSwatchG = paint2;
        paint2.setStyle(Paint.Style.FILL);
        this.mSwatchG.setColor(-16711936);
        Paint paint3 = new Paint(1);
        this.mSwatchB = paint3;
        paint3.setStyle(Paint.Style.FILL);
        this.mSwatchB.setColor(-16776961);
        Paint paint4 = new Paint(1);
        this.mSwatchNew = paint4;
        paint4.setStyle(Paint.Style.FILL);
        this.mSwatchNew.setColor(Color.HSVToColor(this.mHSV));
        ComposeShader composeShader = new ComposeShader(new SweepGradient(0.0f, 0.0f, this.mSpectrumColorsRev, (float[]) null), new RadialGradient(0.0f, 0.0f, this.paletteCenterX, -1, ViewCompat.MEASURED_STATE_MASK, Shader.TileMode.CLAMP), PorterDuff.Mode.SCREEN);
        Paint paint5 = new Paint(1);
        this.mOvalHueSat = paint5;
        paint5.setShader(composeShader);
        this.mOvalHueSat.setStyle(Paint.Style.FILL);
        this.mOvalHueSat.setDither(true);
        this.mVerSliderBM = Bitmap.createBitmap(this.mDiameter, this.sliderThickness, Bitmap.Config.RGB_565);
        this.mVerSliderCv = new Canvas(this.mVerSliderBM);
        Paint paint6 = new Paint(1);
        this.mSatFader = paint6;
        paint6.setStyle(Paint.Style.FILL);
        this.mSatFader.setDither(true);
        this.mSatFader.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SCREEN));
        Paint paint7 = new Paint(1);
        this.mValDimmer = paint7;
        paint7.setStyle(Paint.Style.FILL);
        this.mValDimmer.setDither(true);
        this.mValDimmer.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.MULTIPLY));
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setYUV2RGB();
        float[] array = colorMatrix.getArray();
        float[] fArr = {0.5f, -0.5f, 0.5f};
        int[] iArr3 = new int[3];
        matrixProductToByte(array, fArr, iArr3);
        Color.rgb(iArr3[0], iArr3[1], iArr3[2]);
        fArr[1] = 0.5f;
        matrixProductToByte(array, fArr, iArr3);
        Color.rgb(iArr3[0], iArr3[1], iArr3[2]);
        fArr[1] = -0.5f;
        fArr[2] = -0.5f;
        matrixProductToByte(array, fArr, iArr3);
        Color.rgb(iArr3[0], iArr3[1], iArr3[2]);
        fArr[1] = 0.5f;
        matrixProductToByte(array, fArr, iArr3);
        Color.rgb(iArr3[0], iArr3[1], iArr3[2]);
        Paint paint8 = new Paint(1);
        this.mPosMarker = paint8;
        paint8.setStyle(Paint.Style.STROKE);
        this.mPosMarker.setStrokeWidth(2.0f);
        Paint paint9 = new Paint(1);
        this.mPosSolidMarker = paint9;
        paint9.setStyle(Paint.Style.FILL);
        this.mPosSolidMarker.setStrokeWidth(2.0f);
        Paint paint10 = new Paint(1);
        this.mText = paint10;
        paint10.setTextSize(getResources().getDisplayMetrics().density * 12.0f);
        this.mText.setColor(-1);
        initUI();
    }

    public static boolean isGray(int[] iArr) {
        int i = iArr[1];
        int i2 = iArr[0];
        return i == i2 && iArr[2] == i2;
    }

    public void setOnColorChangedListener(OnColorChangedListener onColorChangedListener) {
        this.mListener = onColorChangedListener;
    }

    @Override // android.view.View
    protected void onDraw(Canvas canvas) {
        if (this.mMethod == 0) {
            drawHSV1Palette(canvas);
        }
    }

    private void drawConStatus(Canvas canvas) {
        canvas.drawText("Accept", (this.mNewSwatchRect.left + (this.swatchWidth / 2)) - (this.mText.measureText("Accept") / 2.0f), this.mNewSwatchRect.top + 16, this.mText);
    }

    private void drawSwatches(Canvas canvas) {
        canvas.drawRect(this.mRSwatchRect, this.mSwatchR);
        canvas.drawRect(this.mGSwatchRect, this.mSwatchG);
        canvas.drawRect(this.mBSwatchRect, this.mSwatchB);
        canvas.drawRect(this.mNewSwatchRect, this.mSwatchNew);
    }

    private void writeColorParams(Canvas canvas) {
        int i = this.swatchWidth / 3;
        if (this.mRGBenabled) {
            String str = "R: " + this.mRGB[0];
            int[] iArr = TEXT_RGB_POS;
            canvas.drawText(str, iArr[0], (iArr[1] + i) - 1, this.mText);
            String str2 = "G: " + this.mRGB[1];
            int[] iArr2 = TEXT_RGB_POS;
            canvas.drawText(str2, iArr2[0], (iArr2[1] + (i * 2)) - 1, this.mText);
            String str3 = "B: " + this.mRGB[2];
            int[] iArr3 = TEXT_RGB_POS;
            canvas.drawText(str3, iArr3[0], (iArr3[1] + (i * 3)) - 1, this.mText);
        }
        if (this.mYUVenabled) {
            String str4 = "Y: " + Integer.toString((int) (this.mYUV[0] * 255.0f));
            int[] iArr4 = TEXT_YUV_POS;
            canvas.drawText(str4, iArr4[0], iArr4[1] + 14, this.mText);
            String str5 = "U: " + Integer.toString((int) ((this.mYUV[1] + 0.5f) * 255.0f));
            int[] iArr5 = TEXT_YUV_POS;
            canvas.drawText(str5, iArr5[0], iArr5[1] + 28, this.mText);
            String str6 = "V: " + Integer.toString((int) ((this.mYUV[2] + 0.5f) * 255.0f));
            int[] iArr6 = TEXT_YUV_POS;
            canvas.drawText(str6, iArr6[0], iArr6[1] + 42, this.mText);
        }
        if (this.mHexenabled) {
            String str7 = "#" + this.mHexStr;
            int[] iArr7 = TEXT_HEX_POS;
            canvas.drawText(str7, iArr7[0], iArr7[1] + 14, this.mText);
        }
    }

    private void mark2DPalette(Canvas canvas, int i, int i2) {
        int i3 = this.pointDim / 2;
        this.mPosSolidMarker.setColor(-3355444);
        canvas.drawOval(new RectF(i - i3, i2 - i3, i + i3, i2 + i3), this.mPosSolidMarker);
    }

    private void markVerSlider(Canvas canvas, int i) {
        this.mPosMarker.setColor(ViewCompat.MEASURED_STATE_MASK);
        canvas.drawRect(new Rect(0, i - 2, this.sliderThickness, i + 3), this.mPosMarker);
        this.mPosMarker.setColor(-1);
        canvas.drawRect(new Rect(0, i, this.sliderThickness, i + 1), this.mPosMarker);
    }

    private void markHorSlider(Canvas canvas, int i) {
        this.mPosMarker.setColor(ViewCompat.MEASURED_STATE_MASK);
        canvas.drawRect(new Rect(i - 2, 0, i + 3, this.sliderThickness), this.mPosMarker);
        this.mPosMarker.setColor(-1);
        canvas.drawRect(new Rect(i, 0, i + 1, this.sliderThickness), this.mPosMarker);
    }

    private void hilightFocusedVerSlider(Canvas canvas) {
        this.mPosMarker.setColor(-1);
        canvas.drawRect(new Rect(0, 0, this.sliderThickness, this.mDiameter), this.mPosMarker);
        this.mPosMarker.setColor(ViewCompat.MEASURED_STATE_MASK);
        canvas.drawRect(new Rect(2, 2, this.sliderThickness - 2, this.mDiameter - 2), this.mPosMarker);
    }

    private void hilightFocusedHorSlider(Canvas canvas) {
        this.mPosMarker.setColor(-1);
        canvas.drawRect(new Rect(0, 0, this.mDiameter, this.sliderThickness), this.mPosMarker);
        this.mPosMarker.setColor(ViewCompat.MEASURED_STATE_MASK);
        canvas.drawRect(new Rect(2, 2, this.mDiameter - 2, this.sliderThickness - 2), this.mPosMarker);
    }

    private void hilightFocusedSquarePalette(Canvas canvas) {
        this.mPosMarker.setColor(-1);
        int i = this.mDiameter;
        canvas.drawRect(new Rect(0, 0, i, i), this.mPosMarker);
        this.mPosMarker.setColor(ViewCompat.MEASURED_STATE_MASK);
        int i2 = this.mDiameter;
        canvas.drawRect(new Rect(2, 2, i2 - 2, i2 - 2), this.mPosMarker);
    }

    private void drawHSV1Palette(Canvas canvas) {
        canvas.save();
        canvas.translate(this.paletteX, this.paletteY);
        canvas.translate(this.paletteCenterX, this.paletteCenterY);
        int i = this.paletteRadius;
        canvas.drawOval(new RectF(-i, -i, i, i), this.mOvalHueSat);
        int i2 = this.paletteRadius;
        canvas.drawOval(new RectF(-i2, -i2, i2, i2), this.mValDimmer);
        if (this.mFocusedControl == 0) {
            hilightFocusedOvalPalette(canvas);
        }
        int[] iArr = this.mCoord;
        mark2DPalette(canvas, iArr[0], iArr[1]);
        canvas.translate(-this.paletteCenterX, -this.paletteCenterY);
        canvas.restore();
    }

    private void initUI() {
        int i;
        while (true) {
            i = this.mMethod;
            boolean[] zArr = ENABLED_METHODS;
            if (i >= zArr.length - 1 || zArr[i]) {
                break;
            } else {
                this.mMethod = i + 1;
            }
        }
        if (i == 0) {
            initHSV1Palette();
        }
        this.mFocusedControl = 0;
    }

    private void initHSV1Palette() {
        setOvalValDimmer();
        float[] fArr = this.mHSV;
        float f = 6.2831855f - (fArr[0] / 57.295776f);
        float f2 = fArr[1] * this.paletteRadius;
        int[] iArr = this.mCoord;
        double d = f;
        double dCos = Math.cos(d);
        double d2 = f2;
        Double.isNaN(d2);
        iArr[0] = (int) (dCos * d2);
        int[] iArr2 = this.mCoord;
        double dSin = Math.sin(d);
        Double.isNaN(d2);
        iArr2[1] = (int) (dSin * d2);
        int[] iArr3 = this.mCoord;
        int i = this.mDiameter;
        iArr3[2] = i - ((int) (this.mHSV[2] * i));
    }

    private void setOvalValDimmer() {
        float[] fArr = this.mHSV;
        this.mValDimmer.setColor(Color.HSVToColor(new float[]{fArr[0], 0.0f, fArr[2]}));
    }

    private void setVerValSlider() {
        float[] fArr = this.mHSV;
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{Color.HSVToColor(new float[]{fArr[0], fArr[1], 1.0f}), ViewCompat.MEASURED_STATE_MASK});
        gradientDrawable.setDither(true);
        gradientDrawable.setLevel(10000);
        gradientDrawable.setBounds(0, 0, this.mDiameter, this.sliderThickness);
        gradientDrawable.draw(this.mVerSliderCv);
    }

    @Override // android.view.View
    protected void onMeasure(int i, int i2) {
        setMeasuredDimension(this.viewDimX, this.viewDimY);
    }

    public int sliderPosTo255(int i) {
        return pinToByte((int) ((i / this.mDiameter) * 255.0f));
    }

    private int round(double d) {
        return (int) Math.round(d);
    }

    private void matrixProductToByte(float[] fArr, float[] fArr2, int[] iArr) {
        iArr[0] = pinToByte(round(((fArr[0] * fArr2[0]) + (fArr[1] * fArr2[1]) + (fArr[2] * fArr2[2])) * 255.0f));
        iArr[1] = pinToByte(round(((fArr[5] * fArr2[0]) + (fArr[6] * fArr2[1]) + (fArr[7] * fArr2[2])) * 255.0f));
        iArr[2] = pinToByte(round(((fArr[10] * fArr2[0]) + (fArr[11] * fArr2[1]) + (fArr[12] * fArr2[2])) * 255.0f));
    }

    private int ave(int i, int i2, float f) {
        return i + round(f * (i2 - i));
    }

    private int interpColor(int[] iArr, float f) {
        if (f <= 0.0f) {
            return iArr[0];
        }
        if (f >= 1.0f) {
            return iArr[iArr.length - 1];
        }
        float length = f * (iArr.length - 1);
        int i = (int) length;
        float f2 = length - i;
        int i2 = iArr[i];
        int i3 = iArr[i + 1];
        return Color.argb(ave(Color.alpha(i2), Color.alpha(i3), f2), ave(Color.red(i2), Color.red(i3), f2), ave(Color.green(i2), Color.green(i3), f2), ave(Color.blue(i2), Color.blue(i3), f2));
    }

    private void HSV2RGB(float[] fArr, float[] fArr2) {
        float f = fArr[0];
        float f2 = (f / 60.0f) - (((int) f) / 60);
        float f3 = fArr[2];
        float f4 = fArr[1];
        float f5 = (1.0f - f4) * f3;
        float f6 = (1.0f - (f2 * f4)) * f3;
        float f7 = (1.0f - ((1.0f - f2) * f4)) * f3;
        int i = (((int) f) / 60) % 6;
        if (i == 0) {
            fArr2[0] = f3;
            fArr2[1] = f7;
            fArr2[2] = f5;
            return;
        }
        if (i == 1) {
            fArr2[0] = f6;
            fArr2[1] = f3;
            fArr2[2] = f5;
            return;
        }
        if (i == 2) {
            fArr2[0] = f5;
            fArr2[1] = f3;
            fArr2[2] = f7;
            return;
        }
        if (i == 3) {
            fArr2[0] = f5;
            fArr2[1] = f6;
            fArr2[2] = f3;
        } else if (i == 4) {
            fArr2[0] = f7;
            fArr2[1] = f5;
            fArr2[2] = f3;
        } else {
            if (i != 5) {
                return;
            }
            fArr2[0] = f3;
            fArr2[1] = f5;
            fArr2[2] = f6;
        }
    }

    @Override // android.view.View
    public boolean dispatchTrackballEvent(MotionEvent motionEvent) {
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        Calendar.getInstance().getTimeInMillis();
        int historySize = motionEvent.getHistorySize() + 1;
        if (motionEvent.getAction() == 2 && this.mMethod == 0) {
            int i = this.mFocusedControl;
            if (i == 0) {
                changeHSPalette(x, y, historySize);
            } else if (i == 1) {
                if (y < 0.0f) {
                    changeSlider(i, true, historySize);
                } else if (y > 0.0f) {
                    changeSlider(i, false, historySize);
                }
            }
        }
        return true;
    }

    private void changeHSPalette(float f, float f2, int i) {
        int i2 = f < 0.0f ? -i : f > 0.0f ? i : 0;
        if (f2 < 0.0f) {
            i = -i;
        } else if (f2 <= 0.0f) {
            i = 0;
        }
        int[] iArr = this.mCoord;
        int i3 = iArr[0] + i2;
        iArr[0] = i3;
        int i4 = iArr[1] + i;
        iArr[1] = i4;
        int i5 = this.paletteRadius;
        if (i3 < (-i5)) {
            iArr[0] = -i5;
        } else if (i3 > i5) {
            iArr[0] = i5;
        }
        if (i4 < (-i5)) {
            iArr[1] = -i5;
        } else if (i4 > i5) {
            iArr[1] = i5;
        }
        int i6 = iArr[0];
        int i7 = iArr[1];
        float fSqrt = (float) Math.sqrt((i6 * i6) + (i7 * i7));
        int i8 = this.paletteRadius;
        if (fSqrt > i8) {
            fSqrt = i8;
        }
        int[] iArr2 = this.mCoord;
        float fAtan2 = (float) Math.atan2(iArr2[1], iArr2[0]);
        float f3 = fAtan2 / 6.2831855f;
        if (f3 < 0.0f) {
            f3 += 1.0f;
        }
        int[] iArr3 = this.mCoord;
        double d = fAtan2;
        double dCos = Math.cos(d);
        double d2 = fSqrt;
        Double.isNaN(d2);
        iArr3[0] = round(dCos * d2);
        int[] iArr4 = this.mCoord;
        double dSin = Math.sin(d);
        Double.isNaN(d2);
        iArr4[1] = round(dSin * d2);
        float[] fArr = new float[3];
        Color.colorToHSV(interpColor(this.mSpectrumColorsRev, f3), fArr);
        float[] fArr2 = this.mHSV;
        fArr2[0] = fArr[0];
        fArr2[1] = fSqrt / this.paletteRadius;
        updateAllFromHSV();
        this.mSwatchNew.setColor(Color.HSVToColor(this.mHSV));
        invalidate();
    }

    private void changeSlider(int i, boolean z, int i2) {
        if (this.mMethod == 0) {
            float[] fArr = this.mHSV;
            float f = fArr[2];
            if (!z) {
                i2 = -i2;
            }
            float f2 = f + (i2 / 256.0f);
            fArr[2] = f2;
            fArr[2] = pinToUnit(f2);
            updateAllFromHSV();
            int[] iArr = this.mCoord;
            int i3 = this.mDiameter;
            float[] fArr2 = this.mHSV;
            iArr[2] = i3 - ((int) (fArr2[2] * i3));
            this.mSwatchNew.setColor(Color.HSVToColor(fArr2));
            setOvalValDimmer();
            invalidate();
        }
    }

    private void updateHSVfromRGB() {
        int[] iArr = this.mRGB;
        Color.RGBToHSV(iArr[0], iArr[1], iArr[2], this.mHSV);
        if (isGray(this.mRGB)) {
            this.mHSV[1] = 0.0f;
        }
    }

    private void updateHSVfromYUV() {
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setYUV2RGB();
        matrixProductToByte(colorMatrix.getArray(), this.mYUV, this.mRGB);
        updateHSVfromRGB();
    }

    private void updateRGBfromHSV() {
        int iHSVToColor = Color.HSVToColor(this.mHSV);
        this.mRGB[0] = Color.red(iHSVToColor);
        this.mRGB[1] = Color.green(iHSVToColor);
        this.mRGB[2] = Color.blue(iHSVToColor);
    }

    private void updateRGBfromYUV() {
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setYUV2RGB();
        matrixProductToByte(colorMatrix.getArray(), this.mYUV, this.mRGB);
    }

    private void updateYUVfromRGB() {
        int[] iArr = this.mRGB;
        float f = iArr[0] / 255.0f;
        float f2 = iArr[1] / 255.0f;
        float f3 = iArr[2] / 255.0f;
        ColorMatrix colorMatrix = new ColorMatrix();
        colorMatrix.setRGB2YUV();
        float[] array = colorMatrix.getArray();
        float[] fArr = this.mYUV;
        float f4 = (array[0] * f) + (array[1] * f2) + (array[2] * f3);
        fArr[0] = f4;
        fArr[0] = pinToUnit(f4);
        float[] fArr2 = this.mYUV;
        float f5 = (array[5] * f) + (array[6] * f2) + (array[7] * f3);
        fArr2[1] = f5;
        fArr2[1] = pin(f5, -0.5f, 0.5f);
        float[] fArr3 = this.mYUV;
        float f6 = (array[10] * f) + (array[11] * f2) + (array[12] * f3);
        fArr3[2] = f6;
        fArr3[2] = pin(f6, -0.5f, 0.5f);
    }

    private void updateHexFromHSV() {
        String upperCase = Integer.toHexString(Color.HSVToColor(this.mHSV)).toUpperCase();
        this.mHexStr = upperCase;
        this.mHexStr = upperCase.substring(2, upperCase.length());
    }

    private void updateAllFromHSV() {
        if (this.mRGBenabled || this.mYUVenabled) {
            updateRGBfromHSV();
        }
        if (this.mYUVenabled) {
            updateYUVfromRGB();
        }
        if (this.mRGBenabled) {
            updateHexFromHSV();
        }
    }

    private void updateAllFromRGB() {
        if (this.mHSVenabled || this.mHexenabled) {
            updateHSVfromRGB();
        }
        if (this.mYUVenabled) {
            updateYUVfromRGB();
        }
        if (this.mHexenabled) {
            updateHexFromHSV();
        }
    }

    private void updateAllFromYUV() {
        if (this.mRGBenabled || this.mHSVenabled || this.mHexenabled) {
            updateRGBfromYUV();
        }
        if (this.mHSVenabled) {
            updateHSVfromRGB();
        }
        if (this.mHexenabled) {
            updateHexFromHSV();
        }
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        float x = motionEvent.getX();
        float y = motionEvent.getY();
        pin(round(x - this.paletteX), this.mDiameter);
        pin(round(y - this.paletteY), this.mDiameter);
        float f = (x - this.paletteX) - this.paletteCenterX;
        float f2 = (y - this.paletteY) - this.paletteCenterY;
        double d = x;
        double d2 = y;
        boolean zContains = this.mNewSwatchRect.contains(round(d), round(d2));
        float fSqrt = (float) Math.sqrt((f * f) + (f2 * f2));
        int i = this.paletteRadius;
        boolean z = fSqrt <= ((float) i);
        if (fSqrt > i) {
            fSqrt = i;
        }
        this.mPaletteRect.contains(round(d), round(d2));
        boolean zContains2 = this.mHorSliderRect.contains(round(d), round(d2));
        int action = motionEvent.getAction();
        if (action != 0) {
            if (action == 1) {
                getParent().requestDisallowInterceptTouchEvent(false);
                this.mListener.onColorChanged(this.mSwatchNew.getColor());
                this.mTracking = -1;
            } else if (action == 2) {
            }
            return true;
        }
        this.mTracking = -1;
        if (zContains) {
            this.mTracking = 11;
        } else if (this.mMethod == 0) {
            if (z) {
                this.mTracking = 30;
                this.mFocusedControl = 0;
                getParent().requestDisallowInterceptTouchEvent(true);
            } else if (zContains2) {
                this.mTracking = 31;
                this.mFocusedControl = 1;
                getParent().requestDisallowInterceptTouchEvent(true);
            }
        }
        if (this.mTracking == 30) {
            float fAtan2 = (float) Math.atan2(f2, f);
            float f3 = fAtan2 / 6.2831855f;
            if (f3 < 0.0f) {
                f3 += 1.0f;
            }
            int[] iArr = this.mCoord;
            double d3 = fAtan2;
            double dCos = Math.cos(d3);
            double d4 = fSqrt;
            Double.isNaN(d4);
            iArr[0] = round(dCos * d4);
            int[] iArr2 = this.mCoord;
            double dSin = Math.sin(d3);
            Double.isNaN(d4);
            iArr2[1] = round(dSin * d4);
            int iInterpColor = interpColor(this.mSpectrumColorsRev, f3);
            float[] fArr = new float[3];
            Color.colorToHSV(iInterpColor, fArr);
            float[] fArr2 = this.mHSV;
            fArr2[0] = fArr[0];
            fArr2[1] = fSqrt / this.paletteRadius;
            updateAllFromHSV();
            this.mSwatchNew.setColor(Color.HSVToColor(this.mHSV));
            this.mListener.onColorChanged(this.mSwatchNew.getColor());
            invalidate();
        }
        return true;
    }

    public void setColor(int i) {
        this.mSwatchNew.setColor(i);
        this.mListener.onColorChanged(i);
        invalidate();
    }
}
