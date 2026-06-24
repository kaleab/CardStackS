package com.example.cardstackswip;

public enum StackSide {
    LEFT,
    RIGHT;

    public StackSide opposite() {
        return this == LEFT ? RIGHT : LEFT;
    }
}
