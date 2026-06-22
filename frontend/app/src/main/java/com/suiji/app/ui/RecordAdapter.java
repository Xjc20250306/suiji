package com.suiji.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.suiji.app.R;
import com.suiji.app.model.ApiRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * 通用记录列表适配器：展示 summary + 时间，长按回调用于删除。
 */
public class RecordAdapter extends RecyclerView.Adapter<RecordAdapter.VH> {

    public interface OnLongClick { void onLongClick(ApiRecord record); }

    private final List<ApiRecord> data = new ArrayList<>();
    private final OnLongClick longClick;

    public RecordAdapter(OnLongClick longClick) {
        this.longClick = longClick;
    }

    public void setData(List<ApiRecord> list) {
        data.clear();
        if (list != null) data.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_record, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        ApiRecord r = data.get(position);
        h.summary.setText(r.summary());
        h.time.setText(formatTime(r.happenedAt));
        h.itemView.setOnLongClickListener(v -> {
            if (longClick != null) longClick.onLongClick(r);
            return true;
        });
    }

    @Override
    public int getItemCount() { return data.size(); }

    /** "2026-06-21T10:52:17.49" -> "2026-06-21 10:52" */
    private String formatTime(String t) {
        if (t == null) return "";
        String s = t.replace('T', ' ');
        return s.length() >= 16 ? s.substring(0, 16) : s;
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView summary, time;
        VH(@NonNull View v) {
            super(v);
            summary = v.findViewById(R.id.tvSummary);
            time = v.findViewById(R.id.tvTime);
        }
    }
}
