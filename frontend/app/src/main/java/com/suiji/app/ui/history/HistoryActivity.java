package com.suiji.app.ui.history;

import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.suiji.app.R;
import com.suiji.app.net.RetrofitClient;
import com.suiji.app.util.Session;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 历史记录：展示最近 7 天的每日汇总。
 */
public class HistoryActivity extends AppCompatActivity {

    private static final int DAYS = 7;
    private DailyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        RecyclerView rv = findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new DailyAdapter();
        rv.setAdapter(adapter);

        load();
    }

    private void load() {
        long uid = new Session(this).getUserId();
        RetrofitClient.api().dailyStats(uid, DAYS)
                .enqueue(new Callback<List<Map<String, Object>>>() {
                    @Override
                    public void onResponse(@NonNull Call<List<Map<String, Object>>> call,
                                           @NonNull Response<List<Map<String, Object>>> resp) {
                        if (resp.isSuccessful() && resp.body() != null) {
                            adapter.setData(resp.body());
                        } else {
                            Toast.makeText(HistoryActivity.this, "加载失败：" + resp.code(), Toast.LENGTH_SHORT).show();
                        }
                    }
                    @Override
                    public void onFailure(@NonNull Call<List<Map<String, Object>>> call, @NonNull Throwable t) {
                        Toast.makeText(HistoryActivity.this, "网络错误：" + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
