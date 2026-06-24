package com.example.cardstackswip;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;

public final class CardStackConfig {

    public static final float STACK_TRANSLATION_Y_DP = 14f;
    public static final float STACK_ELEVATION_STEP_DP = 3f;
    public static final float BASE_ELEVATION_DP = 4f;
    public static final float SWIPE_THRESHOLD_DP = 120f;
    public static final float FLYING_ELEVATION_DP = 48f;
    public static final int FLIGHT_DURATION_MS = 380;
    public static final int LAND_DURATION_MS = 220;
    public static final int SNAP_BACK_DURATION_MS = 200;

    public final float stackTranslationYPx;
    public final float stackElevationStepPx;
    public final float baseElevationPx;
    public final float swipeThresholdPx;
    public final float flyingElevationPx;

    private final float density;

    public CardStackConfig(Context context) {
        density = context.getResources().getDisplayMetrics().density;
        stackTranslationYPx = dpToPx(STACK_TRANSLATION_Y_DP);
        stackElevationStepPx = dpToPx(STACK_ELEVATION_STEP_DP);
        baseElevationPx = dpToPx(BASE_ELEVATION_DP);
        swipeThresholdPx = dpToPx(SWIPE_THRESHOLD_DP);
        flyingElevationPx = dpToPx(FLYING_ELEVATION_DP);
    }

    public float dpToPx(float dp) {
        return dp * density;
    }

    public static boolean isTouchOnView(View target, MotionEvent event) {
        int[] location = new int[2];
        target.getLocationOnScreen(location);
        float x = event.getRawX();
        float y = event.getRawY();
        return x >= location[0]
                && x <= location[0] + target.getWidth()
                && y >= location[1]
                && y <= location[1] + target.getHeight();
    }
}
