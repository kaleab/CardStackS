package com.example.cardstackswip;

import android.content.Context;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Stack;

public class CardStackRenderer {

    private final LayoutInflater inflater;
    private final CardStackConfig config;
    private final OnCardDetailsClickListener detailsClickListener;
    private CardDragHandler dragHandler;

    public CardStackRenderer(Context context, CardStackConfig config,
                             OnCardDetailsClickListener detailsClickListener) {
        inflater = LayoutInflater.from(context);
        this.config = config;
        this.detailsClickListener = detailsClickListener;
    }

    public void setDragHandler(CardDragHandler dragHandler) {
        this.dragHandler = dragHandler;
    }

    public void renderStack(FrameLayout container, Stack<Card> stack, StackSide side) {
        container.removeAllViews();
        if (stack.isEmpty()) {
            return;
        }

        Card[] cards = stack.toArray(new Card[0]);
        int maxDepth = cards.length - 1;
        for (int i = 0; i < cards.length; i++) {
            boolean isTopCard = i == cards.length - 1;
            int depthFromTop = maxDepth - i;
            addCardToContainer(container, cards[i], isTopCard, depthFromTop, maxDepth, side);
        }
    }

    public void renderStackBackground(FrameLayout container, Stack<Card> stack, StackSide side) {
        container.removeAllViews();
        if (stack.size() <= 1) {
            return;
        }

        Card[] cards = stack.toArray(new Card[0]);
        int maxDepth = cards.length - 1;
        for (int i = 0; i < cards.length - 1; i++) {
            int depthFromTop = maxDepth - i;
            addCardToContainer(container, cards[i], false, depthFromTop, maxDepth, side);
        }
    }

    public void applyStackVisuals(View cardView, int depthFromTop, int maxDepth) {
        cardView.setX(0f);
        cardView.setY(0f);
        cardView.setTranslationX(0f);
        cardView.setTranslationY(depthFromTop * config.stackTranslationYPx);
        cardView.setRotation(0f);
        float elevation = config.baseElevationPx
                + ((maxDepth - depthFromTop) * config.stackElevationStepPx);
        cardView.setElevation(elevation);
        cardView.setTranslationZ(elevation);
        cardView.setScaleX(1f - (depthFromTop * 0.02f));
        cardView.setScaleY(1f - (depthFromTop * 0.02f));
        cardView.setAlpha(1f);
    }

    public void applyFlyingVisuals(View cardView) {
        cardView.setElevation(config.flyingElevationPx);
        cardView.setTranslationZ(config.flyingElevationPx);
        cardView.setScaleX(1f);
        cardView.setScaleY(1f);
        cardView.setAlpha(1f);
    }

    private void addCardToContainer(FrameLayout container, Card card, boolean isTopCard,
                                    int depthFromTop, int maxDepth, StackSide side) {
        View cardView = createCardView(container, card, isTopCard, depthFromTop, maxDepth, side);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        layoutParams.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        cardView.setLayoutParams(layoutParams);
        container.addView(cardView);
        if (isTopCard) {
            cardView.bringToFront();
        }
    }

    private View createCardView(FrameLayout container, Card card, boolean isTopCard,
                                int depthFromTop, int maxDepth, StackSide side) {
        View cardView = inflater.inflate(R.layout.item_card, container, false);

        ImageView carImage = cardView.findViewById(R.id.carImage);
        TextView carName = cardView.findViewById(R.id.carName);
        TextView carDescription = cardView.findViewById(R.id.carDescription);
        Button viewDetailsButton = cardView.findViewById(R.id.viewDetailsButton);

        carImage.setImageResource(card.getImageResId());
        carName.setText(card.getCarName());
        carDescription.setText(card.getDescription());
        applyStackVisuals(cardView, depthFromTop, maxDepth);

        if (isTopCard) {
            viewDetailsButton.setEnabled(true);
            viewDetailsButton.setAlpha(1f);
            viewDetailsButton.setOnClickListener(
                    v -> detailsClickListener.onCardDetailsClick(card));
            dragHandler.attachSwipeListener(cardView, viewDetailsButton, card, side);
        } else {
            viewDetailsButton.setEnabled(false);
            viewDetailsButton.setAlpha(0.5f);
            viewDetailsButton.setOnClickListener(null);
            cardView.setOnTouchListener(null);
            cardView.setClickable(false);
        }

        return cardView;
    }
}
