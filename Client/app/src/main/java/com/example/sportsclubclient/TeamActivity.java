package com.example.sportsclubclient;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;

public class TeamActivity extends AppCompatActivity implements TeamListFragment.OnItemActionListener, ClubMemberClient.MessageReceiver, TeamSelectionFragment.OnTeamSelectionListener {
    private TextView tvWelcome, tvPracticeSchedule, tvDay, tvTime, tvLocation;
    private LinearLayout layoutSchedule;
    private Button btnLeave, btnDisconnect;

    private ClubMemberClient client;
    private String memberName;
    private TeamInfo currentTeam;
    private List<TeamInfo> availableTeams = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_team);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        layoutSchedule = findViewById(R.id.layout_schedule);
        tvWelcome = findViewById(R.id.tv_welcome);
        tvPracticeSchedule = findViewById(R.id.tv_practice_schedule);
        tvDay = findViewById(R.id.tv_day);
        tvTime = findViewById(R.id.tv_time);
        tvLocation = findViewById(R.id.tv_location);
        btnLeave = findViewById(R.id.btn_leave);
        btnDisconnect = findViewById(R.id.btn_disconnect);

        memberName = getIntent().getStringExtra("member_name");
        String ip = getIntent().getStringExtra("server_ip");

        loadSavedTeam();

        if(savedInstanceState == null&& currentTeam == null){
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.frame_layout,new TeamListFragment())
                    .commit();
        }

        client = new ClubMemberClient(ip,5050,this,memberName);
        client.connect();
        client.send(new RequestTeamsMessage("CLIENT"));

        btnLeave.setOnClickListener(v -> {
            client.send(new LeaveTeamMessage("CLIENT"));
        });

        btnDisconnect.setOnClickListener(v -> {
            client.disconnect();
            finish();
        });

        // if not in a team


        //if in a team unhide ui elements and populate

    }

    private void loadSavedTeam() {
        try (FileInputStream fis = openFileInput("my_teams.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 5 && parts[0].equals(memberName)) {
                    currentTeam = new TeamInfo(parts[1], parts[2], parts[3], parts[4]);
                    showTeamUI(currentTeam);
                    break;
                }
            }
        } catch (IOException ignored) {
            // File does not exist yet
        }
    }

    private void showTeamUI(TeamInfo team) {
        String name = team.getTeamName();
        if (name.equalsIgnoreCase("Hockey")) {
            tvWelcome.setText(R.string.tv_welcome_hockey);
        } else if (name.equalsIgnoreCase("Cricket")) {
            tvWelcome.setText(R.string.tv_welcome_cricket);
        } else if (name.equalsIgnoreCase("Tennis")) {
            tvWelcome.setText(R.string.tv_welcome_tennis);
        } else {
            tvWelcome.setText("Welcome to the " + name + " team!");
        }

        layoutSchedule.setVisibility(View.VISIBLE);
        btnLeave.setVisibility(View.VISIBLE);
        tvDay.setText(team.getDay());
        tvTime.setText(team.getTime());
        tvLocation.setText(team.getLocation());
    }

    private TeamInfo findTeamByName(String teamName) {
        for (TeamInfo t : availableTeams) {
            if (t.getTeamName().equalsIgnoreCase(teamName)) {
                return t;
            }
        }
        return null;
    }

    @Override
    public void onItemSelected(TeamInfo team) {
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.frame_layout,TeamSelectionFragment.newInstance(team))
                .addToBackStack(null)
                .commit();
    }

    @Override
    public void onMessageReceived(Message msg) {
        runOnUiThread(() -> {
            if (msg instanceof TeamsListedMessage) {
                availableTeams = ((TeamsListedMessage) msg).getTeams();

                Fragment current = getSupportFragmentManager().findFragmentById(R.id.frame_layout);
                if (current instanceof TeamListFragment) {
                    ((TeamListFragment) current).updateTeams(availableTeams);
                }

            } else if (msg instanceof TeamJoinedMessage) {
                TeamJoinedMessage joinedMsg = (TeamJoinedMessage) msg;
                if (joinedMsg.getMemberName().equals(memberName)) {
                    TeamInfo matched = findTeamByName(joinedMsg.getTeamName());
                    if (matched != null) {
                        currentTeam = matched;
                        showTeamUI(currentTeam);
                        Log.i("TeamActivity", memberName + " joined " + currentTeam.getTeamName());

                        // Save to internal file storage (my_teams.txt)
                        String record = memberName + "|" + currentTeam.getTeamName() + "|"
                                + currentTeam.getDay() + "|" + currentTeam.getTime() + "|"
                                + currentTeam.getLocation() + "\n";
                        try (FileOutputStream fos = openFileOutput("my_teams.txt", MODE_APPEND)) {
                            fos.write(record.getBytes());
                        } catch (IOException e) {
                            Log.e("TeamActivity", "Error writing my_teams.txt", e);
                        }
                    }
                }

            } else if (msg instanceof TeamLeftMessage) {
                TeamLeftMessage leftMsg = (TeamLeftMessage) msg;
                if (leftMsg.getMemberName().equals(memberName)) {
                    currentTeam = null;
                    removeSavedTeam(memberName);
                    tvWelcome.setText(R.string.tv_join);
                    layoutSchedule.setVisibility(View.INVISIBLE);
                    btnLeave.setVisibility(View.INVISIBLE);
                    Log.i("TeamActivity", memberName + " left team " + leftMsg.getTeamName());

                    getSupportFragmentManager().beginTransaction()
                            .replace(R.id.frame_layout, new TeamListFragment())
                            .commit();
                    client.send(new RequestTeamsMessage("CLIENT"));
                }
            }
        });

    }

    @Override
    public void onConnectionError(String error) {
        runOnUiThread(() ->
                Toast.makeText(this, "Connection error: " + error, Toast.LENGTH_SHORT).show()
        );
    }

    @Override
    public void onTeamConfirmed(TeamInfo team) {
        client.send(new JoinTeamMessage("CLIENT", team.getTeamName()));
        getSupportFragmentManager().popBackStack();
    }

    @Override
    public void onSelectionCancelled() {
        getSupportFragmentManager().popBackStack();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (client != null && isFinishing()) {
            client.disconnect();
        }
    }

    private void removeSavedTeam(String member) {
        List<String> remainingLines = new ArrayList<>();
        try (FileInputStream fis = openFileInput("my_teams.txt");
             BufferedReader reader = new BufferedReader(new InputStreamReader(fis))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length == 5 && !parts[0].equals(member)) {
                    remainingLines.add(line);
                }
            }
        } catch (IOException ignored) {
            return;
        }

        try (FileOutputStream fos = openFileOutput("my_teams.txt", MODE_PRIVATE)) {
            for (String record : remainingLines) {
                fos.write((record + "\n").getBytes());
            }
        } catch (IOException e) {
            Log.e("TeamActivity", "Error updating my_teams.txt", e);
        }
    }
}