import com.example.sportsclubclient.Message;
import com.example.sportsclubclient.TeamInfo;
import com.example.sportsclubclient.TeamJoinedMessage;
import com.example.sportsclubclient.TeamLeftMessage;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.locks.ReentrantLock;


public class Teams {
    private final List<TeamInfo> teamInfoList = new CopyOnWriteArrayList<>();
    private final Map<TeamInfo, List<ClubMember>> clubMemberList = new ConcurrentHashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    public Teams() {
        ScheduleManager scheduleManager = new ScheduleManager();
        scheduleManager.loadTeamSchedule("teams_schedule_data.txt");
        List<TeamInfo> loaded = scheduleManager.getTeams();
        if (loaded != null) {
            for (TeamInfo info : loaded) {
                teamInfoList.add(info);
                clubMemberList.put(info, new CopyOnWriteArrayList<>());
            }
        }
    }

    public ArrayList<TeamInfo> getTeams() {
        lock.lock();
        try {
            return new ArrayList<>(teamInfoList);
        } finally {
            lock.unlock();
        }
    }

    public void joinTeam(String teamName, ClubMember member) {
        lock.lock();
        try {
            removeMemberFromAllTeams(member);

            for (TeamInfo team : teamInfoList) {
                if (team.getTeamName().equalsIgnoreCase(teamName)) {
                    List<ClubMember> members = clubMemberList.get(team);
                    if (members != null && !members.contains(member)) {
                        members.add(member);
                        member.send(new TeamJoinedMessage("SERVER", team.getTeamName(), member.getMemberName()));
                    }
                    break;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    public void leaveTeam (ClubMember member){
        lock.lock();
        try {
            String leftTeamName = removeMemberFromAllTeams(member);
            if (leftTeamName != null) {
                member.send(new TeamLeftMessage("SERVER", leftTeamName, member.getMemberName()));
            }
        } finally {
            lock.unlock();
        }
    }

    public void sendToTeam (String teamName, Message message){
        lock.lock();
        try {
            for (TeamInfo team : teamInfoList) {
                if (team.getTeamName().equalsIgnoreCase(teamName)) {
                    List<ClubMember> members = clubMemberList.get(team);
                    if (members != null) {
                        for (ClubMember m : members) {
                            m.send(message);
                        }
                    }
                    break;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    private String removeMemberFromAllTeams (ClubMember member){
        for (Map.Entry<TeamInfo, List<ClubMember>> entry : clubMemberList.entrySet()) {
            if (entry.getValue().remove(member)) {
                return entry.getKey().getTeamName();
            }
        }
        return null;
    }
}

