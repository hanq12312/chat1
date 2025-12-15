import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;

public class ChatClient extends JFrame {
    private static final String SERVER_ADDRESS = "localhost";
    private static final int SERVER_PORT = 12345;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;
    private String username;

    // GUI组件
    private JTextArea chatArea;
    private JTextField inputField;
    private JList<String> userList;
    private DefaultListModel<String> userListModel;
    private JButton sendButton;
    private JButton privateMessageButton;
    private String selectedUser = "ALL";

    public ChatClient() {
        initializeUI();
        connectToServer();
        startListening();
    }

    private void initializeUI() {
        setTitle("Chat Room");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // 聊天区域
        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        add(new JScrollPane(chatArea), BorderLayout.CENTER);

        // 用户列表
        userListModel = new DefaultListModel<>();
        userList = new JList<>(userListModel);
        userList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        userList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectedUser = userList.getSelectedValue();
                if (selectedUser != null) {
                    privateMessageButton.setText("Send to " + selectedUser);
                }
            }
        });
        JScrollPane userScrollPane = new JScrollPane(userList);
        userScrollPane.setPreferredSize(new Dimension(150, 0));
        add(userScrollPane, BorderLayout.EAST);

        // 输入区域和按钮
        JPanel inputPanel = new JPanel(new BorderLayout());
        inputField = new JTextField();
        inputField.addActionListener(e -> sendMessage());

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 5, 5));
        sendButton = new JButton("Send to All");
        sendButton.addActionListener(e -> {
            selectedUser = "ALL";
            sendMessage();
        });

        privateMessageButton = new JButton("Send to " + selectedUser);
        privateMessageButton.addActionListener(e -> sendMessage());

        buttonPanel.add(sendButton);
        buttonPanel.add(privateMessageButton);

        inputPanel.add(inputField, BorderLayout.CENTER);
        inputPanel.add(buttonPanel, BorderLayout.EAST);
        add(inputPanel, BorderLayout.SOUTH);

        // 登录对话框
        showLoginDialog();

        setVisible(true);
        inputField.requestFocus();
    }

    private void showLoginDialog() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        JTextField userField = new JTextField();
        JPasswordField passField = new JPasswordField();

        panel.add(new JLabel("Username:"));
        panel.add(userField);
        panel.add(new JLabel("Password:"));
        panel.add(passField);

        JButton registerButton = new JButton("Register");
        JButton loginButton = new JButton("Login");
        panel.add(registerButton);
        panel.add(loginButton);

        JDialog dialog = new JDialog(this, "Login", true);
        dialog.setContentPane(panel);
        dialog.pack();
        dialog.setLocationRelativeTo(this);

        // 登录按钮事件
        loginButton.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (!user.isEmpty() && !pass.isEmpty()) {
                try {
                    out.writeObject("/login " + user + " " + pass);
                    out.flush();
                    String response = (String) in.readObject();
                    if (response.startsWith("SUCCESS")) {
                        username = user;
                        setTitle("Chat Room - " + username);
                        dialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(dialog, response.substring(7), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (IOException | ClassNotFoundException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error communicating with server", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // 注册按钮事件
        registerButton.addActionListener(e -> {
            String user = userField.getText().trim();
            String pass = new String(passField.getPassword());
            if (!user.isEmpty() && !pass.isEmpty()) {
                try {
                    out.writeObject("/register " + user + " " + pass);
                    out.flush();
                    String response = (String) in.readObject();
                    if (response.startsWith("SUCCESS")) {
                        JOptionPane.showMessageDialog(dialog, "Registration successful! Please login.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(dialog, response.substring(7), "Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (IOException | ClassNotFoundException ex) {
                    JOptionPane.showMessageDialog(dialog, "Error communicating with server", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        dialog.setVisible(true);
    }

    private void connectToServer() {
        try {
            socket = new Socket(SERVER_ADDRESS, SERVER_PORT);
            out = new ObjectOutputStream(socket.getOutputStream());
            in = new ObjectInputStream(socket.getInputStream());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not connect to server: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void startListening() {
        Thread listenerThread = new Thread(() -> {
            try {
                while (true) {
                    Object object = in.readObject();
                    if (object instanceof Message) {
                        Message message = (Message) object;
                        chatArea.append(message.toString() + "\n");
                        chatArea.setCaretPosition(chatArea.getDocument().getLength());
                    } else if (object instanceof String && object.equals("/users")) {
                        @SuppressWarnings("unchecked")
                        List<String> users = (List<String>) in.readObject();
                        updateUserList(users);
                    } else if (object instanceof String && object.equals("/history")) {
                        @SuppressWarnings("unchecked")
                        List<Message> history = (List<Message>) in.readObject();
                        for (Message msg : history) {
                            chatArea.append(msg.toString() + "\n");
                        }
                        chatArea.setCaretPosition(chatArea.getDocument().getLength());
                    }
                }
            } catch (IOException | ClassNotFoundException e) {
                JOptionPane.showMessageDialog(this, "Disconnected from server: " + e.getMessage(), "Connection Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            }
        });
        listenerThread.start();
    }

    private void updateUserList(List<String> users) {
        SwingUtilities.invokeLater(() -> {
            userListModel.clear();
            userListModel.addElement("ALL"); // 广播选项
            for (String user : users) {
                userListModel.addElement(user);
            }
            if (selectedUser != null && userListModel.contains(selectedUser)) {
                userList.setSelectedValue(selectedUser, true);
            } else {
                userList.setSelectedIndex(0); // 默认选择"ALL"
                selectedUser = "ALL";
                privateMessageButton.setText("Send to " + selectedUser);
            }
        });
    }

    private void sendMessage() {
        String text = inputField.getText().trim();
        if (!text.isEmpty() && selectedUser != null) {
            try {
                Message message = new Message(username, text, selectedUser);
                out.writeObject(message);
                out.flush();
                chatArea.append(message.toString() + "\n");
                chatArea.setCaretPosition(chatArea.getDocument().getLength());
                inputField.setText("");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, "Error sending message: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    @Override
    protected void processWindowEvent(WindowEvent e) {
        if (e.getID() == WindowEvent.WINDOW_CLOSING) {
            try {
                if (socket != null && !socket.isClosed()) {
                    out.writeObject("/quit");
                    out.flush();
                    socket.close();
                }
            } catch (IOException ex) {
                // 忽略关闭时的错误
            }
        }
        super.processWindowEvent(e);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ChatClient::new);
    }
}