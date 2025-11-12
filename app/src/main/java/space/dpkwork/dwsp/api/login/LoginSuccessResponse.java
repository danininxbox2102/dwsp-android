package space.dpkwork.dwsp.api.login;

import com.google.gson.annotations.SerializedName;

public class LoginSuccessResponse {
    @SerializedName("success")
    private boolean success;

    public LoginSuccessResponse(boolean success) {
        this.success = success;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    @Override
    public String toString() {
        return "SuccessResponse{" +
                "success=" + success +
                '}';
    }
}
