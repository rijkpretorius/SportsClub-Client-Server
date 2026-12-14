package com.example.sportsclubclient;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

public class TeamSelectionFragment extends Fragment {
    public interface OnTeamSelectionListener {
        void onTeamConfirmed(TeamInfo team);
        void onSelectionCancelled();
    }

    private OnTeamSelectionListener listener;
    private static final String ARG_TEAM = "ARG_TEAM";
    private TeamInfo selectedTeam;

    public static TeamSelectionFragment newInstance(TeamInfo team) {
        TeamSelectionFragment fragment = new TeamSelectionFragment();
        Bundle args = new Bundle();
        args.putSerializable(ARG_TEAM, team);
        fragment.setArguments(args);
        return fragment;
    }


    public TeamSelectionFragment() {
        // Required empty public constructor
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnTeamSelectionListener) {
            listener = (OnTeamSelectionListener) context;
        } else {
            throw new RuntimeException(context + " must implement OnTeamSelectionListener");
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            selectedTeam = (TeamInfo) getArguments().getSerializable(ARG_TEAM);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_team_selection, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState){
        super.onViewCreated(view, savedInstanceState);

        TextView tvName = view.findViewById(R.id.tv_select_team);
        TextView tvDay = view.findViewById(R.id.tv_select_day);
        TextView tvTime = view.findViewById(R.id.tv_select_time);
        TextView tvLocation = view.findViewById(R.id.tv_select_location);
        Button btnConfirm = view.findViewById(R.id.btn_confirm);
        Button btnCancel = view.findViewById(R.id.btn_cancel);

        if (selectedTeam != null) {
            tvName.setText(selectedTeam.getTeamName());
            tvDay.setText(selectedTeam.getDay());
            tvTime.setText(selectedTeam.getTime());
            tvLocation.setText(selectedTeam.getLocation());
        }

        btnConfirm.setOnClickListener(v -> {
            if (listener != null && selectedTeam != null) {
                listener.onTeamConfirmed(selectedTeam);
            }
        });

        btnCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSelectionCancelled();
            }
        });
    }
}