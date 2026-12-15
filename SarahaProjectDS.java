//base-----------------------------------------------------------------------------------------------------------------------------------------------------------

import java.io.*;
import java.util.*;
import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.GridLayout;

import java.awt.FlowLayout;

class Message {

    final int id, senderId, receiverId;
    final long time;
    final String text;

    Message(int id, int senderId, int receiverId, long time, String text) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.time = time;
        this.text = text;
    }

    @Override
    public String toString() {
        return "Message ID: " + id
                + ", Sender: " + senderId
                + ", Receiver: " + receiverId
                + ", Text: " + text;
    }
}

class User {

    final int id;

    final String username, password;
    final Set<Integer> contacts = new LinkedHashSet<>();   // contact IDs
    final List<Message> sent = new ArrayList<>();          // last element = latest (acts as undo stack)
    final List<Message> received = new ArrayList<>();
    final Deque<Message> favorites = new ArrayDeque<>();   // first = oldest (queue behaviour)

    User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }
}

public class SarahaProjectDS {
//using stack (lifo)

    static Stack<Message> sentMessages = new Stack<>();
    static ArrayList<Message> allMessages = new ArrayList<>();
    static ArrayList<User> contacts = new ArrayList<>();
    private LinkedList<User> users = new LinkedList<>();
    /*private int nextId = 1;*/

//Bodda
    private static final String USERS_FILE = "users.txt";
    private static final String MSGS_FILE = "messages.txt";
    private static final String FAVS_FILE = "favorites.txt";

    private final Map<Integer, User> usersById = new HashMap<>();
    private final Map<String, User> usersByName = new HashMap<>();
    private final Map<Integer, Message> messages = new TreeMap<>();
    private int nextUserId = 1, nextMsgId = 1;

    /*private UserManager userManager = new UserManager();*/

 /* 1: register / login */
    User register(String username, String password) {
        if (usersByName.containsKey(username)) {
            return null; // Invalid input
        }
        User u = new User(nextUserId++, username, password);
        usersById.put(u.id, u);
        usersByName.put(username, u);
        return u;
    }

    User login(String username, String password) {
        User u = usersByName.get(username);
        return (u != null && u.password.equals(password)) ? u : null;
    }

    User findUserByName(String username) {
        return usersByName.get(username);
    }

    User findUserById(int id) {
        return usersById.get(id);
    }

    /* 2-3: contacts */
    boolean addContact(User loggedUser, int otherId) {
        if (!usersById.containsKey(otherId)) {
            return false;
        }
        for (Message m : loggedUser.received) {
            if (m.senderId == otherId) {
                return loggedUser.contacts.add(otherId);
            }
        }
        return false;
    }

    boolean removeContact(User loggedUser, int otherId) {
        return loggedUser.contacts.remove(otherId);
    }

    /* 4-5: send / undo */
    // Send Message
    boolean sendMessage(User sender, int toId, String text) {

        User receiver = usersById.get(toId);

        if (sender == null || receiver == null
                || sender.id == receiver.id
                || text == null || text.trim().isEmpty()) {
            return false;
        }

        Message m = new Message(
                nextMsgId++,
                sender.id,
                receiver.id,
                System.currentTimeMillis(),
                text
        );

        // Save message for sender
        sender.sent.add(m);

        // Save message for receiver
        receiver.received.add(m);
        messages.put(m.id, m);

        // Add sender to receiver's contacts
        receiver.contacts.add(sender.id);
        return true;
    }
//last send message

    boolean undoLast(User loggedUser) {
        if (loggedUser.sent.isEmpty()) {
            return false;
        }
        Message m = loggedUser.sent.remove(loggedUser.sent.size() - 1);
        User to = usersById.get(m.receiverId);
        to.received.remove(m);
        to.favorites.remove(m);
        loggedUser.favorites.remove(m);
        messages.remove(m.id);
        return true;
    }

    /* 8-9: view messages */
    List<Message> sentLatestFirst(User loggedUser) {
        List<Message> list = new ArrayList<>(loggedUser.sent);
        Collections.reverse(list);// last element = latest
        return list;
    }

    List<Message> receivedFrom(User loggedUser, int contactId) {
        List<Message> list = new ArrayList<>();
        for (Message m : loggedUser.received) {
            if (m.senderId == contactId) {
                list.add(m);
            }
        }
        return list;
    }

    /* 10-12: favorites */
    boolean addFavorite(User loggedUser, int msgId) {
        for (Message m : loggedUser.received) {
            if (m.id == msgId && !loggedUser.favorites.contains(m)) {
                loggedUser.favorites.addLast(m);
                return true;
            }
        }
        return false;
    }

    boolean removeOldestFavorite(User loggedUser) {
        return loggedUser.favorites.pollFirst() != null; //bring first element and remove it from the deque
    }

//Hanan
// task5-undo the last sent message
//send message 
    static void sendMessage(int id, int senderid, int receiverid, String content) {

        Message message = new Message(id, senderid, receiverid, System.currentTimeMillis(), content);

        sentMessages.push(message); // Push the message onto the stack for undo functionality
        allMessages.add(message);// Add the message to the list of all messages

        User sender = searchContact(senderid);

        if (sender != null) {

            sender.sent.add(message);
        }
        User receiver = searchContact(receiverid);

        if (receiver != null) {
            receiver.received.add(message);

            // Add sender to receiver's contacts
            receiver.contacts.add(senderid);
        }

        System.out.println("Message sent successfully.");
    }

//last send message
    static void undoLast() {// Undo the last sent message
        if (sentMessages.isEmpty()) {
            System.out.println("no messages to undo");
            return;
        }
        Message lastMessage = sentMessages.pop();

        allMessages.remove(lastMessage);

        User sender = searchContact(lastMessage.senderId);

        if (sender != null) {
            sender.sent.remove(lastMessage);
        }
        User receiver = searchContact(lastMessage.receiverId);

        if (receiver != null) {
            receiver.received.remove(lastMessage);
        }

        System.out.println("Message undone successfully");
        System.out.println("deleted: " + lastMessage.text);
    }
//display message //show all messages

    static void displayMessages() {
        if (allMessages.isEmpty()) {
            System.out.println(("no messages avaliable."));
            return;
        }
        System.out.println("remaining messages:");
        for (Message message : allMessages) {
            System.out.println(message);
        }
    }

//task6
//search contact by id
    static User searchContact(int searchid) {
        for (int i = 0; i < contacts.size(); i++) {
            if (contacts.get(i).id == searchid) {
                return contacts.get(i);
            }
        }
        return null;
    }
// Task 6 - Search contact in logged user's contacts

    static User searchMyContact(int loggedUserId, int searchId) {
        User loggedUser = searchContact(loggedUserId);

        if (loggedUser == null) {
            return null;
        }

        if (!loggedUser.contacts.contains(searchId)) {
            return null;
        }

        return searchContact(searchId);
    }
// Task 7 - Count messages between two users

    static int countBetween(int loggedUserId, int otherId) {

        int count = 0;

        for (Message message : allMessages) {

            if ((message.senderId == loggedUserId && message.receiverId == otherId)
                    || (message.senderId == otherId && message.receiverId == loggedUserId)) {

                count++;
            }
        }

        return count;
    }

    int countBetween(User loggedUser, int otherId) {
        int count = 0;
        for (Message message : messages.values()) {
            if ((message.senderId == loggedUser.id && message.receiverId == otherId)
                    || (message.senderId == otherId && message.receiverId == loggedUser.id)) {
                count++;
            }
        }
        return count;
    }

    List<Integer> contactsSortedByMessages(User loggedUser) {
        List<Integer> sorted = new ArrayList<>(loggedUser.contacts);
        sorted.sort((a, b) -> Integer.compare(countBetween(loggedUser, b), countBetween(loggedUser, a)));
        return sorted;
    }
//task7 - sort contacts by number of messages
// Task 7 - Sort logged user's contacts by messages

    static void sortMyContactsByMessages(int loggedUserId) {

        User loggedUser = searchContact(loggedUserId);

        if (loggedUser == null) {
            System.out.println("User not found.");
            return;
        }

        List<Integer> contactsSortedByMessages = new ArrayList<>(loggedUser.contacts);
        contactsSortedByMessages.sort((a, b)
                -> Integer.compare(countBetween(loggedUser.id, b), countBetween(loggedUser.id, a)));

        System.out.println("\nMy contacts sorted by number of messages:");

        for (int contactId : contactsSortedByMessages) {
            User contact = searchContact(contactId);
            if (contact != null) {
                int total = countBetween(loggedUser.id, contact.id);
                System.out.println(contact.username + " : " + total + " messages");
            }
        }
    }

// Task 8 - View all sent messages from latest to oldest
    /*static void displaySentMessages(int userId) {

        User user = searchContact(userId);

        if (user == null) {
            System.out.println("User not found.");
            return;
        }

        if (user.sent.isEmpty()) {
            System.out.println("No sent messages available.");
            return;
        }

        System.out.println("\nSent messages (Latest to Oldest):");

        for (int i = user.sent.size() - 1; i >= 0; i--) {

            System.out.println(user.sent.get(i));
        }
    }*/
    void load() {
        try (BufferedReader br = new BufferedReader(new FileReader(USERS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|", -1);           // id|username|password|c1,c2,...
                User u = new User(Integer.parseInt(p[0]), p[1], p[2]);
                if (!p[3].isEmpty()) {
                    for (String c : p[3].split(",")) {
                        u.contacts.add(Integer.parseInt(c));
                    }
                }
                usersById.put(u.id, u);
                usersByName.put(u.username, u);
                nextUserId = Math.max(nextUserId, u.id + 1);
            }
        } catch (IOException e) {
            /* first run: no file yet */ }

        try (BufferedReader br = new BufferedReader(new FileReader(MSGS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String record = line.replace("\uFEFF", "").trim();
                if (record.equals("v2") || record.startsWith("v2|")) {
                    continue;
                }
                String[] p = record.split("\\|", 5);          // id|from|to|time|text
                Message m = new Message(Integer.parseInt(p[0]), Integer.parseInt(p[1]),
                        Integer.parseInt(p[2]), Long.parseLong(p[3]), p[4]);
                messages.put(m.id, m);
                usersById.get(m.senderId).sent.add(m);
                usersById.get(m.receiverId).received.add(m);
                nextMsgId = Math.max(nextMsgId, m.id + 1);
            }
        } catch (IOException e) {
        }

        try (BufferedReader br = new BufferedReader(new FileReader(FAVS_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] p = line.split("\\|");               // userId|msgId (oldest first)
                int userId = Integer.parseInt(p[0]);
                int messageId = Integer.parseInt(p[1]);
                User user = usersById.get(userId);
                Message message = messages.get(messageId);
                if (user == null || message == null) {
                    System.err.println("Skipping stale favorite reference (user " + userId
                            + ", message " + messageId + ").");
                    continue;
                }
                user.favorites.addLast(message);
            }
        } catch (IOException e) {
        }
    }

    void save() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(USERS_FILE))) {
            for (User u : usersById.values()) {
                StringJoiner sj = new StringJoiner(",");
                for (int c : u.contacts) {
                    sj.add(String.valueOf(c));
                }
                pw.println(u.id + "|" + u.username + "|" + u.password + "|" + sj);
            }
        } catch (IOException e) {
            System.out.println("Error saving users.");
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(MSGS_FILE))) {
            for (Message m : messages.values()) {
                pw.println(m.id + "|" + m.senderId + "|" + m.receiverId + "|" + m.time + "|" + m.text);
            }
        } catch (IOException e) {
            System.out.println("Error saving messages.");
        }

        try (PrintWriter pw = new PrintWriter(new FileWriter(FAVS_FILE))) {
            for (User u : usersById.values()) {
                for (Message m : u.favorites) {
                    pw.println(u.id + "|" + m.id);
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving favorites.");
        }
    }

    static void printMsg(Message m, boolean showReceiver) {
        // Anonymous: the receiver only ever sees the sender's ID
        String who = showReceiver ? "To ID " + m.receiverId : "From ID " + m.senderId;
        System.out.println("[#" + m.id + "] " + who + ": " + m.text);
    }

    public static void main(String[] args) {
<<<<<<< HEAD
        SwingUtilities.invokeLater(() -> {
            SarahaProjectDS app = new SarahaProjectDS();
            app.load();
            new SarahaGUI(app).showLogin();
        });
=======
















        

        SarahaProjectDS app = new SarahaProjectDS();
        app.load();
        Scanner in = new Scanner(System.in);
        User loggedUser = null;

        while (loggedUser == null) {
            System.out.println("\n1) Register  2) Login  0) Exit");
            String c = in.nextLine().trim();
            if (c.equals("0")) {
                app.save();
                return;
            }
            if (!c.equals("1") && !c.equals("2")) {
                continue;
            }
            System.out.print("Username: ");
            String name = in.nextLine().trim();
            System.out.print("Password: ");
            String pass = in.nextLine().trim();
            loggedUser = c.equals("1") ? app.register(name, pass) : app.login(name, pass);
            if (loggedUser == null) {
                System.out.println("Failed (name taken or wrong credentials).");
            } else {
                System.out.println("Welcome! Your ID is " + loggedUser.id);
            }
        }

        boolean running = true;
        while (running) {
            System.out.println("\n--- Menu (ID " + loggedUser.id + ") ---");
            System.out.println("1) Send message        2) Undo last sent");
            System.out.println("3) Add contact         4) Remove contact");
            System.out.println("5) Search contact      6) Contacts by #messages");
            System.out.println("7) Sent (latest first) 8) Received from contact");
            System.out.println("9) Add favorite       10) Remove oldest favorite");
            System.out.println("11) View favorites     0) Save & exit");
            String c = in.nextLine().trim();
            try {
                switch (c) {
                    case "1": {
                        System.out.print("To ID: ");
                        int to = Integer.parseInt(in.nextLine().trim());
                        System.out.print("Message: ");
                        System.out.println(app.sendMessage(loggedUser, to, in.nextLine()) ? "Sent." : "User not found.");
                        break;
                    }
                    case "2":
                        System.out.println(app.undoLast(loggedUser) ? "Last message undone." : "Nothing to undo.");
                        break;
                    case "3": {
                        System.out.print("User ID: ");
                        boolean ok = app.addContact(loggedUser, Integer.parseInt(in.nextLine().trim()));
                        System.out.println(ok ? "Contact added." : "Not allowed (they must message you first).");
                        break;
                    }
                    case "4": {
                        System.out.print("Contact ID: ");
                        boolean ok = app.removeContact(loggedUser, Integer.parseInt(in.nextLine().trim()));
                        System.out.println(ok ? "Removed (messages kept)." : "NOT FOUND");
                        break;
                    }
                    case "5": {
                        System.out.print("Contact ID: ");
                        boolean ok = SarahaProjectDS.searchContact(Integer.parseInt(in.nextLine().trim())) != null;
                        System.out.println(ok ? "Found." : "NOT FOUND");
                        break;
                    }
                    case "6":
                        for (int id : app.contactsSortedByMessages(loggedUser)) {
                            System.out.println("ID " + id + " - " + app.countBetween(loggedUser, id) + " messages");
                        }
                        break;
                    case "7":
                        for (Message m : app.sentLatestFirst(loggedUser)) {
                            printMsg(m, true);
                        }
                        break;
                    case "8": {
                        System.out.print("Contact ID: ");
                        for (Message m : app.receivedFrom(loggedUser, Integer.parseInt(in.nextLine().trim()))) {
                            printMsg(m, false);
                        }
                        break;
                    }
                    case "9": {
                        System.out.print("Message #: ");
                        boolean ok = app.addFavorite(loggedUser, Integer.parseInt(in.nextLine().trim()));
                        System.out.println(ok ? "Added to favorites." : "Invalid message or already a favorite.");
                        break;
                    }
                    case "10":
                        System.out.println(app.removeOldestFavorite(loggedUser) ? "Oldest favorite removed." : "No favorites.");
                        break;
                    case "11":
                        for (Message m : loggedUser.favorites) {
                            printMsg(m, false);
                        }
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a number.");
            }
        }
        app.save();
        System.out.println("Saved. Bye!");
>>>>>>> c5eac2f215a66278528b88163898671b6711c9f9
        /*// Add contacts first
        contacts.add(new User(101, "hanan", "1234"));
        contacts.add(new User(102, "mona", "6789"));
        contacts.add(new User(103, "hana", "4780"));
        contacts.add(new User(104, "nada", "1234"));
        // Task 5 - Send messages
        sendMessage(1, 101, 102, "hello nada");

        sendMessage(2, 101, 103, "hello mona");

        sendMessage(3, 101, 104, "good night");

        // Display messages before undo
        System.out.println("\nbefore undo:");

        displayMessages();

        // Undo last sent message
        System.out.println("\nundo operation:");

        undoLastMessage();

        // Display messages after undo
        System.out.println("\nafter undo:");

        displayMessages();

        // Task 7 - Sort my contacts
        sortMyContactsByMessages(102);

// Task 6 - Search Contact
        int searchLoggedUserId = 102;
        int searchId = 101;

        User result = searchMyContact(searchLoggedUserId, searchId);

        if (result != null) {

            System.out.println("\nContact found:");

            System.out.println("ID: " + result.id);
            System.out.println("Username: " + result.username);

        } else {

            System.out.println("\nContact NOT FOUND");
        }
        // Task 8 - Display sent messages

        System.out.println("\nTask 8:");*/
    }
}