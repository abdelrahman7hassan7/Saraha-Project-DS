//import java.util.Arrays;

//Abdelrahman


//Malak

/* Message.java */

public class Message {
    private int id;
    private int senderId;
    private int receiverId;
    private String content;

    public Message(int id, int senderId, int receiverId, String content) {
        this.id = id;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
    }

    public int getId() {
        return id;
    }

    public int getSenderId() {
        return senderId;
    }

    public int getReceiverId() {
        return receiverId;
    }

    public String getContent() {
        return content;
    }

    @Override
    public String toString() {
        return "Message: " + content;
    }0o
}

/* user.java */

 import java.util.LinkedList;
public class User {
    private int id;
    private String username;
    private String Password;

    private LinkedList<Integer> contacts;
    private LinkedList<Message> messages;

    public User(int id, String username, String Password) {
        this.id = id;
        this.username = username;
        this.Password = Password;

        contacts = new LinkedList<>();
        messages = new LinkedList<>();
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public boolean checkPassword(String password) {
        return this.Password.equals(password);
    }
    public LinkedList<Integer> getContacts() {
        return contacts;
    }

    public LinkedList<Message> getMessages() {
        return messages;
    }
    public void addcontact(int userId) {
        if (!contacts.contains(userId)) {
            contacts.add(userId);
        }
    }
    public boolean removeContact(int userId) {
        return contacts.remove((Integer.valueOf(userId)));
    }
    public void addMessage(Message message) {
        messages.add(message);
    }
}

/* UserManager.java */

import java.util.LinkedList;

public class UserManager {
    private LinkedList<User> users= new LinkedList<>();
    private int nextId = 1;

    // register
    public User register(String username, String password) {
    

      if (username == null ||
       username.trim().isEmpty()
        || password == null ||
         password.isEmpty()) {
            return null; // Invalid input
        }

  for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username)) {
                return null; // Username already exists
            }
        }

        User newUser = new User(nextId++, username, password);
        users.add(newUser);
        return newUser;
    }

    // login
    public User login(String username, String password) {
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(username) && user.checkPassword(password)) {
                return user; // Successful login
            }
        }
        return null; // Invalid credentials
    }

// get user by id
    public User getUserById(int id) {
        for (User user : users) {
            if (user.getId() == id) {
                return user;
            }
        }
        return null; // User not found
    }
}

/*SarahaSystem.java*/

public class SarahaSystem {

    private UserManager userManager = new UserManager();
    private int nextMessageId = 1;

    public UserManager getUserManager() {
        return userManager;
    }

    // Send Message
    public boolean sendMessage(User sender, int receiverId, String content) {

        User receiver = userManager.findUserById(receiverId);

        if (sender == null || receiver == null
                || sender.getId() == receiver.getId()
                 content == null  content.trim().isEmpty()) {

            return false;
        }

        Message message = new Message(
                nextMessageId++,
                sender.getId(),
                receiver.getId(),
                content
        );

        // Save message for sender
        sender.addMessage(message);

        // Save message for receiver
        receiver.addMessage(message);

        // Add sender to receiver's contacts
        receiver.addContact(sender.getId());

        return true;
    }

    // Remove Contact
    public boolean removeContact(User currentUser, int contactId) {

        if (currentUser == null) {
            return false;
        }

        return currentUser.removeContact(contactId);
    }
}

/*Main.java*/

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);
        SarahaSystem system = new SarahaSystem();

        while (true) {

            System.out.println("\n===== SARAHA =====");
            System.out.println("1. Register");
            System.out.println("2. Login");
            System.out.println("3. Exit");
            System.out.print("Choose: ");

            int choice = Integer.parseInt(input.nextLine());

            if (choice == 1) {

                System.out.print("Enter username: ");
                String username = input.nextLine();

                System.out.print("Enter password: ");
                String password = input.nextLine();

                User user = system.getUserManager()
                        .register(username, password);

                if (user != null) {
                    System.out.println("Registration successful!");
                    System.out.println("Your ID is: " + user.getId());
                } else {
                    System.out.println("Registration failed!");
                }

            } else if (choice == 2) {

                System.out.print("Enter username: ");
                String username = input.nextLine();

                System.out.print("Enter password: ");
                String password = input.nextLine();

                User currentUser = system.getUserManager()
                        .login(username, password);

                if (currentUser == null) {
                    System.out.println("Invalid username or password!");
                    continue;
                }

                System.out.println("Welcome " + currentUser.getUsername());

                boolean loggedIn = true;

                while (loggedIn) {

                    System.out.println("\n1. Send Message");
                    System.out.println("2. Remove Contact");
                    System.out.println("3. Logout");
                    System.out.print("Choose: ");

                    int option = Integer.parseInt(input.nextLine());

                    if (option == 1) {

                        System.out.print("Enter receiver ID: ");
                        int receiverId = Integer.parseInt(input.nextLine());

                        System.out.print("Enter message: ");
                        String content = input.nextLine();

                        boolean sent = system.sendMessage(
                                currentUser, receiverId, content);

                        if (sent) {
                            System.out.println("Message sent successfully!");
                        } else {
                            System.out.println("Failed to send message!");
                        }

                    } else if (option == 2) {

                        System.out.print("Enter contact ID: ");
                        int contactId = Integer.parseInt(input.nextLine());

                        boolean removed = system.removeContact(
                                currentUser, contactId);

                        if (removed) {
                            System.out.println("Contact removed!");
                        } else {
                            System.out.println("Contact not found!");
                        }

                    } else if (option == 3) {

                        loggedIn = false;
                        System.out.println("Logged out!");

                    } else {
                        System.out.println("Invalid choice!");
                    }
                }

            } else if (choice == 3) {

                System.out.println("Goodbye!");
                break;

            } else {
                System.out.println("Invalid choice!");
            }
        }

        input.close();
    }
} 



//Hanan
// task5-undo the last sent message
//using stack (lifo)
import java.util.Stack;
public class ProjectDS{
    static Stack<Message> sentMessages =new Stack<>();

    static class Message{
        int id;
        int senderid;
        int receiverid;
        String content;

        Message(int id,int senderid,int receiverid,String content){

            this.id = id;
            this.senderid = senderid;
            this.receiverid =receiverid;
            this.content = content;

        }
        public String toString(){
            return "Message: " + content;
    }
}

//send message 
static void sendMessage(int id,int senderid,int receiverid,String content){
    Message message = new Message(id ,senderid,receiverid,content);
    sentMessages.push(message);
    System.out.println("message sent: " +content);
}
//last send message
static void undoLastMessage(){
    if(sentMessages.isEmpty()){
        System.out.println("no messages to undo");
        return;
    }
    Message lastMessage = sentMessages.pop();
    System.out.println("Message undone:"+lastMessage.content);
}
//main methodهجرب 
public static void main(String[]args){

    sendMessage(1,101,102,"hello nada");

    sendMessage(2,101,103,"hello mona");

    sendMessage(3,101,104,"good night");

    System.out.println("undo operation:");

    undoLastMessage();

    System.out.println("remianding messages:");

    for (Message message: sentMessages){

        System.out.println(message);
    }

}
}