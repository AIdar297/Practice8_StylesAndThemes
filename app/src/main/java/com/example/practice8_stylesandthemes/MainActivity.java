package com.example.practice8_stylesandthemes;

import android.content.Intent;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.practice8_stylesandthemes.databinding.ActivityMainBinding;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;

    private final ActivityResultLauncher<String> exportLauncher =
            registerForActivityResult(new ActivityResultContracts.CreateDocument("text/plain"),
                    uri -> {
                        if (uri != null) writeMenuToFile(uri);
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyWindowPadding();

        binding.imageLogo.setOnClickListener(v ->
                startActivity(new Intent(this, AboutActivity.class)));

        binding.btnShare.setOnClickListener(v -> {
            String dish = binding.dish1.getText() + " — " + binding.price1.getText();
            String text = getString(R.string.share_text, dish);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, text);
            startActivity(Intent.createChooser(intent, getString(R.string.btn_share)));
        });

        binding.btnExport.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                        .setTitle(R.string.dialog_export_title)
                        .setMessage(R.string.dialog_export_message)
                        .setNegativeButton(android.R.string.cancel, null)
                        .setPositiveButton(android.R.string.ok,
                                (dialog, which) -> exportLauncher.launch("menu.txt"))
                        .show());
    }

    private void applyWindowPadding() {
        View content = binding.getRoot();
        ViewCompat.setOnApplyWindowInsetsListener(content, (view, insets) -> {
            view.post(() -> updateWindowPadding(view, insets));
            return insets;
        });
        content.post(() -> {
            WindowInsetsCompat insets = ViewCompat.getRootWindowInsets(content);
            if (insets != null) updateWindowPadding(content, insets);
        });
        ViewCompat.requestApplyInsets(content);
    }

    private void updateWindowPadding(View view, WindowInsetsCompat insets) {
        Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                | WindowInsetsCompat.Type.displayCutout());
        int[] rootPosition = new int[2];
        view.getLocationInWindow(rootPosition);
        int top = bars.top;
        View actionBar = findViewById(androidx.appcompat.R.id.action_bar_container);
        if (actionBar != null && actionBar.isShown()) {
            int[] barPosition = new int[2];
            actionBar.getLocationInWindow(barPosition);
            top = Math.max(top, barPosition[1] + actionBar.getHeight());
        }
        view.setPadding(bars.left, Math.max(0, top - rootPosition[1]), bars.right, bars.bottom);
    }

    private void writeMenuToFile(Uri uri) {
        boolean isDark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        String themeName = isDark ? "dark" : getString(R.string.theme_name);

        StringBuilder sb = new StringBuilder();
        sb.append(getString(R.string.export_theme)).append(themeName).append("\n");
        sb.append(getString(R.string.export_category)).append(binding.tabBreakfast.getText()).append("\n");
        sb.append(binding.dish1.getText()).append(" — ").append(binding.price1.getText()).append("\n");
        sb.append(binding.dish2.getText()).append(" — ").append(binding.price2.getText()).append("\n");
        sb.append(binding.dish3.getText()).append(" — ").append(binding.price3.getText()).append("\n");

        try (OutputStream out = getContentResolver().openOutputStream(uri)) {
            if (out == null) throw new IOException("Unable to open document");
            out.write(sb.toString().getBytes(StandardCharsets.UTF_8));
        } catch (IOException | SecurityException e) {
            Toast.makeText(this, R.string.export_error, Toast.LENGTH_SHORT).show();
        }
    }
}
