package com.example.quranmemorizationforkids;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
public class SurahAdapter extends RecyclerView.Adapter<SurahAdapter.SurahViewHolder> {
    private final List<Surah> surahList;
    private final OnSurahClickListener listener;
    private int themeColor = -1;
    public interface OnSurahClickListener {
        void onSurahClick(Surah surah);
    }
    public SurahAdapter(List<Surah> surahList, OnSurahClickListener listener) {
        this.surahList = surahList;
        this.listener = listener;
    }
    // ── دالة لتحديث القائمة عند البحث ──
    public void updateList(List<Surah> newList) {
        this.surahList.clear();
        this.surahList.addAll(newList);
        notifyDataSetChanged();
    }
    public List<Surah> getSurahList() {
        return this.surahList;
    }
    public void setThemeColor(String colorStr) {
        try {
            this.themeColor = Color.parseColor(colorStr);
            notifyDataSetChanged();
        } catch (Exception ignored) {}
    }
    @NonNull
    @Override
    public SurahViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_surah, parent, false);
        return new SurahViewHolder(view);
    }
    @Override
    public void onBindViewHolder(@NonNull SurahViewHolder holder, int position) {
        Surah surah = surahList.get(position);
        holder.tvNumber.setText(String.valueOf(surah.getNumber()));
        holder.tvName.setText(surah.getName());

        int current = surah.getProgressAyah();
        int total = surah.getAyahsCount();
        holder.tvProgressText.setText(current + "/" + total);

        int percent = (int) (((float) current / total) * 100);
        holder.pbSurah.setProgress(percent);

        if (themeColor != -1) {
            holder.tvNumber.setBackgroundTintList(ColorStateList.valueOf(themeColor));
            holder.pbSurah.setProgressTintList(ColorStateList.valueOf(themeColor));
        }

        int currentNightMode = holder.itemView.getContext().getResources().getConfiguration().uiMode
                & android.content.res.Configuration.UI_MODE_NIGHT_MASK;

        if (currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES) {
            holder.tvName.setTextColor(Color.WHITE);
            holder.tvProgressText.setTextColor(Color.parseColor("#E0E0E0"));
        } else {
            holder.tvName.setTextColor(Color.parseColor("#0B132B"));
            holder.tvProgressText.setTextColor(Color.parseColor("#555555"));
        }

        holder.itemView.setOnClickListener(v -> listener.onSurahClick(surah));
    }
    @Override
    public int getItemCount() {
        return surahList.size();
    }

    static class SurahViewHolder extends RecyclerView.ViewHolder {
        TextView tvNumber, tvName, tvProgressText;
        ProgressBar pbSurah;
        SurahViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumber = itemView.findViewById(R.id.tv_surah_number);
            tvName   = itemView.findViewById(R.id.tv_surah_name);
            tvProgressText = itemView.findViewById(R.id.tv_progress_text);
            pbSurah  = itemView.findViewById(R.id.pb_surah_progress);
        }
    }
}