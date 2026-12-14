package com.example.sportsclubclient;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class ClubMemberClient {

    public interface MessageReceiver{
        void onMessageReceived(Message msg);
        void onConnectionError(String error);
    }

    private final String ip;
    private final int port;
    private final MessageReceiver receiver;
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private final BlockingQueue<Message> outgoing = new LinkedBlockingQueue<>();
    private Thread writeThread, readThread;
    private final String memberName;

    public ClubMemberClient(String ip, int port, MessageReceiver receiver,String memberName) {
        this.ip = ip;
        this.port = port;
        this.receiver = receiver;
        this.memberName = memberName;
    }

    public void send(Message msg){
        outgoing.offer(msg);
    }

    public void connect(){
        readThread = new Thread(() -> {
            try {
                socket = new Socket(ip,port);
                out = new ObjectOutputStream(socket.getOutputStream());
                out.flush();
                in = new ObjectInputStream(socket.getInputStream());
                outgoing.offer(new SetMemberNameMessage("CLIENT",memberName));

                writeThread = new Thread(() -> {
                    try{
                        while(!Thread.currentThread().isInterrupted()){
                            Message msg = outgoing.take();
                            out.writeObject(msg);
                            out.flush();
                        }
                    } catch (Exception e) {}
                });
                writeThread.start();

                while(!Thread.currentThread().isInterrupted()){
                    Message msg = (Message) in.readObject();
                    if(msg instanceof QuitMessage) break;
                    if(receiver != null) receiver.onMessageReceived(msg);
                }
            } catch (Exception e) {
                if(receiver != null) receiver.onConnectionError(e.getMessage());
            }
        });
        readThread.start();
    }

    public void disconnect() {
        new Thread(() -> {
            try {
                if (out != null && socket != null && !socket.isClosed()) {
                    out.writeObject(new QuitMessage("CLIENT"));
                    out.flush();
                }
            } catch (IOException ignored) {
            } finally {
                if (readThread != null) readThread.interrupt();
                if (writeThread != null) writeThread.interrupt();
                try {
                    if (socket != null && !socket.isClosed()) socket.close();
                } catch (IOException ignored) {}
            }
        }).start();
    }
}
