import com.example.sportsclubclient.TeamInfo;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ScheduleManager {
    private final Pattern pattern = Pattern.compile("^(0[9]|1[0-9]|2[0-3]):[0-5][0-9]$");
    private List<TeamInfo> teams = new ArrayList<>();

    public void loadTeamSchedule(String fileName) {
        try(BufferedReader br = new BufferedReader(new FileReader(fileName))){
            String line;
            while ((line = br.readLine()) != null){
                String[] split = line.split(",");
                String teamName = split[0];
                String day = split[1];
                String time = split[2];
                String location = split[3];
                Matcher matcher = pattern.matcher(time);

                if(matcher.matches()){
                    TeamInfo teamInfo = new TeamInfo(teamName, day, time, location);
                    teams.add(teamInfo);
                } else{
                    System.err.println("Invalid line: " + line);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<TeamInfo> getTeams() {
        if(teams.isEmpty()){
            System.out.println("No teams found");
            return null;
        } else {
            return teams;
        }
    }
}
