package com.example.electricitybillestimator;
import android.os.Bundle;
import android.widget.TextView;
import android.content.Intent;
import android.net.Uri;
import androidx.appcompat.app.AppCompatActivity;
public class AboutActivity extends AppCompatActivity {
    private TextView textViewGithubLink;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);
        textViewGithubLink = findViewById(R.id.textViewGithubLink);
        textViewGithubLink.setOnClickListener(v -> {
            String githubUrl =
                    "https://github.com/mnzmi54/electric-bill-estimator";
            Intent intent = new Intent(Intent.ACTION_VIEW,
                    Uri.parse(githubUrl));
            startActivity(intent);
        });
    }
}