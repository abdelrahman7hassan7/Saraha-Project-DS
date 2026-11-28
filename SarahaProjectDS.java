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
//task7 - sort contacts by number of messages
static void sortcontactsbymessages(){
      Collections.sort (contacts,new Comparator<User>(){
        @Override 
        public int compare(User u1,User u2){
           int count1 = u1.sent.size() + u1.received.size();
           int count2 = u2.sent.size() + u2.received.size();
           return Integer.compare(count2,count1);
        }
    });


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


    // Task 7 - Sort contacts by number of messages
    sortcontactsbymessages();

    System.out.println("\nContacts sorted by number of messages:");

    for (User user : contacts) {

        int totalMessages = user.sent.size() + user.received.size();

        System.out.println(user.username + " : " + totalMessages + " messages");
    }


    // Task 6 - Search contact by ID
    int searchid = 102;

    User result = searchcontact(searchid);

    if (result != null) {

        System.out.println("\ncontact found:");

        System.out.println("ID: " + result.id);

        System.out.println("Username: " + result.username);

    } else {

        System.out.println("contact not found");
    }

}
}



