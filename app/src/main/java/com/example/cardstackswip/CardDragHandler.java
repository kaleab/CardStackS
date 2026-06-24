package com.example.cardstackswip;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;

import java.util.Stack;

public class CardDragHandler {

    private final CardStackManager stackManager;
    private final CardStackRenderer renderer;
    private final CardTransferAnimator animator;
    private final CardStackConfig config;
    private final FrameLayout leftStackContainer;
    private final FrameLayout rightStackContainer;

    private boolean isAnimating;
    private boolean isDragging;

    private View dragCardView;
    private Card dragCard;
    private StackSide dragSide;
    private FrameLayout dragSourceContainer;
    private float downRawX;
    private float dragTouchOffsetX;
    private float dragTouchOffsetY;

    public CardDragHandler(CardStackManager stackManager, CardStackRenderer renderer,
                           CardTransferAnimator animator, CardStackConfig config,
                           FrameLayout leftStackContainer, FrameLayout rightStackContainer) {
        this.stackManager = stackManager;
        this.renderer = renderer;
        this.animator = animator;
        this.config = config;
        this.leftStackContainer = leftStackContainer;
        this.rightStackContainer = rightStackContainer;
    }

    @SuppressLint("ClickableViewAccessibility")
    public void attachSwipeListener(View cardView, View viewDetailsButton, Card card,
                                    StackSide side) {
        cardView.setOnTouchListener((view, event) -> {
            if (isAnimating) {
                return true;
            }

            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    if (CardStackConfig.isTouchOnView(viewDetailsButton, event)) {
                        return false;
                    }
                    beginDrag(view, card, side, event);
                    return true;

                case MotionEvent.ACTION_MOVE:
                    if (!isDragging) {
                        return true;
                    }
                    updateDragPosition(event);
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!isDragging) {
                        return true;
                    }
                    finishDrag(event);
                    return true;

                default:
                    return false;
            }
        });
    }

    private void beginDrag(View cardView, Card card, StackSide side, MotionEvent event) {
        isDragging = true;
        dragCardView = cardView;
        dragCard = card;
        dragSide = side;
        dragSourceContainer = getContainer(side);
        downRawX = event.getRawX();

        int[] cardScreen = new int[2];
        cardView.getLocationOnScreen(cardScreen);
        dragTouchOffsetX = event.getRawX() - cardScreen[0];
        dragTouchOffsetY = event.getRawY() - cardScreen[1];

        animator.liftToOverlay(cardView, cardScreen, cardView.getWidth(), cardView.getHeight());
        renderer.renderStackBackground(dragSourceContainer, stackManager.getStack(side), side);
        updateDragPosition(event);
    }

    private void updateDragPosition(MotionEvent event) {
        if (dragCardView == null) {
            return;
        }

        FrameLayout overlay = animator.getAnimationOverlay();
        int[] overlayScreen = new int[2];
        overlay.getLocationOnScreen(overlayScreen);

        dragCardView.setX(event.getRawX() - overlayScreen[0] - dragTouchOffsetX);
        dragCardView.setY(event.getRawY() - overlayScreen[1] - dragTouchOffsetY);
        dragCardView.setRotation((event.getRawX() - downRawX) * 0.04f);
    }

    private void finishDrag(MotionEvent event) {
        float finalDeltaX = event.getRawX() - downRawX;
        boolean shouldTransfer = dragSide == StackSide.RIGHT
                ? finalDeltaX < -config.swipeThresholdPx
                : finalDeltaX > config.swipeThresholdPx;

        View cardView = dragCardView;
        Card card = dragCard;
        StackSide side = dragSide;
        FrameLayout sourceContainer = dragSourceContainer;

        clearDragState();

        if (shouldTransfer) {
            transferCard(cardView, card, side);
        } else {
            snapBack(cardView, side, sourceContainer);
        }
    }

    private void transferCard(View cardView, Card card, StackSide fromSide) {
        isAnimating = true;

        FrameLayout sourceContainer = getContainer(fromSide);
        FrameLayout destContainer = getContainer(fromSide.opposite());
        StackSide destSide = fromSide.opposite();

        stackManager.pop(fromSide);
        renderer.renderStack(sourceContainer, stackManager.getStack(fromSide), fromSide);

        stackManager.push(destSide, card);

        animator.animateTransfer(
                cardView,
                destContainer,
                stackManager.getStack(destSide),
                destSide,
                () -> isAnimating = false
        );
    }

    private void snapBack(View cardView, StackSide side, FrameLayout sourceContainer) {
        isAnimating = true;
        animator.snapBackToSource(
                cardView,
                sourceContainer,
                stackManager.getStack(side),
                side,
                () -> isAnimating = false
        );
    }

    private void clearDragState() {
        isDragging = false;
        dragCardView = null;
        dragCard = null;
        dragSide = null;
        dragSourceContainer = null;
    }

    private FrameLayout getContainer(StackSide side) {
        return side == StackSide.LEFT ? leftStackContainer : rightStackContainer;
    }
}
