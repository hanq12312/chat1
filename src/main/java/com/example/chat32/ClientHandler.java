import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private ChatServer server;
    private String username;
    private boolean isRunning;

    public ClientHandler(Socket socket, ChatServer server) {
        this.clientSocket = socket;
        this.server = server;
        this.isRunning = true;
    }

    @Override
    public void run() {
        try {
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            in = new ObjectInputStream(clientSocket.getInputStream());

            // 处理登录或注册
            handleAuthentication();

            // 发送历史消息
            sendMessageHistory();

            // 处理消息
            while (isRunning) {
                Object object = in.readObject();
                if (object instanceof Message) {
                    Message message = (Message) object;
                    System.out.println("Received: " + message);
                    server.broadcastMessage(message);
                } else if (object instanceof String && object.equals("/quit")) {
                    logout();
                    break;
                }
            }
        } catch (IOException | ClassNotFoundException e) {
            if (isRunning) {
                System.err.println("Error handling client " + username + ": " + e.getMessage());
                if (username != null) {
                    logout();
                }
            }
        } finally {
            try {
                if (in != null) in.close();
                if (out != null) out.close();
                clientSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing client resources: " + e.getMessage());
            }
        }
    }

    private void handleAuthentication() throws IOException, ClassNotFoundException {
        while (true) {
            String command = (String) in.readObject();
            if (command.startsWith("/login")) {
                String[] parts = command.split(" ", 3);
                if (parts.length == 3) {
                    String user = parts[1];
                    String pass = parts[2];
                    if (server.login(user, pass, this)) {
                        out.writeObject("SUCCESS");
                        out.flush();
                        this.username = user;
                        System.out.println(user + " logged in");
                        break;
                    } else {
                        out.writeObject("FAILED: Invalid username or password, or user already online");
                        out.flush();
                    }
                }
            } else if (command.startsWith("/register")) {
                String[] parts = command.split(" ", 3);
                if (parts.length == 3) {
                    String user = parts[1];
                    String pass = parts[2];
                    if (server.register(user, pass)) {
                        out.writeObject("SUCCESS");
                        out.flush();
                    } else {
                        out.writeObject("FAILED: Username already exists");
                        out.flush();
                    }
                }
            }
        }
    }

    private void sendMessageHistory() throws IOException {
        List<Message> history = server.getMessageHistory();
        out.writeObject("/history");
        out.writeObject(history);
        out.flush();
    }

    public void sendMessage(Message message) {
        try {
            out.writeObject(message);
            out.flush();
        } catch (IOException e) {
            System.err.println("Error sending message to " + username + ": " + e.getMessage());
        }
    }

    public void sendOnlineUsers(List<String> onlineUsers) {
        try {
            out.writeObject("/users");
            out.writeObject(onlineUsers);
            out.flush();
        } catch (IOException e) {
            System.err.println("Error sending user list to " + username + ": " + e.getMessage());
        }
    }

    public void logout() {
        isRunning = false;
        if (username != null) {
            System.out.println(username + " logged out");
            server.logout(username);
        }
    }

    public String getUsername() {
        return username;
    }
}