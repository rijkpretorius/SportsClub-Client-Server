import com.example.sportsclubclient.Message;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class SportsClubServer {
    private final List<ClubMember> clients = new CopyOnWriteArrayList<>();
    private final Teams manager = new Teams();

    public static void main(String[] args) throws IOException {
        new SportsClubServer().start(5050);
    }

    public void start(int port) throws IOException {
        ServerSocket serverSocket = new ServerSocket(port);
        System.out.println("Server ip: " + serverSocket.getInetAddress().getHostAddress());
        int clientCount = 0;
        while (true) {
            Socket clientSocket = serverSocket.accept();
            clientCount++;
            System.out.println("Client #" + clientCount + " connected");

            ClubMember newClient = new ClubMember(manager, clientSocket, this);
            clients.add(newClient);
            newClient.start();
        }
    }

    public void broadcast(Message message) {
        for (ClubMember client : clients) {
            client.send(message);
        }
    }

    public void removeClient(ClubMember client) {
        clients.remove(client);
    }
}
