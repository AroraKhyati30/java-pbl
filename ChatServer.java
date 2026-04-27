import java.io.*;
import java.net.*;
import java.util.*;

public class ChatServer {

    static Map<String, PrintWriter> clients = new HashMap<>();

    public static void main(String[] args) throws Exception {

        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Server Started...");

        while (true) {
            Socket socket = serverSocket.accept();
            new ClientHandler(socket).start();
        }
    }

    static void sendUserList() {
        String users = "USERS:" + String.join(",", clients.keySet());
        for (PrintWriter writer : clients.values()) {
            writer.println(users);
        }
    }

    static class ClientHandler extends Thread {

        Socket socket;
        BufferedReader in;
        PrintWriter out;
        String username;

        ClientHandler(Socket socket) {
            this.socket = socket;
        }

        public void run() {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);

                username = in.readLine();
                clients.put(username, out);

                System.out.println(username + " connected");
                sendUserList();

                String msg;

                while ((msg = in.readLine()) != null) {

                    String[] parts = msg.split(":", 4);

                    String receiver = parts[0];
                    String sender = parts[1];

                    PrintWriter receiverWriter = clients.get(receiver);

                    if (receiverWriter != null) {

                        if (parts.length > 2 && parts[2].equals("IMAGE")) {
                            receiverWriter.println(sender + ":IMAGE:" + parts[3]);

                        } else if (parts.length > 2 && parts[2].equals("VIDEO")) {
                            receiverWriter.println(sender + ":VIDEO:" + parts[3]);

                        } else {
                            receiverWriter.println(sender + ":" + parts[2]);
                        }
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                if (username != null) {
                    clients.remove(username);
                    sendUserList();
                    System.out.println(username + " disconnected");
                }
            }
        }
    }
}