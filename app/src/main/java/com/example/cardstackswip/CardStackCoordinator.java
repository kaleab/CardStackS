package com.example.cardstackswip;

import android.content.Context;
import android.widget.FrameLayout;

public class CardStackCoordinator {

    private final CardStackManager stackManager;
    private final CardStackRenderer renderer;
    private final CardTransferAnimator animator;
    private final CardDragHandler dragHandler;
    private final FrameLayout leftStackContainer;
    private final FrameLayout rightStackContainer;

    public CardStackCoordinator(Context context, FrameLayout leftStackContainer,
                                FrameLayout rightStackContainer, FrameLayout animationOverlay,
                                OnCardDetailsClickListener detailsClickListener) {
        this.leftStackContainer = leftStackContainer;
        this.rightStackContainer = rightStackContainer;

        CardStackConfig config = new CardStackConfig(context);
        stackManager = new CardStackManager();
        renderer = new CardStackRenderer(context, config, detailsClickListener);
        animator = new CardTransferAnimator(animationOverlay, config, renderer);
        dragHandler = new CardDragHandler(
                stackManager,
                renderer,
                animator,
                config,
                leftStackContainer,
                rightStackContainer
        );
        renderer.setDragHandler(dragHandler);
    }

    public void initialize() {
        stackManager.initializeDefaultCards();
        renderAllStacks();
    }

    public void renderAllStacks() {
        renderer.renderStack(leftStackContainer, stackManager.getStack(StackSide.LEFT), StackSide.LEFT);
        renderer.renderStack(rightStackContainer, stackManager.getStack(StackSide.RIGHT), StackSide.RIGHT);
    }
}
