package com.jwtian.widget.button;

import android.content.Context;
import android.util.AttributeSet;

/* loaded from: classes.dex */
public class SolidImageButton extends IrregularImageButton {
    public SolidImageButton(Context context) {
        super(context);
        init();
    }

    public SolidImageButton(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
    }

    public SolidImageButton(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        init();
    }

    private void init() {
        setTouchChecker(null);
    }
}
