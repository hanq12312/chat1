import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private static final int PORT = 12345;
    private ServerSocket serverSocket;
    private static ConcurrentHashMap<String, User> users = new ConcurrentHashMap<>();
    private static ConcurrentHashMap<String, ClientHandler> onlineClients = new ConcurrentHashMap<>();
    private static List<Message> messageHistory = new ArrayList<>();

    public ChatServer() {
        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("Chat server started on port " + PORT);

            // 测试用户（可选，用于快速验证）
            users.put("admin", new User("admin", "admin123"));
            users.put("user1", new User("user1", "user123"));

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("New client connected: " + clientSocket);
                ClientHandler clientHandler = new ClientHandler(clientSocket, this);
                new Thread(clientHandler).start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (IOException e) {
                System.err.println("Error closing server socket: " + e.getMessage());
            }
        }
    }

    public static void main(String[] args) {
        new ChatServer();
    }

    // 用户登录验证
    public synchronized boolean login(String username, String password, ClientHandler clientHandler) {
        User user = users.get(username);
        if (user != null && user.getPassword().equals(password) && !user.isOnline()) {
            user.setOnline(true);
            onlineClients.put(username, clientHandler);
            broadcastUserList();
            return true;
        }
        return false;
    }

    // 用户注册
    public synchronized boolean register(String username, String password) {
        if (!users.containsKey(username)) {
            users.put(username, new User(username, password));
            return true;
        }
        return false;
    }

    // 用户退出
    public synchronized void logout(String username) {
        User user = users.get(username);
        if (user != null) {
            user.setOnline(false);
        }
        onlineClients.remove(username);
        broadcastUserList();
    }

    // 广播消息
    public synchronized void broadcastMessage(Message message) {
        messageHistory.add(message);
        if (message.getRecipient().equals("ALL")) {
            for (ClientHandler client : onlineClients.values()) {
                if (!client.getUsername().equals(message.getSender())) {
                    client.sendMessage(message);
                }
            }
        } else {
            ClientHandler recipient = onlineClients.get(message.getRecipient());
            if (recipient != null) {
                recipient.sendMessage(message);
            }
        }
    }

    // 广播在线用户列表
    private synchronized void broadcastUserList() {
        List<String> onlineUsers = new ArrayList<>(onlineClients.keySet());
        for (ClientHandler client : onlineClients.values()) {
            client.sendOnlineUsers(onlineUsers);
        }
    }

    // 获取消息历史
    public synchronized List<Message> getMessageHistory() {
        return new ArrayList<>(messageHistory);
    }

    // 检查用户是否在线
    public synchronized boolean isUserOnline(String username) {
        return onlineClients.containsKey(username);
    }
}