package com.special.ResideMenu;

import android.app.Activity;
import android.content.Context;
import android.graphics.Rect;
import android.util.DisplayMetrics;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AnimationUtils;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import com.nineoldandroids.animation.Animator;
import com.nineoldandroids.animation.AnimatorSet;
import com.nineoldandroids.animation.ObjectAnimator;
import com.nineoldandroids.view.ViewHelper;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* loaded from: classes.dex */
public class ResideMenu extends FrameLayout {
    public static final int DIRECTION_LEFT = 0;
    public static final int DIRECTION_RIGHT = 1;
    private static final int PRESSED_DONE = 4;
    private static final int PRESSED_DOWN = 3;
    private static final int PRESSED_MOVE_HORIZONTAL = 2;
    private static final int PRESSED_MOVE_VERTICAL = 5;
    private static final int ROTATE_Y_ANGLE = 10;
    private Activity activity;
    private Animator.AnimatorListener animationListener;
    private List<Integer> disabledSwipeDirection;
    private DisplayMetrics displayMetrics;
    private List<View> ignoredViews;
    private ImageView imageViewBackground;
    private ImageView imageViewShadow;
    private boolean isInIgnoredView;
    private boolean isOpened;
    private float lastActionDownX;
    private float lastActionDownY;
    private float lastRawX;
    private LinearLayout layoutLeftMenu;
    private LinearLayout layoutRightMenu;
    private List<ResideMenuItem> leftMenuItems;
    private float mScaleValue;
    private boolean mUse3D;
    private OnMenuListener menuListener;
    private int pressedState;
    private List<ResideMenuItem> rightMenuItems;
    private int scaleDirection;
    private ScrollView scrollViewLeftMenu;
    private ScrollView scrollViewMenu;
    private ScrollView scrollViewRightMenu;
    private float shadowAdjustScaleX;
    private float shadowAdjustScaleY;
    private TouchDisableView viewActivity;
    private View.OnClickListener viewActivityOnClickListener;
    private ViewGroup viewDecor;

    public interface OnMenuListener {
        void closeMenu();

        void openMenu();
    }

    public ResideMenu(Context context) {
        super(context);
        this.displayMetrics = new DisplayMetrics();
        this.isInIgnoredView = false;
        this.scaleDirection = 0;
        this.pressedState = 3;
        this.disabledSwipeDirection = new ArrayList();
        this.mScaleValue = 0.5f;
        this.viewActivityOnClickListener = new View.OnClickListener() { // from class: com.special.ResideMenu.ResideMenu.1
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (ResideMenu.this.isOpened()) {
                    ResideMenu.this.closeMenu();
                }
            }
        };
        this.animationListener = new Animator.AnimatorListener() { // from class: com.special.ResideMenu.ResideMenu.2
            @Override // com.nineoldandroids.animation.Animator.AnimatorListener
            public void onAnimationCancel(Animator animator) {
            }

            @Override // com.nineoldandroids.animation.Animator.AnimatorListener
            public void onAnimationRepeat(Animator animator) {
            }

            @Override // com.nineoldandroids.animation.Animator.AnimatorListener
            public void onAnimationStart(Animator animator) {
                if (ResideMenu.this.isOpened()) {
                    ResideMenu resideMenu = ResideMenu.this;
                    resideMenu.showScrollViewMenu(resideMenu.scrollViewMenu);
                    if (ResideMenu.this.menuListener != null) {
                        ResideMenu.this.menuListener.openMenu();
                    }
                }
            }

            @Override // com.nineoldandroids.animation.Animator.AnimatorListener
            public void onAnimationEnd(Animator animator) {
                if (ResideMenu.this.isOpened()) {
                    ResideMenu.this.viewActivity.setTouchDisable(true);
                    ResideMenu.this.viewActivity.setOnClickListener(ResideMenu.this.viewActivityOnClickListener);
                    return;
                }
                ResideMenu.this.viewActivity.setTouchDisable(false);
                ResideMenu.this.viewActivity.setOnClickListener(null);
                ResideMenu resideMenu = ResideMenu.this;
                resideMenu.hideScrollViewMenu(resideMenu.scrollViewLeftMenu);
                ResideMenu resideMenu2 = ResideMenu.this;
                resideMenu2.hideScrollViewMenu(resideMenu2.scrollViewRightMenu);
                if (ResideMenu.this.menuListener != null) {
                    ResideMenu.this.menuListener.closeMenu();
                }
            }
        };
        initViews(context);
    }

    private void initViews(Context context) {
        ((LayoutInflater) context.getSystemService("layout_inflater")).inflate(R.layout.residemenu, this);
        this.scrollViewLeftMenu = (ScrollView) findViewById(R.id.sv_left_menu);
        this.scrollViewRightMenu = (ScrollView) findViewById(R.id.sv_right_menu);
        this.imageViewShadow = (ImageView) findViewById(R.id.iv_shadow);
        this.layoutLeftMenu = (LinearLayout) findViewById(R.id.layout_left_menu);
        this.layoutRightMenu = (LinearLayout) findViewById(R.id.layout_right_menu);
        this.imageViewBackground = (ImageView) findViewById(R.id.iv_background);
    }

    @Override // android.view.View
    protected boolean fitSystemWindows(Rect rect) {
        setPadding(this.viewActivity.getPaddingLeft() + rect.left, this.viewActivity.getPaddingTop() + rect.top, this.viewActivity.getPaddingRight() + rect.right, this.viewActivity.getPaddingBottom() + rect.bottom);
        rect.bottom = 0;
        rect.right = 0;
        rect.top = 0;
        rect.left = 0;
        return true;
    }

    public void attachToActivity(Activity activity) {
        initValue(activity);
        setShadowAdjustScaleXByOrientation();
        this.viewDecor.addView(this, 0);
    }

    private void initValue(Activity activity) {
        this.activity = activity;
        this.leftMenuItems = new ArrayList();
        this.rightMenuItems = new ArrayList();
        this.ignoredViews = new ArrayList();
        this.viewDecor = (ViewGroup) activity.getWindow().getDecorView();
        this.viewActivity = new TouchDisableView(this.activity);
        View childAt = this.viewDecor.getChildAt(0);
        this.viewDecor.removeViewAt(0);
        this.viewActivity.setContent(childAt);
        addView(this.viewActivity);
        ViewGroup viewGroup = (ViewGroup) this.scrollViewLeftMenu.getParent();
        viewGroup.removeView(this.scrollViewLeftMenu);
        viewGroup.removeView(this.scrollViewRightMenu);
    }

    private void setShadowAdjustScaleXByOrientation() {
        int i = getResources().getConfiguration().orientation;
        if (i == 2) {
            this.shadowAdjustScaleX = 0.034f;
            this.shadowAdjustScaleY = 0.12f;
        } else if (i == 1) {
            this.shadowAdjustScaleX = 0.06f;
            this.shadowAdjustScaleY = 0.07f;
        }
    }

    public void setBackground(int i) {
        this.imageViewBackground.setImageResource(i);
    }

    public void setShadowVisible(boolean z) {
        if (z) {
            this.imageViewShadow.setBackgroundResource(R.drawable.shadow);
        } else {
            this.imageViewShadow.setBackgroundResource(0);
        }
    }

    @Deprecated
    public void addMenuItem(ResideMenuItem resideMenuItem) {
        this.leftMenuItems.add(resideMenuItem);
        this.layoutLeftMenu.addView(resideMenuItem);
    }

    public void addMenuItem(ResideMenuItem resideMenuItem, int i) {
        if (i == 0) {
            this.leftMenuItems.add(resideMenuItem);
            this.layoutLeftMenu.addView(resideMenuItem);
        } else {
            this.rightMenuItems.add(resideMenuItem);
            this.layoutRightMenu.addView(resideMenuItem);
        }
    }

    @Deprecated
    public void setMenuItems(List<ResideMenuItem> list) {
        this.leftMenuItems = list;
        rebuildMenu();
    }

    public void setMenuItems(List<ResideMenuItem> list, int i) {
        if (i == 0) {
            this.leftMenuItems = list;
        } else {
            this.rightMenuItems = list;
        }
        rebuildMenu();
    }

    private void rebuildMenu() {
        this.layoutLeftMenu.removeAllViews();
        this.layoutRightMenu.removeAllViews();
        Iterator<ResideMenuItem> it = this.leftMenuItems.iterator();
        while (it.hasNext()) {
            this.layoutLeftMenu.addView(it.next());
        }
        Iterator<ResideMenuItem> it2 = this.rightMenuItems.iterator();
        while (it2.hasNext()) {
            this.layoutRightMenu.addView(it2.next());
        }
    }

    @Deprecated
    public List<ResideMenuItem> getMenuItems() {
        return this.leftMenuItems;
    }

    public List<ResideMenuItem> getMenuItems(int i) {
        if (i == 0) {
            return this.leftMenuItems;
        }
        return this.rightMenuItems;
    }

    public void setMenuListener(OnMenuListener onMenuListener) {
        this.menuListener = onMenuListener;
    }

    public OnMenuListener getMenuListener() {
        return this.menuListener;
    }

    public void openMenu(int i) {
        setScaleDirection(i);
        this.isOpened = true;
        TouchDisableView touchDisableView = this.viewActivity;
        float f = this.mScaleValue;
        AnimatorSet animatorSetBuildScaleDownAnimation = buildScaleDownAnimation(touchDisableView, f, f);
        ImageView imageView = this.imageViewShadow;
        float f2 = this.mScaleValue;
        AnimatorSet animatorSetBuildScaleDownAnimation2 = buildScaleDownAnimation(imageView, this.shadowAdjustScaleX + f2, f2 + this.shadowAdjustScaleY);
        AnimatorSet animatorSetBuildMenuAnimation = buildMenuAnimation(this.scrollViewMenu, 1.0f);
        animatorSetBuildScaleDownAnimation2.addListener(this.animationListener);
        animatorSetBuildScaleDownAnimation.playTogether(animatorSetBuildScaleDownAnimation2);
        animatorSetBuildScaleDownAnimation.playTogether(animatorSetBuildMenuAnimation);
        animatorSetBuildScaleDownAnimation.start();
    }

    public void closeMenu() {
        this.isOpened = false;
        AnimatorSet animatorSetBuildScaleUpAnimation = buildScaleUpAnimation(this.viewActivity, 1.0f, 1.0f);
        AnimatorSet animatorSetBuildScaleUpAnimation2 = buildScaleUpAnimation(this.imageViewShadow, 1.0f, 1.0f);
        AnimatorSet animatorSetBuildMenuAnimation = buildMenuAnimation(this.scrollViewMenu, 0.0f);
        animatorSetBuildScaleUpAnimation.addListener(this.animationListener);
        animatorSetBuildScaleUpAnimation.playTogether(animatorSetBuildScaleUpAnimation2);
        animatorSetBuildScaleUpAnimation.playTogether(animatorSetBuildMenuAnimation);
        animatorSetBuildScaleUpAnimation.start();
    }

    @Deprecated
    public void setDirectionDisable(int i) {
        this.disabledSwipeDirection.add(Integer.valueOf(i));
    }

    public void setSwipeDirectionDisable(int i) {
        this.disabledSwipeDirection.add(Integer.valueOf(i));
    }

    private boolean isInDisableDirection(int i) {
        return this.disabledSwipeDirection.contains(Integer.valueOf(i));
    }

    private void setScaleDirection(int i) {
        float f;
        float f2;
        int screenWidth = getScreenWidth();
        float screenHeight = getScreenHeight() * 0.5f;
        if (i == 0) {
            this.scrollViewMenu = this.scrollViewLeftMenu;
            f = screenWidth;
            f2 = 1.5f;
        } else {
            this.scrollViewMenu = this.scrollViewRightMenu;
            f = screenWidth;
            f2 = -0.5f;
        }
        float f3 = f * f2;
        ViewHelper.setPivotX(this.viewActivity, f3);
        ViewHelper.setPivotY(this.viewActivity, screenHeight);
        ViewHelper.setPivotX(this.imageViewShadow, f3);
        ViewHelper.setPivotY(this.imageViewShadow, screenHeight);
        this.scaleDirection = i;
    }

    public boolean isOpened() {
        return this.isOpened;
    }

    private AnimatorSet buildScaleDownAnimation(View view, float f, float f2) {
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(view, "scaleX", f), ObjectAnimator.ofFloat(view, "scaleY", f2));
        if (this.mUse3D) {
            animatorSet.playTogether(ObjectAnimator.ofFloat(view, "rotationY", this.scaleDirection == 0 ? -10 : 10));
        }
        animatorSet.setInterpolator(AnimationUtils.loadInterpolator(this.activity, android.R.anim.decelerate_interpolator));
        animatorSet.setDuration(250L);
        return animatorSet;
    }

    private AnimatorSet buildScaleUpAnimation(View view, float f, float f2) {
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(view, "scaleX", f), ObjectAnimator.ofFloat(view, "scaleY", f2));
        if (this.mUse3D) {
            animatorSet.playTogether(ObjectAnimator.ofFloat(view, "rotationY", 0.0f));
        }
        animatorSet.setDuration(250L);
        return animatorSet;
    }

    private AnimatorSet buildMenuAnimation(View view, float f) {
        AnimatorSet animatorSet = new AnimatorSet();
        animatorSet.playTogether(ObjectAnimator.ofFloat(view, "alpha", f));
        animatorSet.setDuration(250L);
        return animatorSet;
    }

    public void addIgnoredView(View view) {
        this.ignoredViews.add(view);
    }

    public void removeIgnoredView(View view) {
        this.ignoredViews.remove(view);
    }

    public void clearIgnoredViewList() {
        this.ignoredViews.clear();
    }

    private boolean isInIgnoredView(MotionEvent motionEvent) {
        Rect rect = new Rect();
        Iterator<View> it = this.ignoredViews.iterator();
        while (it.hasNext()) {
            it.next().getGlobalVisibleRect(rect);
            if (rect.contains((int) motionEvent.getX(), (int) motionEvent.getY())) {
                return true;
            }
        }
        return false;
    }

    private void setScaleDirectionByRawX(float f) {
        if (f < this.lastRawX) {
            setScaleDirection(1);
        } else {
            setScaleDirection(0);
        }
    }

    private float getTargetScale(float f) {
        float screenWidth = ((f - this.lastRawX) / getScreenWidth()) * 0.75f;
        if (this.scaleDirection == 1) {
            screenWidth = -screenWidth;
        }
        float scaleX = ViewHelper.getScaleX(this.viewActivity) - screenWidth;
        if (scaleX > 1.0f) {
            scaleX = 1.0f;
        }
        if (scaleX < 0.5f) {
            return 0.5f;
        }
        return scaleX;
    }

    @Override // android.view.ViewGroup, android.view.View
    public boolean dispatchTouchEvent(MotionEvent motionEvent) {
        int i;
        float scaleX = ViewHelper.getScaleX(this.viewActivity);
        if (scaleX == 1.0f) {
            setScaleDirectionByRawX(motionEvent.getRawX());
        }
        int action = motionEvent.getAction();
        if (action == 0) {
            this.lastActionDownX = motionEvent.getX();
            this.lastActionDownY = motionEvent.getY();
            this.isInIgnoredView = isInIgnoredView(motionEvent) && !isOpened();
            this.pressedState = 3;
        } else if (action != 1) {
            if (action == 2 && !this.isInIgnoredView && !isInDisableDirection(this.scaleDirection) && ((i = this.pressedState) == 3 || i == 2)) {
                int x = (int) (motionEvent.getX() - this.lastActionDownX);
                int y = (int) (motionEvent.getY() - this.lastActionDownY);
                int i2 = this.pressedState;
                if (i2 == 3) {
                    if (y > 25 || y < -25) {
                        this.pressedState = 5;
                    } else if (x < -50 || x > 50) {
                        this.pressedState = 2;
                        motionEvent.setAction(3);
                    }
                } else if (i2 == 2) {
                    if (scaleX < 0.95d) {
                        showScrollViewMenu(this.scrollViewMenu);
                    }
                    float targetScale = getTargetScale(motionEvent.getRawX());
                    ViewHelper.setScaleX(this.viewActivity, targetScale);
                    ViewHelper.setScaleY(this.viewActivity, targetScale);
                    ViewHelper.setScaleX(this.imageViewShadow, this.shadowAdjustScaleX + targetScale);
                    ViewHelper.setScaleY(this.imageViewShadow, this.shadowAdjustScaleY + targetScale);
                    ViewHelper.setAlpha(this.scrollViewMenu, (1.0f - targetScale) * 2.0f);
                    this.lastRawX = motionEvent.getRawX();
                    return true;
                }
            }
        } else if (!this.isInIgnoredView && this.pressedState == 2) {
            this.pressedState = 4;
            if (isOpened()) {
                if (scaleX > 0.56f) {
                    closeMenu();
                } else {
                    openMenu(this.scaleDirection);
                }
            } else if (scaleX < 0.94f) {
                openMenu(this.scaleDirection);
            } else {
                closeMenu();
            }
        }
        this.lastRawX = motionEvent.getRawX();
        return super.dispatchTouchEvent(motionEvent);
    }

    public int getScreenHeight() {
        this.activity.getWindowManager().getDefaultDisplay().getMetrics(this.displayMetrics);
        return this.displayMetrics.heightPixels;
    }

    public int getScreenWidth() {
        this.activity.getWindowManager().getDefaultDisplay().getMetrics(this.displayMetrics);
        return this.displayMetrics.widthPixels;
    }

    public void setScaleValue(float f) {
        this.mScaleValue = f;
    }

    public void setUse3D(boolean z) {
        this.mUse3D = z;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void showScrollViewMenu(ScrollView scrollView) {
        if (scrollView == null || scrollView.getParent() != null) {
            return;
        }
        addView(scrollView);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hideScrollViewMenu(ScrollView scrollView) {
        if (scrollView == null || scrollView.getParent() == null) {
            return;
        }
        removeView(scrollView);
    }
}
