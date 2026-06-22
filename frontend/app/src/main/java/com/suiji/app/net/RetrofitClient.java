package com.suiji.app.net;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit 单例。
 * 注意：Android 模拟器访问宿主机用 10.0.2.2；真机用电脑局域网 IP。
 */
public class RetrofitClient {

    // 模拟器访问本机后端的地址（后端端口 8081）
    public static final String BASE_URL = "http://10.0.2.2:8081/";

    private static ApiService api;

    public static ApiService api() {
        if (api == null) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(logging)
                    .build();

            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            api = retrofit.create(ApiService.class);
        }
        return api;
    }
}
