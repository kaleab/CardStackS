package com.example.cardstackswip;

import android.os.Bundle;
import android.widget.FrameLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class MainActivity extends AppCompatActivity {

    private CardStackCoordinator cardStackCoordinator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        FrameLayout leftStackContainer = findViewById(R.id.leftStackContainer);
        FrameLayout rightStackContainer = findViewById(R.id.rightStackContainer);
        FrameLayout animationOverlay = findViewById(R.id.animationOverlay);

        cardStackCoordinator = new CardStackCoordinator(
                this,
                leftStackContainer,
                rightStackContainer,
                animationOverlay,
                card -> Toast.makeText(this, card.getCarName(), Toast.LENGTH_SHORT).show()
        );
        cardStackCoordinator.initialize();
    }
}
