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
    Message message = new Message(id ,senderid,receiverid,System.currentTimeMillis(),content);
    sentMessages.push(message);
    allMessages.add(message);
    System.out.println("massage sent successfully.");
}

//last send message
static void undoLastMessage(){
    if(sentMessages.isEmpty()){
        System.out.println("no messages to undo");
        return;
    }
    Message lastMessage = sentMessages.pop();
    allMessages.remove(lastMessage);
    System.out.println("Message undone successfully");
    System.out.println("deleted:" + lastMessage);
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
public static void main(String[] args) {
        System.out.println("\n1) Register  2) Login  0) Exit");

      //task 5
    sendMessage(1,101,102,"hello nada");

    sendMessage(2,101,103,"hello mona");

    sendMessage(3,101,104,"good night");

    System.out.println("\nbefore undo:");

    displayMessages();

    System.out.println("\n undo operation:");

    undoLastMessage();

    System.out.println("\nafter undo:");

    displayMessages();

    //add contacts
    contacts.add(new User(101,"hanan","1234"));
    contacts.add(new User(102,"mona","6789"));
    contacts.add(new User(103,"hana","4780"));

     //search contact
    int searchid = 102;

    User result = searchcontact(searchid);

    if(result != null){
        System.out.println("contact found:");
        System.out.println(result);
    }
    else {
        System.out.println("contact not found");
    }
}
}