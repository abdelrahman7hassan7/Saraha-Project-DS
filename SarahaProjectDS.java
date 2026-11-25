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

public class SarahaProjectDS {

    public static void main(String[] args) {
        System.out.println("\n1) Register  2) Login  0) Exit");
    }
}

//Malak----------------------------------------------------------------------------------------------------------------------------------------------------------
// 1. register/login
// 2. add another user in his contacts ONLY if this user sends him a message.
// 3. remove a contact and you still can see messages between you.
// 4. send a message to another user.
//Abdelrahman----------------------------------------------------------------------------------------------------------------------------------------------------
// 9. view all the received messages from specific contact. 
// 10. put a message in favorites. 
// 11. remove the oldest message from favorites. 
// 12. view all favorite messages . 
//Hanan----------------------------------------------------------------------------------------------------------------------------------------------------------
//5. undo the last sent message.
//6. search about contact in my contacts (report NOT FOUND  if he doesn’t exist).
//7. view all contacts of a specific logged user sorted by number of messages between you. 
//8. view all the sent messages from latest to oldest.
