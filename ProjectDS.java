//import java.util.Arrays;

//Abdelrahman


//Malak


//Hanan
// task5-undo the last sent message
//using stack (lifo)
import java.util.Stack;
import java.util.ArrayList;

public class ProjectDS{
    static Stack<Message> sentMessages =new Stack<>();
    static ArrayList<Message>
    allMessages = new ArrayList<>();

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
            return "Message id: " +id + " | sender: " +senderid + " |receiver: " + receiverid + " |content: " + content ;
    }
}

//send message 
static void sendMessage(int id,int senderid,int receiverid,String content){
    Message message = new Message(id ,senderid,receiverid,content);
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
//main methodهجرب 
public static void main(String[]args){

    sendMessage(1,101,102,"hello nada");

    sendMessage(2,101,103,"hello mona");

    sendMessage(3,101,104,"good night");

    System.out.println("\nbefore undo:");

    displayMessages();

    System.out.println("\n undo operation:");

    undoLastMessage();

    System.out.println("\nafter undo:");

    displayMessages();
}
}