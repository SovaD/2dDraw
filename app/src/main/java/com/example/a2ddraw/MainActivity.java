package com.example.a2ddraw;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private DrawingView drawingView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        drawingView = findViewById(R.id.drawingView);

        setOnClick(R.id.btnLine,          DrawingView.DrawObject.LINE);
        setOnClick(R.id.btnCurve,         DrawingView.DrawObject.CURVE);
        setOnClick(R.id.btnCircle,        DrawingView.DrawObject.CIRCLE);
        setOnClick(R.id.btnOval,          DrawingView.DrawObject.OVAL);
        setOnClick(R.id.btnSquare,        DrawingView.DrawObject.SQUARE);
        setOnClick(R.id.btnRect,          DrawingView.DrawObject.RECT);
        setOnClick(R.id.btnTriangle,      DrawingView.DrawObject.TRIANGLE);
        setOnClick(R.id.btnTrapezoid,     DrawingView.DrawObject.TRAPEZOID);
        setOnClick(R.id.btnParallelogram, DrawingView.DrawObject.PARALLELOGRAM);
        setOnClick(R.id.btnCat,           DrawingView.DrawObject.CAT);
        setOnClick(R.id.btnDog,           DrawingView.DrawObject.DOG);
        setOnClick(R.id.btnHouse,         DrawingView.DrawObject.HOUSE);

        Button clear = findViewById(R.id.btnClear);
        clear.setOnClickListener(v -> drawingView.setMode(DrawingView.DrawObject.NONE));
    }

    private void setOnClick(int btnId, DrawingView.DrawObject mode){
        Button b = findViewById(btnId);
        b.setOnClickListener((View v) -> drawingView.setMode(mode));
    }
}