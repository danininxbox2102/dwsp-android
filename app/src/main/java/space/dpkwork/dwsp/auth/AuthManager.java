package space.dpkwork.dwsp.auth;

import androidx.annotation.NonNull;
import android.util.Log;

import com.google.gson.Gson;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import space.dpkwork.dwsp.api.ErrorResponse;
import space.dpkwork.dwsp.api.RetrofitClient;
import space.dpkwork.dwsp.api.login.LoginCallback;
import space.dpkwork.dwsp.api.login.LoginRequest;
import space.dpkwork.dwsp.api.login.LoginSuccessResponse;

public class AuthManager {
    private static final String TAG = "AuthActivity";


    public static void login(String username, String password, LoginCallback cb) {
        LoginRequest loginRequest = new LoginRequest(username, password);

        Callback<LoginSuccessResponse> reqCb = new Callback<LoginSuccessResponse>() {
            @Override
            public void onResponse(@NonNull Call<LoginSuccessResponse> call, Response<LoginSuccessResponse> response) {
                if (response.isSuccessful()) {
                    LoginSuccessResponse successResponse = response.body();
                    if (successResponse != null && successResponse.isSuccess()) {
                        Log.d(TAG, "Login successful: " + successResponse.isSuccess());
                        // --- ВЫЗОВ КОЛЛБЭКА ПОСЛЕ УСПЕШНОГО ВХОДА ---
                        cb.onCompleted("success");
                        // ------------------------------------------
                    } else {
                        Log.e(TAG, "Login successful, but unexpected success status: " + successResponse);
                        // --- ВЫЗОВ КОЛЛБЭКА ДЛЯ ЛОГИЧЕСКОЙ ОШИБКИ (сервер вернул 200, но success=false) ---
                        cb.onCompleted("failed");
                        // ---------------------------------------------------------------------------------
                    }
                } else {
                    String errorBodyString = null;
                    try {
                        if (response.errorBody() != null) {
                            errorBodyString = response.errorBody().string();
                        }
                    } catch (IOException e) {
                        Log.e(TAG, "Error reading error body: " + e.getMessage());
                    }

                    if (errorBodyString != null && !errorBodyString.isEmpty()) {
                        try {
                            Gson gson = new Gson();
                            ErrorResponse errorResponse = gson.fromJson(errorBodyString, ErrorResponse.class);
                            Log.e(TAG, "Login failed. Code: " + errorResponse.getCode() +
                                    ", Message: " + errorResponse.getMessage() +
                                    ", Fields: " + errorResponse.getFields());
                            // --- ВЫЗОВ КОЛЛБЭКА ДЛЯ ОШИБКИ С СЕРВЕРА (например, 401 Unauthorized) ---
                            cb.onCompleted("failed"); // Можно также передать errorResponse.getMessage() или errorResponse.getCode() если LoginCallback это поддерживает
                            // -----------------------------------------------------------------------
                        } catch (Exception e) {
                            Log.e(TAG, "Failed to parse error body: " + errorBodyString, e);
                            Log.e(TAG, "Login failed with unknown error body format: " + response.code());
                            // --- ВЫЗОВ КОЛЛБЭКА ДЛЯ ОШИБКИ С СЕРВЕРА С НЕПАРСИРУЕМЫМ ТЕЛОМ ---
                            cb.onCompleted("failed");
                            // -----------------------------------------------------------------
                        }
                    } else {
                        Log.e(TAG, "Login failed: " + response.code() + " - No error body");
                        // --- ВЫЗОВ КОЛЛБЭКА ДЛЯ ОШИБКИ С СЕРВЕРА БЕЗ ТЕЛА ОШИБКИ ---
                        cb.onCompleted("failed");
                        // -------------------------------------------------------
                    }
                }
            }

            @Override
            public void onFailure(@NonNull Call<LoginSuccessResponse> call, @NonNull Throwable t) {
                Log.e(TAG, "Request failed: " + t.getMessage(), t);
                // --- ВЫЗОВ КОЛЛБЭКА ДЛЯ СБОЯ ЗАПРОСА (ошибка сети, таймаут и т.д.) ---
                cb.onCompleted("network_error");
                // --------------------------------------------------------------------
            }
        };

        RetrofitClient.getInstance().loginUser(loginRequest).enqueue(reqCb);
    }

}
