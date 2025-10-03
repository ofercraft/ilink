package com.jwtian.widget.button;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import com.jwtian.smartbt.R;
import com.jwtian.utils.DensityUtils;

/* loaded from: classes.dex */
public class MyRadioButton extends LinearLayout {
    private static final int total = 3;
    private Button[] btns;
    private RadioBtnOnClick mRadioBtnOnClick;
    private int selectedPosition;
    private int selectedflag;

    public interface RadioBtnOnClick {
        void click(int i);
    }

    public MyRadioButton(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        this.selectedPosition = -1;
        this.selectedflag = 0;
        init(context, 3);
    }

    public MyRadioButton(Context context) {
        super(context);
        this.selectedPosition = -1;
        this.selectedflag = 0;
        init(context, 3);
    }

    public MyRadioButton(Context context, int i) {
        super(context);
        this.selectedPosition = -1;
        this.selectedflag = 0;
        init(context, i);
    }

    private void init(Context context, int i) {
        setOrientation(0);
        setViews(context, i);
    }

    private void setViews(Context context, int i) {
        this.btns = new Button[i];
        int i2 = 0;
        while (i2 < i) {
            Button button = new Button(context);
            StringBuilder sb = new StringBuilder();
            int i3 = i2 + 1;
            sb.append(i3);
            sb.append("");
            button.setText(sb.toString());
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2);
            layoutParams.setMargins(40, 0, 40, 0);
            layoutParams.weight = 1.0f;
            button.setBackgroundResource(R.drawable.selector_radio_btn);
            button.setMinHeight((int) DensityUtils.px2dp(context, 20.0f));
            button.setGravity(17);
            this.btns[i2] = button;
            button.setTag(Integer.valueOf(i2));
            button.setOnClickListener(new View.OnClickListener() { // from class: com.jwtian.widget.button.MyRadioButton.1
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (MyRadioButton.this.selectedPosition == ((Integer) view.getTag()).intValue()) {
                        if (MyRadioButton.this.selectedflag == 1) {
                            view.setSelected(false);
                            MyRadioButton.this.selectedflag = 0;
                        } else {
                            view.setSelected(true);
                            MyRadioButton.this.selectedflag = 1;
                        }
                    } else {
                        view.setSelected(true);
                        MyRadioButton.this.selectedflag = 1;
                        MyRadioButton.this.selectedPosition = ((Integer) view.getTag()).intValue();
                    }
                    MyRadioButton.this.setSelectedFalse(((Integer) view.getTag()).intValue());
                    if (MyRadioButton.this.mRadioBtnOnClick != null) {
                        MyRadioButton.this.mRadioBtnOnClick.click(MyRadioButton.this.selectedPosition);
                    }
                }
            });
            addView(button, layoutParams);
            i2 = i3;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setSelectedFalse(int i) {
        Button button;
        int i2 = 0;
        while (true) {
            Button[] buttonArr = this.btns;
            if (i2 >= buttonArr.length) {
                return;
            }
            if (i2 != i && (button = buttonArr[i2]) != null) {
                button.setSelected(false);
            }
            i2++;
        }
    }

    public int getSelected() {
        return this.selectedflag;
    }

    public int getSelectedPosition() {
        return this.selectedPosition;
    }

    public void setSelectedPosition(int i) {
        this.btns[i].setSelected(true);
        setSelectedFalse(i);
        this.selectedPosition = i;
    }

    public void setunSelectedPosition(int i) {
        this.btns[i].setSelected(false);
        this.selectedPosition = -1;
    }

    public void setButtonText(int i, String str) {
        if (i >= 0) {
            this.btns[i].setText(str);
        }
    }

    public void setButtonText(String str) {
        int i = this.selectedPosition;
        if (i >= 0) {
            this.btns[i].setText(str);
        }
    }

    public void setRadioBtnOnClick(RadioBtnOnClick radioBtnOnClick) {
        this.mRadioBtnOnClick = radioBtnOnClick;
    }
}
