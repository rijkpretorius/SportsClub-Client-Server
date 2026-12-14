package com.example.sportsclubclient;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import java.util.ArrayList;
import java.util.List;

public class TeamListFragment extends Fragment {
    public interface OnItemActionListener {
        void onItemSelected(TeamInfo team);
    }

    private OnItemActionListener listener;
    private TeamAdapter adapter;

    public void updateTeams(List<TeamInfo> list){
        adapter.updateData(list);
    }

    public TeamListFragment() {
        // Required empty public constructor
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnItemActionListener) {
            listener = (OnItemActionListener) context;
        } else {
            throw new RuntimeException(context + " must implement OnItemActionListener");
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_team_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        // Always use view.findViewById(...) inside a Fragment!
        RecyclerView recyclerView = view.findViewById(R.id.recycler_view);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new TeamAdapter(new ArrayList<>(), team -> {
            if(listener != null){
                listener.onItemSelected(team);
            }
        });
        recyclerView.setAdapter(adapter);
    }
}