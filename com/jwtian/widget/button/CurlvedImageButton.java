package com.jwtian.widget.button;

import android.content.Context;
import android.graphics.drawable.BitmapDrawable;
import android.util.AttributeSet;

/* loaded from: classes.dex */
public class CurlvedImageButton extends IrregularImageButton {
    public CurlvedImageButton(Context context) {
        super(context);
        init();
    }

    public CurlvedImageButton(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
    }

    public CurlvedImageButton(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init();
    }

    private void init() {
        setTouchChecker(new BitmapTouchChecker(((BitmapDrawable) getDrawable()).getBitmap()));
    }
}
