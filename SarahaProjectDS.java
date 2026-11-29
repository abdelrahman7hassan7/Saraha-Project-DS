//base-----------------------------------------------------------------------------------------------------------------------------------------------------------

import java.util.*;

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
    return "Message ID: " + id +
           ", Sender: " + senderId +
           ", Receiver: " + receiverId +
           ", Text: " + text;
}
}

class User {

    final int id;
    final String username, password;
    final Set<Integer> contacts = new LinkedHashSet<>();   // contact IDs
    final List<Message> sent = new ArrayList<>();          // last element = latest (acts as undo stack)
    final List<Message> received = new ArrayList<>();

    User(int id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }
}
public class SarahaProjectDS{
//Hanan
// task5-undo the last sent message
//using stack (lifo)
 static Stack<Message> sentMessages =new Stack<>();
    static ArrayList<Message>
    allMessages = new ArrayList<>();
 static ArrayList<User> contacts = new ArrayList<>();  
 
//send message 
static void sendMessage(int id,int senderid,int receiverid,String content){

    Message message = new Message(id,senderid,receiverid,System.currentTimeMillis(),content);

    sentMessages.push(message);
    allMessages.add(message);

    User sender = searchcontact(senderid);

    if(sender != null){
        sender.sent.add(message);
    }
    User receiver = searchcontact(receiverid);

if(receiver != null){
    receiver.received.add(message);

    // Add sender to receiver's contacts
    receiver.contacts.add(senderid);
}

    System.out.println("Message sent successfully.");
}

//last send message

static void undoLastMessage(){
    if(sentMessages.isEmpty()){
        System.out.println("no messages to undo");
        return;
    }
    Message lastMessage = sentMessages.pop();

allMessages.remove(lastMessage);

User sender = searchcontact(lastMessage.senderId);

if(sender != null){
    sender.sent.remove(lastMessage);
}
User receiver = searchcontact(lastMessage.receiverId);

if(receiver != null){
    receiver.received.remove(lastMessage);
}

System.out.println("Message undone successfully");
System.out.println("deleted: " + lastMessage.text);
}
//display message
static void displayMessages(){
    if (allMessages.isEmpty()){
        System.out.println(("no messages avaliable."));
        return;
    }
    System.out.println("remaining messages:");
    for(Message message : allMessages){
        System.out.println(message);
    }
}

//task6
//search contact by id
static User searchcontact(int searchid){
    for(int i=0; i<contacts.size();i++){
        if(contacts.get(i).id == searchid){
            return contacts.get(i);
        }
    }
    return null;
}
// Task 6 - Search contact in logged user's contacts

static User searchMyContact(int loggedUserId, int searchId){

    User loggedUser = searchcontact(loggedUserId);

    if(loggedUser == null){
        return null;
    }

    if(!loggedUser.contacts.contains(searchId)){
        return null;
    }

    return searchcontact(searchId);
}
// Task 7 - Count messages between two users
static int countMessagesBetween(int user1, int user2) {

    int count = 0;

    for (Message message : allMessages) {

        if ((message.senderId == user1 && message.receiverId == user2) ||
            (message.senderId == user2 && message.receiverId == user1)) {

            count++;
        }
    }

    return count;
}
//task7 - sort contacts by number of messages
// Task 7 - Sort logged user's contacts by messages
static void sortMyContactsByMessages(int loggedUserId) {

    User loggedUser = searchcontact(loggedUserId);

    if (loggedUser == null) {
        System.out.println("User not found.");
        return;
    }

    ArrayList<User> myContacts = new ArrayList<>();

    for (int contactId : loggedUser.contacts) {

        User contact = searchcontact(contactId);

        if (contact != null) {
            myContacts.add(contact);
        }
    }

    myContacts.sort((u1, u2) ->
        Integer.compare(
            countMessagesBetween(loggedUserId, u2.id),
            countMessagesBetween(loggedUserId, u1.id)
        )
    );

    System.out.println("\nMy contacts sorted by number of messages:");

    for (User contact : myContacts) {

        int total = countMessagesBetween(loggedUserId, contact.id);

        System.out.println(contact.username + " : " + total + " messages");
    }
}

// Task 8 - View all sent messages from latest to oldest

static void displaySentMessages(int userId) {

    User user = searchcontact(userId);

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
}


public static void main(String[] args) {

    System.out.println("\n1) Register  2) Login  0) Exit");

    // Add contacts first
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

int loggedUserId = 102;
int searchId = 101;

User result = searchMyContact(loggedUserId, searchId);

if(result != null){

    System.out.println("\nContact found:");

    System.out.println("ID: " + result.id);
    System.out.println("Username: " + result.username);

} else {

    System.out.println("\nContact NOT FOUND");
}
    // Task 8 - Display sent messages

System.out.println("\nTask 8:");

displaySentMessages(101);

}
}


