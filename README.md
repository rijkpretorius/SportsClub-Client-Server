# Sports Club Management System (Java Server & Android Client)

A full-stack, multi-threaded client-server application built in Java and Android. The console-based server manages sports team schedules and member enrollments concurrently over TCP sockets, while the native Android app lets club members connect, browse teams, join or leave a squad, and persist their active team locally.

## Project Structure

```text
├── Server/                  # IntelliJ IDEA Java TCP Server
│   ├── src/
│   │   ├── com/example/sportsclubclient/   # Shared Serializable protocol & models
│   │   ├── SportsClubServer.java           # ServerSocket listener & client registry
│   │   ├── ClubMember.java                 # Per-client Read/Write socket threads
│   │   ├── ScheduleManager.java            # Regex schedule parser
│   │   └── Teams.java                      # Thread-safe team & roster manager
│   └── teams_schedule_data.txt             # Team practice schedule data
└── Client/                  # Android Studio Project (Java)
    └── app/src/main/
        ├── java/com/example/sportsclubclient/
        │   ├── MainActivity.java           # Server IP & member login (SharedPreferences)
        │   ├── TeamActivity.java           # Host activity, socket lifecycle & file I/O
        │   ├── ClubMemberClient.java       # Background TCP socket & BlockingQueue threads
        │   ├── TeamListFragment.java       # RecyclerView displaying available teams
        │   ├── TeamSelectionFragment.java  # Team details & join confirmation
        │   └── TeamAdapter.java            # RecyclerView adapter & ViewHolder
        └── res/layout/                     # Activity, Fragment & CardView XML layouts

Key Technical Features
Custom Binary Socket Protocol: Shared Serializable message hierarchy (SetMemberNameMessage, RequestTeamsMessage, TeamsListedMessage, JoinTeamMessage, TeamJoinedMessage, LeaveTeamMessage, TeamLeftMessage, QuitMessage) transmitted via ObjectOutputStream / ObjectInputStream.

Concurrency & Thread Safety:

Server: Dedicated read/write threads per client backed by LinkedBlockingQueue, CopyOnWriteArrayList, ConcurrentHashMap, and ReentrantLock to prevent race conditions during roster updates.

Android Client: Off-main-thread socket I/O with a MessageReceiver callback interface bridging updates safely to the UI via runOnUiThread.

Schedule Validation: Uses Java Regular Expressions (Pattern & Matcher) to validate 24-hour practice times (09:00–23:59) when parsing teams_schedule_data.txt.

Android Architecture & Persistence: Dynamic Fragment transactions with back-stack navigation, RecyclerView with CardView items, SharedPreferences for connection settings, and internal file storage (my_teams.txt) for offline team persistence.
```
How to Run
1. Start the Java Server
Open the Server/ folder in IntelliJ IDEA.

Ensure teams_schedule_data.txt is in the Server/ root directory.

Run SportsClubServer.main() — the server will start listening on port 5050.

2. Launch the Android Client
Open the Client/ folder in Android Studio and run the app on an emulator or physical device.

Enter your Member Name and the Server IP:

Android Emulator: Use 10.0.2.2 (routes to your host machine's localhost).

Physical Device: Use your PC's local Wi-Fi IPv4 address (ensure both devices are on the same network and port 5050 is allowed through the firewall).

Tap Connect, select a team from the list, and confirm to view your practice schedule.
