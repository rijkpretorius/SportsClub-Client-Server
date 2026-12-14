import com.example.sportsclubclient.*;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClubMember extends Thread{
    private final Socket clientSocket;
    private final Teams manager;
    private final SportsClubServer server;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private final BlockingQueue<Message> outgoing = new LinkedBlockingQueue<>();
    private Thread writeThread;
    private String memberName;

    public ClubMember(Teams manager, Socket clientSocket, SportsClubServer server) {
        this.manager = manager;
        this.clientSocket = clientSocket;
        this.server = server;
    }

    public String getMemberName() {return memberName;}

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(clientSocket.getInputStream());

            writeThread = new Thread(() -> {
                try{
                    while(!Thread.currentThread().isInterrupted()) {
                        Message msg = outgoing.take();
                        out.reset();
                        out.writeObject(msg);
                        out.flush();
                    }
                } catch (Exception e) {}
            });
            writeThread.start();

            while(true) {
                Message incoming = (Message)in.readObject();
                // block to deal with messages
                if(incoming instanceof SetMemberNameMessage){
                    this.memberName = ((SetMemberNameMessage) incoming).getMemberName();
                    System.out.println("Member registered: " + memberName);
                } else if (incoming instanceof JoinTeamMessage){
                    String teamName = ((JoinTeamMessage) incoming).getTeamName();
                    manager.joinTeam(teamName, this);
                } else if (incoming instanceof LeaveTeamMessage){
                    manager.leaveTeam(this);
                } else if (incoming instanceof RequestTeamsMessage){
                    send(new TeamsListedMessage("SERVER", manager.getTeams()));
                } else if (incoming instanceof QuitMessage){
                    break;
                }
            }
        } catch (Exception e) {
            System.out.println("Client disconnected. " + e.getMessage());
        } finally {
            manager.leaveTeam(this);
            server.removeClient(this);
            if (writeThread != null) {writeThread.interrupt();}
            try {clientSocket.close();} catch (IOException e) {}
        }
    }

    public void send(Message message) {
        outgoing.offer(message);
    }
}
