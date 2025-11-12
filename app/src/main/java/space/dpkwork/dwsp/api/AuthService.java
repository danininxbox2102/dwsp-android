package space.dpkwork.dwsp.api;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;
import space.dpkwork.dwsp.api.login.LoginRequest;
import space.dpkwork.dwsp.api.login.LoginSuccessResponse;

public interface AuthService {
    String ENDPOINT = "https://localhost:3000";
    @POST("/s/auth/login")
    Call<LoginSuccessResponse> loginUser(@Body LoginRequest requestBody);

}
