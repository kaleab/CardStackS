package com.example.cardstackswip;

import android.view.View;
import android.view.ViewGroup;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;

import java.util.Stack;

public class CardTransferAnimator {

    public interface AnimationCallback {
        void onAnimationEnded();
    }

    private final FrameLayout animationOverlay;
    private final CardStackConfig config;
    private final CardStackRenderer renderer;

    public CardTransferAnimator(FrameLayout animationOverlay, CardStackConfig config,
                                CardStackRenderer renderer) {
        this.animationOverlay = animationOverlay;
        this.config = config;
        this.renderer = renderer;
    }

    public FrameLayout getAnimationOverlay() {
        return animationOverlay;
    }

    public void liftToOverlay(View cardView, int[] cardScreen, int cardWidth, int cardHeight) {
        ViewGroup parent = (ViewGroup) cardView.getParent();
        if (parent != null) {
            parent.removeView(cardView);
        }

        int[] overlayScreen = new int[2];
        animationOverlay.getLocationOnScreen(overlayScreen);

        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(cardWidth, cardHeight);
        animationOverlay.addView(cardView, params);
        cardView.setX(cardScreen[0] - overlayScreen[0]);
        cardView.setY(cardScreen[1] - overlayScreen[1]);
        cardView.setTranslationX(0f);
        cardView.setTranslationY(0f);
        renderer.applyFlyingVisuals(cardView);
        cardView.bringToFront();
        animationOverlay.bringToFront();
    }

    public void snapBackToSource(View cardView, FrameLayout sourceContainer, Stack<Card> sourceStack,
                                 StackSide side, AnimationCallback callback) {
        sourceContainer.post(() -> {
            int[] overlayScreen = new int[2];
            animationOverlay.getLocationOnScreen(overlayScreen);
            int[] sourceScreen = new int[2];
            sourceContainer.getLocationOnScreen(sourceScreen);

            float targetX = sourceScreen[0] - overlayScreen[0] + sourceContainer.getPaddingLeft();
            float targetY = sourceScreen[1] - overlayScreen[1] + sourceContainer.getPaddingTop();

            cardView.animate()
                    .x(targetX)
                    .y(targetY)
                    .rotation(0f)
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(CardStackConfig.SNAP_BACK_DURATION_MS)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(() -> {
                        animationOverlay.removeView(cardView);
                        renderer.renderStack(sourceContainer, sourceStack, side);
                        callback.onAnimationEnded();
                    })
                    .start();
        });
    }

    public void animateTransfer(View cardView, FrameLayout destContainer, Stack<Card> destStack,
                                StackSide destSide, AnimationCallback callback) {
        destContainer.post(() -> {
            int[] overlayScreen = new int[2];
            animationOverlay.getLocationOnScreen(overlayScreen);
            int[] destScreen = new int[2];
            destContainer.getLocationOnScreen(destScreen);

            float targetX = destScreen[0] - overlayScreen[0] + destContainer.getPaddingLeft();
            float targetY = destScreen[1] - overlayScreen[1] + destContainer.getPaddingTop();
            float startX = cardView.getX();
            float startY = cardView.getY();
            float midX = (startX + targetX) / 2f;
            float midY = Math.min(startY, targetY) - config.dpToPx(32f);

            renderer.applyFlyingVisuals(cardView);

            cardView.animate()
                    .x(midX)
                    .y(midY)
                    .rotation(0f)
                    .scaleX(1.04f)
                    .scaleY(1.04f)
                    .setDuration(CardStackConfig.FLIGHT_DURATION_MS / 2)
                    .setInterpolator(new DecelerateInterpolator())
                    .withEndAction(() -> cardView.animate()
                            .x(targetX)
                            .y(targetY)
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(CardStackConfig.FLIGHT_DURATION_MS / 2)
                            .setInterpolator(new DecelerateInterpolator(1.4f))
                            .withEndAction(() -> finishTransfer(
                                    cardView, destContainer, destStack, destSide, callback))
                            .start())
                    .start();
        });
    }

    private void finishTransfer(View cardView, FrameLayout destContainer, Stack<Card> destStack,
                                StackSide destSide, AnimationCallback callback) {
        cardView.animate().cancel();
        animationOverlay.removeView(cardView);
        renderer.renderStack(destContainer, destStack, destSide);

        if (destContainer.getChildCount() > 0) {
            View topCard = destContainer.getChildAt(destContainer.getChildCount() - 1);
            topCard.setScaleX(1.06f);
            topCard.setScaleY(1.06f);
            topCard.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(CardStackConfig.LAND_DURATION_MS)
                    .setInterpolator(new OvershootInterpolator(1.15f))
                    .withEndAction(callback::onAnimationEnded)
                    .start();
        } else {
            callback.onAnimationEnded();
        }
    }
}
