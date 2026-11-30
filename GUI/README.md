# Modified Saraha – GUI

## About the Project
Modified Saraha is an anonymous messaging website that allows users to send and receive messages while keeping the sender's identity private.

This project is a graphical user interface (GUI) developed as part of a Data Structures university project.

## Technologies Used
- HTML5
- CSS3
- JavaScript
- Local Storage

## Features

### User Authentication
- User Registration
- User Login
- User Logout

### Messaging System
- Send Messages
- View Received Messages
- View Sent Messages
- Undo Last Sent Message
- Mark Messages as Read
- Delete Messages

### Contacts Management
- View Contacts
- Search Contacts by ID
- Remove Contacts
- Automatically Add Message Senders to Contacts
- Sort Contacts by Number of Messages

### Favorites
- Add Messages to Favorites
- View Favorite Messages
- Remove the Oldest Favorite Message

### Additional Features
- Dashboard with Statistics
- Global Search
- Notifications
- Settings Page
- Help Page
- Saro Assistant

## Project Structure

```text
GUI/
│
├── index.html
├── style.css
├── script.js
└── README.md
```

## How to Run
1. Download or clone the project.
2. Open the GUI folder.
3. Open `index.html` in your web browser.
4. Register or log in to start using the website.

## Data Storage
The current GUI prototype uses browser Local Storage to save demo users, messages, and contacts.

The Java backend integration and file-based data persistence will be handled as part of the complete project.

## Project Status
GUI development is completed for the main required features. Backend integration with Java is the next stage.