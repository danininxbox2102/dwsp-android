package space.dpkwork.dwsp.api;

import android.util.Log;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.security.cert.CertificateException;
import java.util.concurrent.TimeUnit;

import javax.net.ssl.HostnameVerifier;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSession;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class RetrofitClient {

    private static final String BASE_URL = "https://192.168.0.101:3000/"; // базовый URL должен заканчиваться на '/'

    private static AuthService instance;

    private RetrofitClient() {
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient.Builder okHttpClientBuilder = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS);

            // --- НАЧАЛО: Отключение проверки SSL для разработки (НЕБЕЗОПАСНО!) ---
            try {
                // Создаем менеджер доверия, который НЕ проверяет цепочки сертификатов
                final TrustManager[] trustAllCerts = new TrustManager[]{
                        new X509TrustManager() {
                            @Override
                            public void checkClientTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {
                                // Не проверяем клиентские сертификаты
                            }

                            @Override
                            public void checkServerTrusted(java.security.cert.X509Certificate[] chain, String authType) throws CertificateException {// Не проверяем серверные сертификаты (Именно здесь происходит обход ошибки "Trust anchor not found")
                            }

                            @Override
                            public java.security.cert.X509Certificate[] getAcceptedIssuers() {
                                return new java.security.cert.X509Certificate[]{}; // Принимаем любых эмитентов
                            }
                        }
                };

                // Инициализируем SSLContext с нашим "вседоверяющим" TrustManager
                final SSLContext sslContext = SSLContext.getInstance("SSL"); // Можно использовать "TLS"
                sslContext.init(null, trustAllCerts, new java.security.SecureRandom());

                // Создаем SSLSocketFactory из нашего SSLContext
                final SSLSocketFactory sslSocketFactory = sslContext.getSocketFactory();

                // Применяем наш SSLSocketFactory и TrustManager к OkHttpClient
                okHttpClientBuilder.sslSocketFactory(sslSocketFactory, (X509TrustManager) trustAllCerts[0]);

                // Также отключаем проверку имени хоста (HostnameVerifier)
                okHttpClientBuilder.hostnameVerifier(new HostnameVerifier() {
                    @Override
                    public boolean verify(String hostname, SSLSession session) {
                        return true; // Всегда возвращаем true, чтобы принимать любые имена хостов
                    }
                });

            } catch (Exception e) {
                Log.e("RetrofitClient", "Ошибка при настройке обхода SSL: " + e.getMessage(), e);
            }
            // --- КОНЕЦ: Отключение проверки SSL для разработки (НЕБЕЗОПАСНО!) ---


            OkHttpClient okHttpClient = okHttpClientBuilder.build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            instance = retrofit.create(AuthService.class);
        }
        return instance;
    }
}