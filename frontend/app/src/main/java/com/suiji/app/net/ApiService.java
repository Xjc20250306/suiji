package com.suiji.app.net;

import com.suiji.app.model.ApiRecord;
import com.suiji.app.model.AuthModels.AuthRequest;
import com.suiji.app.model.AuthModels.AuthResponse;
import com.suiji.app.model.AuthModels.ParseRequest;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * 后端 REST 接口定义。
 */
public interface ApiService {

    @POST("api/auth/register")
    Call<AuthResponse> register(@Body AuthRequest req);

    @POST("api/auth/login")
    Call<AuthResponse> login(@Body AuthRequest req);

    /** 核心：自然语言解析并入库，返回解析出的记录列表。 */
    @POST("api/parse")
    Call<List<ApiRecord>> parse(@Header("X-User-Id") long userId, @Body ParseRequest req);

    @GET("api/records")
    Call<List<ApiRecord>> records(@Header("X-User-Id") long userId,
                                  @Query("type") String type);

    @DELETE("api/records/{id}")
    Call<Void> deleteRecord(@Path("id") long id);

    @GET("api/stats/overview")
    Call<Map<String, Object>> overview(@Header("X-User-Id") long userId);

    /** 最近 N 天每日汇总 */
    @GET("api/stats/daily")
    Call<List<Map<String, Object>>> dailyStats(@Header("X-User-Id") long userId,
                                               @Query("days") int days);

    /** AI 健康分析（最近 7 天摄入/消耗），返回 {"analysis": "..."} */
    @GET("api/analysis/health")
    Call<Map<String, String>> analyzeHealth(@Header("X-User-Id") long userId);

    // —— 用户资料 ——
    @PUT("api/user/nickname")
    Call<Map<String, Object>> updateNickname(@Header("X-User-Id") long userId,
                                             @Body Map<String, String> body);

    @PUT("api/user/password")
    Call<Map<String, String>> changePassword(@Header("X-User-Id") long userId,
                                             @Body Map<String, String> body);
}
