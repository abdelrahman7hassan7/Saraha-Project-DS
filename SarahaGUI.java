
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.*;

public class SarahaGUI {

    private final SarahaProjectDS app;
    private final JFrame frame = new JFrame("Saraha for DS");
    private User loggedUser;
    private JTextArea output;

    public SarahaGUI(SarahaProjectDS app) {
        this.app = app;
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(720, 480);
        frame.setLocationRelativeTo(null);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                app.save();
                frame.dispose();
            }
        });
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            SarahaProjectDS app = new SarahaProjectDS();
            app.load();
            new SarahaGUI(app).showLogin();
        });
    }
    
    void showLogin() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        JTextField username = new JTextField();
        JPasswordField password = new JPasswordField();
        panel.add(new JLabel("Username"));
        panel.add(username);
        panel.add(new JLabel("Password"));
        panel.add(password);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 0));
        JButton login = new JButton("Log in");
        JButton register = new JButton("Register");
        buttons.add(login);
        buttons.add(register);
        panel.add(buttons);

        login.addActionListener(e -> authenticate(username.getText(), password.getPassword(), false));
        register.addActionListener(e -> authenticate(username.getText(), password.getPassword(), true));
        frame.setContentPane(panel);
        frame.setTitle("Saraha for DS - Log in");
        frame.setVisible(true);
    }

    private void authenticate(String name, char[] password, boolean registering) {
        String cleanName = name.trim();
        if (cleanName.isEmpty() || password.length == 0) {
            showError("Enter a username and password.");
            return;
        }
        String pass = new String(password);
        loggedUser = registering ? app.register(cleanName, pass) : app.login(cleanName, pass);
        if (loggedUser == null) {
            showError(registering ? "That username is already taken." : "Username or password is incorrect.");
            return;
        }
        showDashboard();
    }

    private void showDashboard() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel heading = new JLabel("Welcome, " + loggedUser.username + "  |  Your ID: " + loggedUser.id);
        root.add(heading, BorderLayout.NORTH);

        output = new JTextArea();
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        root.add(new JScrollPane(output), BorderLayout.CENTER);

        JPanel actions = new JPanel(new GridLayout(0, 3, 8, 8));
        addAction(actions, "Send message", this::sendMessage);
        addAction(actions, "Undo last sent", () -> showResult(app.undoLast(loggedUser), "Last message undone.", "Nothing to undo."));
        addAction(actions, "Add contact", this::addContact);
        addAction(actions, "Remove contact", this::removeContact);
        addAction(actions, "Search contact", this::searchContact);
        addAction(actions, "Contacts by messages", this::showSortedContacts);
        addAction(actions, "Sent messages", this::showSent);
        addAction(actions, "Received messages", this::showReceived);
        addAction(actions, "Add favorite", this::addFavorite);
        addAction(actions, "Remove oldest favorite", () -> showResult(app.removeOldestFavorite(loggedUser), "Favorite removed.", "No favorites to remove."));
        addAction(actions, "View favorites", this::showFavorites);
        addAction(actions, "Refresh", this::refresh);
        root.add(actions, BorderLayout.SOUTH);

        frame.setContentPane(root);
        frame.setTitle("Saraha for DS");
        frame.revalidate();
        refresh();
    }

    private void addAction(JPanel panel, String title, Runnable action) {
        JButton button = new JButton(title);
        button.addActionListener(e -> action.run());
        panel.add(button);
    }

    private String ask(String prompt) {
        return JOptionPane.showInputDialog(frame, prompt);
    }

    private Integer askId(String prompt) {
        String value = ask(prompt);
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            showError("Enter a valid number.");
            return null;
        }
    }

    private void sendMessage() {
        Integer receiverId = askId("Send to user ID:");
        if (receiverId == null) {
            return;
        }
        String text = ask("Write your message:");
        if (text == null) {
            return;
        }
        showResult(app.sendMessage(loggedUser, receiverId, text), "Message sent.", "Could not send. Check the user ID and message.");
        refresh();
    }

    private void addContact() {
        Integer id = askId("User ID to add (they must have messaged you first):");
        if (id != null) {
            showResult(app.addContact(loggedUser, id), "Contact added.", "Could not add that contact.");
        }
        refresh();
    }

    private void removeContact() {
        Integer id = askId("Contact ID to remove:");
        if (id != null) {
            showResult(app.removeContact(loggedUser, id), "Contact removed.", "Contact not found.");
        }
        refresh();
    }

    private void searchContact() {
        Integer id = askId("User ID to search:");
        if (id == null) {
            return;
        }
        User user = app.findUserById(id);
        if (user == null) {
            showError("User not found.");
        } else {
            showInfo("User found: " + user.username + " (ID " + user.id + ")");
        }
    }

    private void showSortedContacts() {
        StringBuilder text = new StringBuilder("Contacts sorted by message count:\n");
        for (int id : app.contactsSortedByMessages(loggedUser)) {
            User contact = app.findUserById(id);
            text.append(contact == null ? "ID " + id : contact.username + " (ID " + id + ")")
                    .append(" - ").append(app.countBetween(loggedUser, id)).append(" messages\n");
        }
        output.setText(text.toString());
    }

    private void showSent() {
        StringBuilder text = new StringBuilder("Sent messages (latest first):\n");
        for (Message m : app.sentLatestFirst(loggedUser)) {
            text.append(format(m, true)).append('\n');
        }
        output.setText(text.toString());
    }

    private void showReceived() {
        Integer id = askId("Show received messages from user ID:");
        if (id == null) {
            return;
        }
        StringBuilder text = new StringBuilder("Messages from user ID ").append(id).append(":\n");
        for (Message m : app.receivedFrom(loggedUser, id)) {
            text.append(format(m, false)).append('\n');
        }
        output.setText(text.toString());
    }

    private void addFavorite() {
        Integer id = askId("Message ID to add to favorites:");
        if (id != null) {
            showResult(app.addFavorite(loggedUser, id), "Added to favorites.", "Message not found in your inbox, or already favorited.");
        }
        refresh();
    }

    private void showFavorites() {
        StringBuilder text = new StringBuilder("Favorites (oldest first):\n");
        for (Message m : loggedUser.favorites) {
            text.append(format(m, false)).append('\n');
        }
        output.setText(text.toString());
    }

    private void refresh() {
        if (output == null) {
            return;
        }
        StringBuilder text = new StringBuilder("Your contacts:\n");
        if (loggedUser.contacts.isEmpty()) {
            text.append("No contacts yet.\n");
        }
        for (int id : loggedUser.contacts) {
            User contact = app.findUserById(id);
            text.append(contact == null ? "ID " + id : contact.username + " (ID " + id + ")")
                    .append(" - ").append(app.countBetween(loggedUser, id)).append(" messages\n");
        }
        output.setText(text.toString());
    }

    private String format(Message m, boolean showReceiver) {
        return "[#" + m.id + "] " + (showReceiver ? "To ID " + m.receiverId : "From ID " + m.senderId) + ": " + m.text;
    }

    private void showResult(boolean success, String successText, String failureText) {
        if (success) {
            showInfo(successText);
        } else {
            showError(failureText);
        }
    }

    private void showInfo(String text) {
        JOptionPane.showMessageDialog(frame, text, "Saraha", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String text) {
        JOptionPane.showMessageDialog(frame, text, "Saraha", JOptionPane.ERROR_MESSAGE);
    }
}