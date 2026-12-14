package com.example.sportsclubclient;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class TeamAdapter extends RecyclerView.Adapter<TeamAdapter.TeamViewHolder>{
    private List<TeamInfo> list;
    private TeamListFragment.OnItemActionListener listener;

    public TeamAdapter(List<TeamInfo> list, TeamListFragment.OnItemActionListener listener){
        this.list = list;
        this.listener = listener;
    }

    public void updateData(List<TeamInfo> newData){
        this.list = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TeamViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.team_card, parent, false);
        return new TeamViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull TeamViewHolder holder, int position) {
        TeamInfo team = list.get(position);
        holder.tvTeam.setText(team.getTeamName());
        holder.tvDay.setText(team.getDay());
        holder.tvTime.setText(team.getTime());
        holder.tvLocation.setText(team.getLocation());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemSelected(team);
        });
    }

    @Override
    public int getItemCount() {
        return list != null ? list.size() : 0;
    }

    static class TeamViewHolder extends RecyclerView.ViewHolder{
        TextView tvTeam, tvDay, tvTime, tvLocation;
        public TeamViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTeam = itemView.findViewById(R.id.tv_team);
            tvDay = itemView.findViewById(R.id.tv_card_day);
            tvTime = itemView.findViewById(R.id.tv_card_time);
            tvLocation = itemView.findViewById(R.id.tv_card_location);
        }
    }
}
