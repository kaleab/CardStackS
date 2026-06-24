package com.example.cardstackswip;

public class Card {
    private final int id;
    private final String carName;
    private final String description;
    private final int imageResId;

    public Card(int id, String carName, String description, int imageResId) {
        this.id = id;
        this.carName = carName;
        this.description = description;
        this.imageResId = imageResId;
    }

    public int getId() {
        return id;
    }

    public String getCarName() {
        return carName;
    }

    public String getDescription() {
        return description;
    }

    public int getImageResId() {
        return imageResId;
    }
}
