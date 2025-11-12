package space.dpkwork.dwsp;

import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Objects;

import space.dpkwork.dwsp.api.login.LoginCallback;
import space.dpkwork.dwsp.auth.AuthManager;

public class AuthActivity extends AppCompatActivity {

    public boolean isLoading = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.auth_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    public void gotoKeyCheck(View view){
        if (isLoading) return;
        setContentView(R.layout.auth_key_check);
    }

    public void gotoLogin(View view){
        if (isLoading) return;
        setContentView(R.layout.auth_login);
    }

    private void setLoaderState(boolean isLoading){
        this.isLoading = isLoading;

        LinearLayout loginBtn = findViewById(R.id.login_btn);
        FrameLayout loginLoader = findViewById(R.id.login_loader);

        if (loginBtn != null && this.isLoading) {
            loginBtn.setVisibility(View.GONE);
            loginLoader.setVisibility(View.VISIBLE);
        }

        if (loginBtn != null && !this.isLoading) {
            loginBtn.setVisibility(View.VISIBLE);
            loginLoader.setVisibility(View.GONE);
        }
    }

    public void handleLogin(View view){
        if (isLoading) return;
        setLoaderState(true);


        EditText loginField = findViewById(R.id.username_login);
        EditText passwordField = findViewById(R.id.password_login);

        Context ctx = this;

        LoginCallback cb = new LoginCallback() {
            @Override
            public void onCompleted(String status) {
                setLoaderState(false);
                String msg = "";

                if (Objects.equals(status, "success")) msg = "Successfully authorised";
                if (Objects.equals(status, "failed")) msg = "Auth failed";
                if (Objects.equals(status, "network_error")) msg = "Unable to send request: network_error";

                new AlertDialog.Builder(ctx)
                        .setTitle("Done")
                        .setMessage(status)
                        .setPositiveButton(android.R.string.ok, (dialog, which) -> {})
                        .setIconAttribute(android.R.attr.alertDialogIcon)
                        .show();
            }
        };

        AuthManager.login(loginField.getText().toString(), passwordField.getText().toString(),cb);

    }
}