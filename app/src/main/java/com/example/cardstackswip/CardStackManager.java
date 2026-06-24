package com.example.cardstackswip;

import java.util.Stack;

public class CardStackManager {

    private final Stack<Card> leftStack = new Stack<>();
    private final Stack<Card> rightStack = new Stack<>();

    public Stack<Card> getStack(StackSide side) {
        return side == StackSide.LEFT ? leftStack : rightStack;
    }

    public void initializeDefaultCards() {
        rightStack.clear();
        leftStack.clear();
        rightStack.push(new Card(5, "Mercedes AMG GT",
                "Handcrafted performance with luxury comfort.", R.drawable.car_mercedes));
        rightStack.push(new Card(4, "Audi R8",
                "Mid-engine supercar with quattro precision.", R.drawable.car_audi));
        rightStack.push(new Card(3, "Porsche 911",
                "Iconic sports car with rear-engine balance.", R.drawable.car_porsche));
        rightStack.push(new Card(2, "BMW M4",
                "Twin-turbo inline-six with track-ready handling.", R.drawable.car_bmw));
        rightStack.push(new Card(1, "Tesla Model 3",
                "All-electric sedan with instant acceleration.", R.drawable.car_tesla));
    }

    public Card pop(StackSide side) {
        return getStack(side).pop();
    }

    public void push(StackSide side, Card card) {
        getStack(side).push(card);
    }
}
