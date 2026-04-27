import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.net.*;
import java.util.*;

public class ChatClient extends JFrame {

    JList<String> userList;
    DefaultListModel<String> userModel;

    JTextField messageField;

    PrintWriter out;
    BufferedReader in;

    String username;
    String selectedUser = "";

    Map<String, JPanel> chatMap = new HashMap<>();
    JPanel mainChatArea;

    public ChatClient() {

        username = JOptionPane.showInputDialog("Enter your name:");

        setTitle("Chat - " + username);
        setSize(800, 550);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        userModel = new DefaultListModel<>();
        userList = new JList<>(userModel);
        userList.setPreferredSize(new Dimension(150, 0));

        messageField = new JTextField();

        JButton sendBtn = new JButton("Send");
        JButton imgBtn = new JButton("📷");
        JButton videoBtn = new JButton("📞");

        mainChatArea = new JPanel(new CardLayout());

        add(new JScrollPane(userList), BorderLayout.WEST);
        add(mainChatArea, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(messageField, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();
        btnPanel.add(sendBtn);
        btnPanel.add(imgBtn);
        btnPanel.add(videoBtn);

        bottom.add(btnPanel, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        userList.addListSelectionListener(e -> {
            selectedUser = userList.getSelectedValue();

            if (!chatMap.containsKey(selectedUser)) {
                JPanel panel = createChatPanel();
                chatMap.put(selectedUser, panel);
                mainChatArea.add(new JScrollPane(panel), selectedUser);
            }

            CardLayout cl = (CardLayout) mainChatArea.getLayout();
            cl.show(mainChatArea, selectedUser);
        });

        sendBtn.addActionListener(e -> sendMessage());
        imgBtn.addActionListener(e -> sendImage());
        videoBtn.addActionListener(e -> sendVideo());

        connect();
    }

    JPanel createChatPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    void addMessage(String chatUser, String msg, boolean isMe) {

        if (!chatMap.containsKey(chatUser)) {
            JPanel panel = createChatPanel();
            chatMap.put(chatUser, panel);
            mainChatArea.add(new JScrollPane(panel), chatUser);
        }

        JPanel panel = chatMap.get(chatUser);

        JLabel label = new JLabel(msg);
        label.setOpaque(true);
        label.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        if (isMe) {
            label.setBackground(new Color(200, 255, 200));
        } else {
            label.setBackground(new Color(220, 220, 220));
        }

        panel.add(label);
        panel.revalidate();
    }

    void addImage(String chatUser, byte[] imgBytes, boolean isMe) {

        if (!chatMap.containsKey(chatUser)) {
            JPanel panel = createChatPanel();
            chatMap.put(chatUser, panel);
            mainChatArea.add(new JScrollPane(panel), chatUser);
        }

        JPanel panel = chatMap.get(chatUser);

        ImageIcon icon = new ImageIcon(imgBytes);

        // 🔹 Thumbnail
        Image img = icon.getImage().getScaledInstance(120, 120, Image.SCALE_SMOOTH);
        JLabel pic = new JLabel(new ImageIcon(img));

        panel.add(new JLabel(isMe ? "You sent image" : chatUser + " sent image"));
        panel.add(pic);

        pic.setCursor(new Cursor(Cursor.HAND_CURSOR));
        pic.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {

                JFrame frame = new JFrame("Image Viewer");
                frame.setSize(600, 600);

                JLabel fullImage = new JLabel(new ImageIcon(imgBytes));
                JScrollPane scroll = new JScrollPane(fullImage);

                frame.add(scroll);
                frame.setVisible(true);
            }
        });

        panel.revalidate();
    }

    void addVideo(String chatUser, String link) {

        JPanel panel = chatMap.get(chatUser);

        JLabel label = new JLabel(chatUser + " started a call");
        JButton btn = new JButton("Join Call");

        btn.addActionListener(e -> {
            try {
                Desktop.getDesktop().browse(new URI(link));
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        panel.add(label);
        panel.add(btn);
        panel.revalidate();
    }

    void connect() {
        try {

            Socket socket = new Socket("10.165.191.190", 5000);

            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(username);

            new Thread(() -> {
                try {
                    String msg;

                    while ((msg = in.readLine()) != null) {

                        if (msg.startsWith("USERS:")) {

                            String[] users = msg.substring(6).split(",");
                            userModel.clear();

                            for (String u : users) {
                                if (!u.equals(username)) {
                                    userModel.addElement(u);
                                }
                            }

                        } else {

                            String[] parts = msg.split(":", 3);
                            String sender = parts[0];

                            if (parts[1].equals("IMAGE")) {

                                byte[] img = Base64.getDecoder().decode(parts[2]);
                                addImage(sender, img, false);

                            } else if (parts[1].equals("VIDEO")) {

                                addVideo(sender, parts[2]);

                            } else {

                                addMessage(sender, sender + ": " + parts[1], false);
                            }
                        }
                    }
                } catch (Exception e) {
                }
            }).start();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void sendMessage() {
        if (selectedUser.isEmpty())
            return;

        String msg = messageField.getText();
        if (msg.isEmpty())
            return;

        out.println(selectedUser + ":" + username + ":" + msg);
        addMessage(selectedUser, "You: " + msg, true);

        messageField.setText("");
    }

    void sendImage() {
        try {
            JFileChooser fc = new JFileChooser();

            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {

                File file = fc.getSelectedFile();
                byte[] bytes = new FileInputStream(file).readAllBytes();

                String encoded = Base64.getEncoder().encodeToString(bytes);

                out.println(selectedUser + ":" + username + ":IMAGE:" + encoded);
                addImage(selectedUser, bytes, true);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    void sendVideo() {
        String link = "https://meet.google.com/";
        out.println(selectedUser + ":" + username + ":VIDEO:" + link);
        addMessage(selectedUser, "You started a call", true);
    }

    public static void main(String[] args) {
        new ChatClient().setVisible(true);
    }
}