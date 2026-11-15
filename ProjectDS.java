//import java.util.Arrays;

//Abdelrahman


//Malak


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