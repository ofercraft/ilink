package com.commonsware.cwac.tlv;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Bitmap;
import android.graphics.Rect;
import android.util.AttributeSet;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.ListView;
import com.jwtian.smartbt.R;

/* loaded from: classes.dex */
public class TouchListView extends ListView {
    public static final int FLING = 0;
    public static final int SLIDE_LEFT = 2;
    public static final int SLIDE_RIGHT = 1;
    private int dragndropBackgroundColor;
    private int grabberId;
    private int mCoordOffset;
    private Bitmap mDragBitmap;
    private DragListener mDragListener;
    private int mDragPoint;
    private int mDragPos;
    private ImageView mDragView;
    private DropListener mDropListener;
    private int mFirstDragPos;
    private GestureDetector mGestureDetector;
    private int mHeight;
    private int mItemHeightExpanded;
    private int mItemHeightNormal;
    private int mLowerBound;
    private RemoveListener mRemoveListener;
    private int mRemoveMode;
    private Rect mTempRect;
    private final int mTouchSlop;
    private int mUpperBound;
    private WindowManager mWindowManager;
    private WindowManager.LayoutParams mWindowParams;

    public interface DragListener {
        void drag(int i, int i2);
    }

    public interface DropListener {
        void drop(int i, int i2);
    }

    public interface RemoveListener {
        void remove(int i);
    }

    public TouchListView(Context context, AttributeSet attributeSet) {
        this(context, attributeSet, 0);
    }

    public TouchListView(Context context, AttributeSet attributeSet, int i) {
        super(context, attributeSet, i);
        this.mRemoveMode = -1;
        this.mTempRect = new Rect();
        this.mItemHeightNormal = -1;
        this.mItemHeightExpanded = -1;
        this.grabberId = -1;
        this.dragndropBackgroundColor = 0;
        this.mTouchSlop = ViewConfiguration.get(context).getScaledTouchSlop();
        if (attributeSet != null) {
            TypedArray typedArrayObtainStyledAttributes = getContext().obtainStyledAttributes(attributeSet, R.styleable.TouchListView, 0, 0);
            int dimensionPixelSize = typedArrayObtainStyledAttributes.getDimensionPixelSize(3, 0);
            this.mItemHeightNormal = dimensionPixelSize;
            this.mItemHeightExpanded = typedArrayObtainStyledAttributes.getDimensionPixelSize(1, dimensionPixelSize);
            this.grabberId = typedArrayObtainStyledAttributes.getResourceId(2, -1);
            this.dragndropBackgroundColor = typedArrayObtainStyledAttributes.getColor(0, 0);
            this.mRemoveMode = typedArrayObtainStyledAttributes.getInt(4, -1);
            typedArrayObtainStyledAttributes.recycle();
        }
    }

    @Override // android.widget.ListView
    public final void addHeaderView(View view, Object obj, boolean z) {
        throw new RuntimeException("Headers are not supported with TouchListView");
    }

    @Override // android.widget.ListView
    public final void addHeaderView(View view) {
        throw new RuntimeException("Headers are not supported with TouchListView");
    }

    @Override // android.widget.ListView
    public final void addFooterView(View view, Object obj, boolean z) {
        int i = this.mRemoveMode;
        if (i == 2 || i == 1) {
            throw new RuntimeException("Footers are not supported with TouchListView in conjunction with remove_mode");
        }
    }

    @Override // android.widget.ListView
    public final void addFooterView(View view) {
        int i = this.mRemoveMode;
        if (i == 2 || i == 1) {
            throw new RuntimeException("Footers are not supported with TouchListView in conjunction with remove_mode");
        }
    }

    @Override // android.widget.AbsListView, android.view.ViewGroup
    public boolean onInterceptTouchEvent(MotionEvent motionEvent) {
        int x;
        int y;
        int iPointToPosition;
        if (this.mRemoveListener != null && this.mGestureDetector == null && this.mRemoveMode == 0) {
            this.mGestureDetector = new GestureDetector(getContext(), new GestureDetector.SimpleOnGestureListener() { // from class: com.commonsware.cwac.tlv.TouchListView.1
                @Override // android.view.GestureDetector.SimpleOnGestureListener, android.view.GestureDetector.OnGestureListener
                public boolean onFling(MotionEvent motionEvent2, MotionEvent motionEvent3, float f, float f2) {
                    if (TouchListView.this.mDragView == null) {
                        return false;
                    }
                    if (f > 1000.0f) {
                        TouchListView.this.mDragView.getDrawingRect(TouchListView.this.mTempRect);
                        if (motionEvent3.getX() > (r1.right * 2) / 3) {
                            TouchListView.this.stopDragging();
                            TouchListView.this.mRemoveListener.remove(TouchListView.this.mFirstDragPos);
                            TouchListView.this.unExpandViews(true);
                        }
                    }
                    return true;
                }
            });
        }
        if ((this.mDragListener != null || this.mDropListener != null) && motionEvent.getAction() == 0 && (iPointToPosition = pointToPosition((x = (int) motionEvent.getX()), (y = (int) motionEvent.getY()))) != -1) {
            View childAt = getChildAt(iPointToPosition - getFirstVisiblePosition());
            if (isDraggableRow(childAt)) {
                this.mDragPoint = y - childAt.getTop();
                this.mCoordOffset = ((int) motionEvent.getRawY()) - y;
                View viewFindViewById = childAt.findViewById(this.grabberId);
                Rect rect = this.mTempRect;
                rect.left = viewFindViewById.getLeft();
                rect.right = viewFindViewById.getRight();
                rect.top = viewFindViewById.getTop();
                rect.bottom = viewFindViewById.getBottom();
                if (rect.left < x && x < rect.right) {
                    childAt.setDrawingCacheEnabled(true);
                    Bitmap bitmapCreateBitmap = Bitmap.createBitmap(childAt.getDrawingCache());
                    childAt.setDrawingCacheEnabled(false);
                    Rect rect2 = new Rect();
                    getGlobalVisibleRect(rect2, null);
                    startDragging(bitmapCreateBitmap, rect2.left, y);
                    this.mDragPos = iPointToPosition;
                    this.mFirstDragPos = iPointToPosition;
                    int height = getHeight();
                    this.mHeight = height;
                    int i = this.mTouchSlop;
                    this.mUpperBound = Math.min(y - i, height / 3);
                    this.mLowerBound = Math.max(y + i, (this.mHeight * 2) / 3);
                    return false;
                }
                this.mDragView = null;
            }
        }
        return super.onInterceptTouchEvent(motionEvent);
    }

    protected boolean isDraggableRow(View view) {
        return view.findViewById(this.grabberId) != null;
    }

    private int myPointToPosition(int i, int i2) {
        Rect rect = this.mTempRect;
        for (int childCount = getChildCount() - 1; childCount >= 0; childCount--) {
            getChildAt(childCount).getHitRect(rect);
            if (rect.contains(i, i2)) {
                return getFirstVisiblePosition() + childCount;
            }
        }
        return -1;
    }

    private int getItemForPosition(int i) {
        int i2 = (i - this.mDragPoint) - (this.mItemHeightNormal / 2);
        int iMyPointToPosition = myPointToPosition(0, i2);
        if (iMyPointToPosition >= 0) {
            if (iMyPointToPosition <= this.mFirstDragPos) {
                return iMyPointToPosition + 1;
            }
        } else if (i2 < 0) {
            return 0;
        }
        return iMyPointToPosition;
    }

    private void adjustScrollBounds(int i) {
        int i2 = this.mHeight;
        if (i >= i2 / 3) {
            this.mUpperBound = i2 / 3;
        }
        if (i <= (i2 * 2) / 3) {
            this.mLowerBound = (i2 * 2) / 3;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void unExpandViews(boolean z) {
        int i = 0;
        while (true) {
            View childAt = getChildAt(i);
            if (childAt == null) {
                if (z) {
                    int firstVisiblePosition = getFirstVisiblePosition();
                    int top = getChildAt(0).getTop();
                    setAdapter(getAdapter());
                    setSelectionFromTop(firstVisiblePosition, top);
                }
                layoutChildren();
                childAt = getChildAt(i);
                if (childAt == null) {
                    return;
                }
            }
            if (isDraggableRow(childAt)) {
                ViewGroup.LayoutParams layoutParams = childAt.getLayoutParams();
                layoutParams.height = this.mItemHeightNormal;
                childAt.setLayoutParams(layoutParams);
                childAt.setVisibility(0);
            }
            i++;
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:23:0x004b  */
    /* JADX WARN: Removed duplicated region for block: B:27:0x0057 A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    private void doExpansion() {
        /*
            r9 = this;
            int r0 = r9.mDragPos
            int r1 = r9.getFirstVisiblePosition()
            int r0 = r0 - r1
            int r1 = r9.mDragPos
            int r2 = r9.mFirstDragPos
            if (r1 <= r2) goto Lf
            int r0 = r0 + 1
        Lf:
            int r1 = r9.getFirstVisiblePosition()
            int r2 = r2 - r1
            android.view.View r1 = r9.getChildAt(r2)
            r2 = 0
            r3 = 0
        L1a:
            android.view.View r4 = r9.getChildAt(r3)
            if (r4 != 0) goto L24
            r9.layoutChildren()
            return
        L24:
            int r5 = r9.mItemHeightNormal
            boolean r6 = r4.equals(r1)
            r7 = 1
            if (r6 == 0) goto L37
            int r6 = r9.mDragPos
            int r8 = r9.mFirstDragPos
            if (r6 != r8) goto L35
            r6 = 4
            goto L45
        L35:
            r5 = 1
            goto L44
        L37:
            if (r3 != r0) goto L44
            int r6 = r9.mDragPos
            int r8 = r9.getCount()
            int r8 = r8 - r7
            if (r6 >= r8) goto L44
            int r5 = r9.mItemHeightExpanded
        L44:
            r6 = 0
        L45:
            boolean r7 = r9.isDraggableRow(r4)
            if (r7 == 0) goto L57
            android.view.ViewGroup$LayoutParams r7 = r4.getLayoutParams()
            r7.height = r5
            r4.setLayoutParams(r7)
            r4.setVisibility(r6)
        L57:
            int r3 = r3 + 1
            goto L1a
        */
        throw new UnsupportedOperationException("Method not decompiled: com.commonsware.cwac.tlv.TouchListView.doExpansion():void");
    }

    /* JADX WARN: Removed duplicated region for block: B:18:0x0026  */
    /* JADX WARN: Removed duplicated region for block: B:42:0x0094  */
    @Override // android.widget.AbsListView, android.view.View
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct code enable 'Show inconsistent code' option in preferences
    */
    public boolean onTouchEvent(android.view.MotionEvent r10) {
        /*
            Method dump skipped, instructions count: 271
            To view this dump change 'Code comments level' option to 'DEBUG'
        */
        throw new UnsupportedOperationException("Method not decompiled: com.commonsware.cwac.tlv.TouchListView.onTouchEvent(android.view.MotionEvent):boolean");
    }

    private void startDragging(Bitmap bitmap, int i, int i2) {
        stopDragging();
        WindowManager.LayoutParams layoutParams = new WindowManager.LayoutParams();
        this.mWindowParams = layoutParams;
        layoutParams.gravity = 51;
        this.mWindowParams.x = i;
        this.mWindowParams.y = (i2 - this.mDragPoint) + this.mCoordOffset;
        this.mWindowParams.height = -2;
        this.mWindowParams.width = -2;
        this.mWindowParams.flags = 408;
        this.mWindowParams.format = -3;
        this.mWindowParams.windowAnimations = 0;
        ImageView imageView = new ImageView(getContext());
        imageView.setBackgroundColor(this.dragndropBackgroundColor);
        imageView.setImageBitmap(bitmap);
        this.mDragBitmap = bitmap;
        WindowManager windowManager = (WindowManager) getContext().getSystemService("window");
        this.mWindowManager = windowManager;
        windowManager.addView(imageView, this.mWindowParams);
        this.mDragView = imageView;
    }

    private void dragView(int i, int i2) {
        int width = this.mDragView.getWidth();
        int i3 = this.mRemoveMode;
        if (i3 == 1) {
            int i4 = width / 2;
            this.mWindowParams.alpha = i > i4 ? (width - i) / i4 : 1.0f;
        } else if (i3 == 2) {
            int i5 = width / 2;
            this.mWindowParams.alpha = i < i5 ? i / i5 : 1.0f;
        }
        this.mWindowParams.y = (i2 - this.mDragPoint) + this.mCoordOffset;
        this.mWindowManager.updateViewLayout(this.mDragView, this.mWindowParams);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void stopDragging() {
        if (this.mDragView != null) {
            ((WindowManager) getContext().getSystemService("window")).removeView(this.mDragView);
            this.mDragView.setImageDrawable(null);
            this.mDragView = null;
        }
        Bitmap bitmap = this.mDragBitmap;
        if (bitmap != null) {
            bitmap.recycle();
            this.mDragBitmap = null;
        }
    }

    public void setDragListener(DragListener dragListener) {
        this.mDragListener = dragListener;
    }

    public void setDropListener(DropListener dropListener) {
        this.mDropListener = dropListener;
    }

    public void setRemoveListener(RemoveListener removeListener) {
        this.mRemoveListener = removeListener;
    }
}
