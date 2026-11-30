
// DEMO DATA
// USERS DATA AND LOCAL STORAGE

let users = JSON.parse(localStorage.getItem("sarahaUsers")) || [
    {
        id: 101,
        username: "Hanan",
        password: "123456"
    }
];

let currentUser = {
    id: 101,
    username: "Hanan"
};

let nextUserId = Math.max(...users.map(user => user.id)) + 1;


// SAVE USERS

function saveUsers() {
    localStorage.setItem("sarahaUsers", JSON.stringify(users));
}

// Save initial users if this is the first visit
saveUsers();
// MESSAGES DATA AND LOCAL STORAGE

let messages = JSON.parse(localStorage.getItem("sarahaMessages")) || [
    {
        id: 1,
        senderId: 102,
        receiverId: 101,
        senderName: "Mona",
        receiverName: "Hanan",
        text: "You are an amazing person!",
        date: "2026-11-30T10:00:00",
        isRead: false,
        isFavorite: false
    },
    {
        id: 2,
        senderId: 104,
        receiverId: 101,
        senderName: "Nada",
        receiverName: "Hanan",
        text: "Keep going, you can do it!",
        date: "2026-11-30T08:00:00",
        isRead: false,
        isFavorite: false
    },
    {
        id: 3,
        senderId: 103,
        receiverId: 101,
        senderName: "Hana",
        receiverName: "Hanan",
        text: "I really like your personality.",
        date: "2026-11-29T15:00:00",
        isRead: true,
        isFavorite: false
    }
];

// Convert saved dates back to Date objects
messages.forEach(message => {
    message.date = new Date(message.date);
});

// SAVE MESSAGES

function saveMessages() {
    localStorage.setItem("sarahaMessages", JSON.stringify(messages));
}

saveMessages();

// CONTACTS DATA AND LOCAL STORAGE

let contacts = JSON.parse(
    localStorage.getItem("sarahaContacts_" + currentUser.id)
) || (
    currentUser.id === 101
        ? [
            { id: 102, username: "Mona" },
            { id: 104, username: "Nada" }
        ]
        : []
);

// SAVE CONTACTS

function saveContacts() {
    localStorage.setItem(
        "sarahaContacts_" + currentUser.id,
        JSON.stringify(contacts)
    );
}

saveContacts();
// SAVE CONTACTS

function saveContacts() {
    localStorage.setItem("sarahaContacts", JSON.stringify(contacts));
}

saveContacts();

// Automatically add anyone who sent us a message
messages.forEach(message => {
    if (message.receiverId === currentUser.id) {

        const senderExists = contacts.some(contact =>
            contact.id === message.senderId
        );

        if (!senderExists) {
            contacts.push({
                id: message.senderId,
                username: message.senderName || "User " + message.senderId
            });
        }
    }
});

let nextMessageId = Math.max(0, ...messages.map(message => message.id)) + 1;

// Stack for Undo Last Sent Message
let sentMessageStack = [];

// MESSAGE HELPER FUNCTIONS

// Get received messages
function getReceivedMessages() {
    return messages.filter(message =>
        message.receiverId === currentUser.id
    );
}

// Get sent messages
function getSentMessages() {
    return messages.filter(message =>
        message.senderId === currentUser.id
    );
}

// Get favorite messages
function getFavoriteMessages() {
    return messages.filter(message =>
        message.isFavorite &&
        (
            message.senderId === currentUser.id ||
            message.receiverId === currentUser.id
        )
    );
}

// Get messages between two users
function getConversation(userId) {
    return messages.filter(message =>
        (
            message.senderId === currentUser.id &&
            message.receiverId === userId
        ) ||
        (
            message.senderId === userId &&
            message.receiverId === currentUser.id
        )
    );
}
// MESSAGE HELPER FUNCTIONS

// Get received messages
function getReceivedMessages() {
    return messages.filter(message =>
        message.receiverId === currentUser.id
    );
}

// Get sent messages
function getSentMessages() {
    return messages.filter(message =>
        message.senderId === currentUser.id
    );
}

// Get favorite messages
function getFavoriteMessages() {
    return messages.filter(message =>
        message.isFavorite &&
        (
            message.senderId === currentUser.id ||
            message.receiverId === currentUser.id
        )
    );
}

// Get messages between two users
function getConversation(userId) {
    return messages.filter(message =>
        (
            message.senderId === currentUser.id &&
            message.receiverId === userId
        ) ||
        (
            message.senderId === userId &&
            message.receiverId === currentUser.id
        )
    );
}
// RENDER INBOX

function renderInbox() {

    const inboxList = document.getElementById("inboxList");

    inboxList.innerHTML = "";

    const receivedMessages = getReceivedMessages();

    receivedMessages.sort((a, b) => b.date - a.date);

    receivedMessages.forEach(message => {

        const item = document.createElement("article");

        item.className = "inbox-message";
        item.dataset.status = message.isRead ? "read" : "unread";
        item.dataset.favorite = message.isFavorite ? "true" : "false";
        item.dataset.messageId = message.id;

        if (!message.isRead) {
            item.classList.add("unread");
        }

        item.innerHTML = `
            <div class="message-avatar">?</div>

            <div class="inbox-message-info">
                <h3>Anonymous · ID: ${message.senderId}</h3>
                <p></p>
                <span>${message.date.toLocaleString()}</span>
            </div>

            <div class="inbox-actions">
                <button type="button" data-action="favorite">
                    ${message.isFavorite ? "♥" : "♡"}
                </button>

                <button type="button" data-action="read">
                    ✓
                </button>

                <button type="button" data-action="delete">
                    ×
                </button>
            </div>
        `;

        item.querySelector("p").textContent = message.text;

        inboxList.appendChild(item);

    });

    updateUnreadCount();
    updateDashboardStats();
    displayFavoriteMessages();
}
// RENDER SENT MESSAGES

function renderSentMessages() {

    const sentList = document.getElementById("sentList");
    const emptySent = document.getElementById("emptySent");

    if (!sentList || !emptySent) return;

    sentList.innerHTML = "";

    const sentMessages = getSentMessages();

    sentMessages.sort((a, b) => b.date - a.date);

    sentMessages.forEach(message => {

        const item = document.createElement("article");

        item.className = "inbox-message";
        item.dataset.messageId = message.id;

        item.innerHTML = `
            <div class="message-avatar">M</div>

            <div class="inbox-message-info">
                <h3>To: ${message.receiverName || "User " + message.receiverId}</h3>
                <p></p>
                <span>${message.date.toLocaleString()}</span>
            </div>
        `;

        item.querySelector("p").textContent = message.text;

        sentList.appendChild(item);
    });

    emptySent.hidden = sentMessages.length !== 0;
}

// RENDER CONTACTS

function renderContacts() {

    const contactsList = document.getElementById("contactsList");
    const emptyContacts = document.getElementById("emptyContacts");

    if (!contactsList || !emptyContacts) return;

    contactsList.innerHTML = "";

    const sortedContacts = [...contacts].sort((a, b) =>
    getConversation(b.id).length - getConversation(a.id).length
);

sortedContacts.forEach(contact => {

        const item = document.createElement("article");

        item.className = "inbox-message";
        item.dataset.contactId = contact.id;

        item.innerHTML = `
            <div class="message-avatar">
                ${contact.username.charAt(0).toUpperCase()}
            </div>

            <div class="inbox-message-info">
                <h3></h3>
                <p>Contact ID: ${contact.id}</p>
                <span>Connected</span>
            </div>
            <div class="inbox-actions">
            <button type="button" data-action="view-messages">
            View Messages
            </button>

           <button type="button" data-action="remove-contact">
            Remove
           </button>
           </div>
        `;

        item.querySelector("h3").textContent = contact.username;

        contactsList.appendChild(item);
    });

    emptyContacts.hidden = contacts.length !== 0;

    updateDashboardStats();
}
// 1. Navigation


const dashboardPage = document.getElementById("dashboardPage");
const inboxPage = document.getElementById("inboxPage");
const sentPage = document.getElementById("sentPage");
const favoritesPage = document.getElementById("favoritesPage");
const contactsPage = document.getElementById("contactsPage");
const filesPage = document.getElementById("filesPage");
const settingsPage = document.getElementById("settingsPage");
const helpPage = document.getElementById("helpPage");

const navLinks = document.querySelectorAll(".nav-link[data-page]");
// Page Titles and Descriptions
const pageInfo = {
    dashboard: {
        title: "Dashboard",
        subtitle: "Welcome to your personal space"
    },

    inbox: {
        title: "Inbox",
        subtitle: "Manage your received messages"
    },

    sent: {
        title: "Sent Messages",
        subtitle: "View all messages you have sent"
    },

    favorites: {
        title: "Favorites",
        subtitle: "Your saved favorite messages"
    },

    contacts: {
        title: "Contacts",
        subtitle: "Manage your connections"
    },

    files: {
        title: "My Files",
        subtitle: "Manage your shared files"
    },

    settings: {
        title: "Settings",
        subtitle: "Manage your account preferences"
    },

    help: {
        title: "Help Center",
        subtitle: "How can we help you?"
    }
};

const topbarTitle = document.querySelector(".page-heading h2");
const topbarSubtitle = document.querySelector(".page-heading p");

navLinks.forEach(link => {
    link.addEventListener("click", function(event) {
        event.preventDefault();

        const page = this.dataset.page;
        if (page === "inbox") {
    inboxSearch.value = "";
    currentFilter = "all";

    filterButtons.forEach(button => {
        button.classList.toggle(
            "active",
            button.dataset.filter === "all"
        );
    });

    filterMessages();
}
        // Update Topbar
if (pageInfo[page]) {
    topbarTitle.textContent = pageInfo[page].title;
    topbarSubtitle.textContent = pageInfo[page].subtitle;
}

        dashboardPage.hidden = page !== "dashboard";
        inboxPage.hidden = page !== "inbox";
        sentPage.hidden = page !== "sent";
        favoritesPage.hidden = page !== "favorites";
        contactsPage.hidden = page !== "contacts";
        filesPage.hidden = page !== "files";
        settingsPage.hidden = page !== "settings";
        helpPage.hidden = page !== "help";

        navLinks.forEach(item => item.classList.remove("active"));
        this.classList.add("active");
    });
})


// 2. Send Message

const messageForm = document.getElementById("messageForm");

if (messageForm) {
    messageForm.addEventListener("submit", function(event) {
        event.preventDefault();

        const recipient = document.getElementById("recipient").value.trim();
        const message = document.getElementById("messageText").value.trim();

        if (recipient === "" || message === "") {
            alert("Please fill in all fields.");
            return;
        }


       // 2. Save Message in Data
const recipientUser = users.find(user =>
    user.username.toLowerCase() === recipient.toLowerCase()
);

if (!recipientUser) {
    alert("User not found. Please enter a registered username.");
    return;
}

const newMessage = {
    id: nextMessageId++,
    senderId: currentUser.id,
    receiverId: recipientUser.id,
    senderName: currentUser.username,
    receiverName: recipientUser.username,
    text: message,
    date: new Date(),
    isRead: false,
    isFavorite: false,
    favoriteAddedAt: null
};

messages.push(newMessage);
saveMessages();

        // 1. Add to Recent Messages
        const recentItem = document.createElement("div");
        recentItem.className = "message-item";

        recentItem.innerHTML = `
            <div class="message-avatar">${recipient.charAt(0).toUpperCase()}</div>
            <div class="message-info">
                <h4>To: ${recipient}</h4>
                <p></p>
            </div>
            <span class="message-time">Now</span>
        `;

        recentItem.querySelector("p").textContent = message;
        document.getElementById("messageList").prepend(recentItem);

// Save message ID in Stack
sentMessageStack.push(newMessage.id);
     // 4. Update everything
messageForm.reset();

renderInbox();
renderSentMessages();

filterMessages();
updateDashboardStats();

alert("Message sent successfully!");
    });
}



// 3. Inbox Elements
const inboxList = document.getElementById("inboxList");
const inboxSearch = document.getElementById("inboxSearch");
const filterButtons = document.querySelectorAll(".filter-btn");

let currentFilter = "all";



// 4. Update Unread Count

function updateUnreadCount() {
    const unreadMessages = document.querySelectorAll(
        ".inbox-message[data-status='unread']"
    );

    const unreadCount = document.getElementById("unreadCount");

    if (unreadCount) {
        unreadCount.textContent = unreadMessages.length;
    }
}
// Update Dashboard Statistics
function updateDashboardStats() {

    const inboxMessages = document.querySelectorAll(
        "#inboxList .inbox-message"
    );

    const sentMessages = document.querySelectorAll(
        "#sentList .inbox-message"
    );

    const favoriteMessages = document.querySelectorAll(
        "#inboxList .inbox-message[data-favorite='true']"
    );

    const contacts = document.querySelectorAll(
        "#contactsList .inbox-message"
    );

    // Total Messages
    document.getElementById("messageCount").textContent =
        inboxMessages.length + sentMessages.length;

    // Favorites Count
    document.getElementById("favoritesCount").textContent =
        favoriteMessages.length;

    // Contacts Count
    document.getElementById("contactsCount").textContent =
        contacts.length;

    // Unread Messages
    document.getElementById("unreadCount").textContent =
        document.querySelectorAll(
            "#inboxList .inbox-message[data-status='unread']"
        ).length;
}



// 5. Search and Filter Messages


function filterMessages() {
    const searchText = inboxSearch.value.toLowerCase();

    const messages = inboxList.querySelectorAll(".inbox-message");

    messages.forEach(message => {
        const messageText = message.textContent.toLowerCase();

        const matchesSearch = messageText.includes(searchText);

        let matchesFilter = true;

        if (currentFilter === "unread") {
            matchesFilter = message.dataset.status === "unread";
        } 
        else if (currentFilter === "read") {
            matchesFilter = message.dataset.status === "read";
        } 
        else if (currentFilter === "favorites") {
            matchesFilter = message.dataset.favorite === "true";
        }

        message.hidden = !(matchesSearch && matchesFilter);
    });

    const visibleMessages = [...messages].filter(message => !message.hidden);

    const emptyInbox = document.getElementById("emptyInbox");

    if (emptyInbox) {
        emptyInbox.hidden = visibleMessages.length !== 0;
    }
}

if (inboxSearch) {
    inboxSearch.addEventListener("input", filterMessages);
}

filterButtons.forEach(button => {
    button.addEventListener("click", function() {
        currentFilter = this.dataset.filter;

        filterButtons.forEach(item => item.classList.remove("active"));
        this.classList.add("active");

        filterMessages();
    });
});


// 6. Inbox Actions
// Favorite - Read - Delete
// Display Favorite Messages
function displayFavoriteMessages() {

    const favoritesList = document.getElementById("favoritesList");
    const emptyFavorites = document.getElementById("emptyFavorites");

    if (!favoritesList || !emptyFavorites) return;

    favoritesList.innerHTML = "";

    const favoriteMessages = getFavoriteMessages();

    favoriteMessages.sort((a, b) => b.date - a.date);

    favoriteMessages.forEach(message => {

        const item = document.createElement("article");

        item.className = "inbox-message";
        item.dataset.messageId = message.id;
        item.dataset.favorite = "true";

        item.innerHTML = `
            <div class="message-avatar">?</div>

            <div class="inbox-message-info">
                <h3>Anonymous · ID: ${message.senderId}</h3>
                <p></p>
                <span>${message.date.toLocaleString()}</span>
            </div>

            <div class="inbox-actions">
                <button type="button" data-action="remove-favorite">
                    ♥
                </button>
            </div>
        `;

        item.querySelector("p").textContent = message.text;

        favoritesList.appendChild(item);
    });

    emptyFavorites.hidden = favoriteMessages.length !== 0;
}
if (inboxList) {
    inboxList.addEventListener("click", function(event) {

        const button = event.target.closest("button");
        if (!button) return;

        const action = button.dataset.action;
        const item = button.closest(".inbox-message");

        if (!item) return;

        const messageId = Number(item.dataset.messageId);

        const message = messages.find(m => m.id === messageId);

        if (!message) return;

      if (action === "favorite") {

    message.isFavorite = !message.isFavorite;

    if (message.isFavorite) {
        message.favoriteAddedAt = new Date();
    } else {
        message.favoriteAddedAt = null;
    }

}

        // Remove from Favorites
        else if (action === "remove-favorite") {
         message.isFavorite = false;
}

        // Read / Unread
        else if (action === "read") {
            message.isRead = !message.isRead;
        }

        // Delete
        else if (action === "delete") {
            messages = messages.filter(m => m.id !== messageId);
        }

        renderInbox();
        filterMessages();
    });
}

       // Favorites Actions
const favoritesList = document.getElementById("favoritesList");

if (favoritesList) {
    favoritesList.addEventListener("click", function(event) {

        const button = event.target.closest("button");

        if (!button) return;

        if (button.dataset.action === "remove-favorite") {

            const item = button.closest(".inbox-message");

            const messageId = Number(item.dataset.messageId);

            const message = messages.find(m => m.id === messageId);

            if (!message) return;

            message.isFavorite = false;
            
            saveMessages();

            displayFavoriteMessages();
            renderInbox();
            filterMessages();
        }
    });
}
// Remove Oldest Favorite
const removeOldestButton = document.getElementById("removeOldestFavorite");

if (removeOldestButton) {
    removeOldestButton.addEventListener("click", function() {

        const favoriteMessages = getFavoriteMessages();

        if (favoriteMessages.length === 0) {
            alert("There are no favorite messages.");
            return;
        }

        favoriteMessages.sort((a, b) =>
            a.favoriteAddedAt - b.favoriteAddedAt
        );

        const oldestMessage = favoriteMessages[0];

        oldestMessage.isFavorite = false;
        oldestMessage.favoriteAddedAt = null;
        saveMessages();

        displayFavoriteMessages();
        renderInbox();
        filterMessages();

        alert("Oldest favorite message removed successfully!");
    });
}
// UNDO LAST SENT MESSAGE

const undoSentButton = document.getElementById("undoSentButton");

if (undoSentButton) {

    undoSentButton.addEventListener("click", function() {

        if (sentMessageStack.length === 0) {
            alert("There are no sent messages to undo.");
            return;
        }

        // Remove the last sent message from Stack
        const lastMessageId = sentMessageStack.pop();

        // Remove the message from Data
        messages = messages.filter(message =>
            message.id !== lastMessageId
        );
        saveMessages();
        // Update pages
        renderSentMessages();
        renderInbox();
        filterMessages();

        alert("Last sent message undone successfully!");
    });
}

// SEARCH CONTACT BY ID

const contactSearch = document.getElementById("contactSearch");
const searchContactButton = document.getElementById("searchContactButton");
const contactSearchResult = document.getElementById("contactSearchResult");

if (searchContactButton) {

    searchContactButton.addEventListener("click", function() {

        const searchId = Number(contactSearch.value);

        if (!contactSearch.value.trim()) {
            contactSearchResult.textContent = "Please enter a Contact ID.";
            return;
        }

        const foundContact = contacts.find(contact =>
            contact.id === searchId
        );

        if (foundContact) {
            contactSearchResult.textContent =
                "Contact Found: " + foundContact.username +
                " (ID: " + foundContact.id + ")";
        } else {
            contactSearchResult.textContent = "NOT FOUND";
        }

    });
}



// REMOVE CONTACT

const contactsList = document.getElementById("contactsList");

if (contactsList) {

    contactsList.addEventListener("click", function(event) {

        const button = event.target.closest("button");

        if (!button) return;

        const item = button.closest(".inbox-message");

        if (!item) return;

        const contactId = Number(item.dataset.contactId);

        // VIEW MESSAGES
        if (button.dataset.action === "view-messages") {

            const conversation = getConversation(contactId);

            const receivedMessages = conversation.filter(message =>
                message.senderId === contactId &&
                message.receiverId === currentUser.id
            );

            if (receivedMessages.length === 0) {
                alert("No received messages from this contact.");
                return;
            }

            const messageText = receivedMessages
                .sort((a, b) => b.date - a.date)
                .map(message =>
                    "ID: " + message.id +
                    "\n" + message.text +
                    "\n" + message.date.toLocaleString()
                )
                .join("\n\n");

            alert("Messages from " + item.querySelector("h3").textContent +
                ":\n\n" + messageText);

            return;
        }

        // REMOVE CONTACT
        if (button.dataset.action === "remove-contact") {

            contacts = contacts.filter(contact =>
                contact.id !== contactId
            );
            saveContacts();

            renderContacts();

            contactSearchResult.textContent = "";

            alert("Contact removed successfully!");
        }

    });
}
// 7. Initial Setup
renderInbox();
saveMessages();
filterMessages();
updateDashboardStats();
renderSentMessages();
renderContacts();
// 8. View All Messages

const viewAllButton = document.querySelector(".view-all");

if (viewAllButton) {
    viewAllButton.addEventListener("click", function(event) {
        event.preventDefault();

        document.querySelector('[data-page="inbox"]').click();
    });
}
// 9. Explore Messages Button

const exploreButton = document.querySelector(".welcome-btn");

if (exploreButton) {
    exploreButton.addEventListener("click", function() {
        document.querySelector('[data-page="inbox"]').click();
    });
}
 
// 10. Quick Actions
const quickActions = document.querySelectorAll(".quick-action");

quickActions.forEach((button, index) => {
    button.addEventListener("click", function() {

        if (index === 0) {
            document.getElementById("messageForm").scrollIntoView({
                behavior: "smooth"
            });
        }

        else if (index === 1) {
            document.querySelector('[data-page="favorites"]').click();
        }

        else if (index === 2) {
            document.querySelector('[data-page="contacts"]').click();
        }

    });
});

// 11. Logout

const logoutButton = document.querySelector(".logout-link");

if (logoutButton) {
    logoutButton.addEventListener("click", function(event) {
        event.preventDefault();

        const confirmLogout = confirm("Are you sure you want to log out?");
if (confirmLogout) {

    currentUser = null;

    document.querySelector(".app").hidden = true;
    document.getElementById("authScreen").hidden = false;

    isRegisterMode = false;

    authTitle.textContent = "Welcome Back!";
    authSubtitle.textContent = "Login to continue to your account.";
    authSubmit.textContent = "Login";
    authSwitch.firstChild.textContent = "Don't have an account? ";
    switchAuth.textContent = "Register";
    confirmPasswordGroup.hidden = true;

    authForm.reset();

    alert("You have logged out successfully!");
}
    });
}
// 12. Global Search

const globalSearch = document.querySelector(".search-box input");

if (globalSearch) {
    globalSearch.addEventListener("keydown", function(event) {

        if (event.key === "Enter") {
            const searchValue = this.value.trim();

            document.querySelector('[data-page="inbox"]').click();

            inboxSearch.value = searchValue;
            filterMessages();
        }

    });
}
// 13. Notifications

const notificationButton = document.querySelector(".notification-btn");

if (notificationButton) {
    notificationButton.addEventListener("click", function() {

        const unreadMessages = document.querySelectorAll(
            "#inboxList .inbox-message[data-status='unread']"
        ).length;

        if (unreadMessages > 0) {
            alert("You have " + unreadMessages + " unread messages.");
        } else {
            alert("You have no new notifications.");
        }

        document.querySelector('[data-page="inbox"]').click();
    });
}


/* SARO - CHAT CONTROLS */

const saroDog = document.getElementById("saroDog");
const saroChat = document.getElementById("saroChat");
const saroClose = document.getElementById("saroClose");

saroDog.addEventListener("click", () => {
    saroChat.classList.remove("hidden");
});

saroClose.addEventListener("click", () => {
    saroChat.classList.add("hidden");
});

/*SARO AI - CHAT & VOICE */

const saroInput = document.getElementById("saroInput");
const saroSend = document.getElementById("saroSend");
const saroMessages = document.getElementById("saroMessages");
const saroVoice = document.getElementById("saroVoice");

// Saro responses



// Add message to chat
function addSaroMessage(message, sender) {

    const messageElement = document.createElement("div");

    messageElement.className = "saro-message " + sender;
    messageElement.textContent = message;

    saroMessages.appendChild(messageElement);
    saroMessages.scrollTop = saroMessages.scrollHeight;
}
// Get Saro's reply
function getSaroReply(message) {
    const text = message.toLowerCase();

    // English replies
    if (text.includes("hello") || text.includes("hi"))
        return "Hey! 🐶 I'm Saro! How can I help you?";

    if (text.includes("send") || text.includes("message"))
        return "To send a message, go to Dashboard, enter the recipient and your message, then click Send Message! 💌";

    if (text.includes("favorite"))
        return "You can find your favorite messages in the Favorites page! 💜";

    if (text.includes("contact"))
        return "Open the Contacts page to see your contacts! 👥";

    if (text.includes("inbox"))
        return "Your Inbox contains all the messages you received! 📩";

    if (text.includes("sent"))
        return "You can find your sent messages in the Sent page! ✉️";

    if (text.includes("help"))
        return "I'm here to help! Ask me about Messages, Inbox, Favorites, or Contacts! 🐾";

    // Arabic replies
    if (/مرحبا|اهلا|أهلا|هاي|سلام/.test(text))
        return "أهلاً بيكي! 🐶 أنا سارو، أقدر أساعدك إزاي؟";

    if (/رساله|رسالة|ابعت|إرسال|ارسال|ابعث/.test(text))
        return "علشان تبعتي رسالة، روحي للـ Dashboard واكتبي اسم المستلم والرسالة واضغطي Send Message! 💌";

    if (/مفضله|مفضلة|المفضله|المفضلة/.test(text))
        return "هتلاقي رسائلك المفضلة في صفحة Favorites! 💜";

    if (/جهات الاتصال|كونتاكت|اصدقاء|أصدقاء/.test(text))
        return "افتحي صفحة Contacts علشان تشوفي جهات الاتصال عندك! 👥";

    if (/الوارد|الرسائل الوارده|الرسائل الواردة/.test(text))
        return "صفحة Inbox فيها كل الرسائل اللي وصلتك! 📩";

    if (/المرسله|المرسلة/.test(text))
        return "هتلاقي كل الرسائل اللي بعتيها في صفحة Sent! ✉️";

    if (/ساعدني|مساعده|مساعدة|ممكن تساعدني/.test(text))
        return "أكيد! اسأليني عن الرسائل أو المفضلة أو جهات الاتصال! 🐾";

    if (/مين انت|انت مين|اسمك ايه|اسمك إيه/.test(text))
        return "أنا سارو! 🐶 مساعدك الصغير في مشروع صراحة!";

    return "معلش، مش فاهم سؤالك 😅 جربي تسأليني عن الرسائل أو المفضلة أو جهات الاتصال.";
}
function saroSpeak(message) {

    if (!("speechSynthesis" in window)) {
        alert("Voice is not supported by your browser.");
        return;
    }

    const voices = window.speechSynthesis.getVoices();

    const isArabic = /[\u0600-\u06FF]/.test(message);

    const selectedVoice = voices.find(voice =>
        isArabic
            ? voice.lang.toLowerCase().startsWith("ar")
            : voice.lang.toLowerCase().startsWith("en")
    );

    window.speechSynthesis.cancel();

    const speech = new SpeechSynthesisUtterance(message);

    speech.lang = isArabic ? "ar-EG" : "en-US";
    speech.rate = 0.9;
    speech.pitch = 1.2;

    if (selectedVoice) {
        speech.voice = selectedVoice;
    }

    window.speechSynthesis.speak(speech);
}
// Send message

function sendSaroMessage() {

    const message = saroInput.value.trim();

    if (!message) return;

    addSaroMessage(message, "user");
    saroInput.value = "";

    const typing = document.createElement("div");
    typing.className = "saro-typing";
    typing.innerHTML = "<span></span><span></span><span></span>";

    saroMessages.appendChild(typing);
    saroMessages.scrollTop = saroMessages.scrollHeight;

    setTimeout(() => {

        typing.remove();

        let reply;

        try {
            reply = getSaroReply(message);
        } catch (error) {
            console.error("Saro Error:", error);
            reply = "معلش، حصل خطأ عندي. جربي تسأليني تاني! 🐶";
        }

        if (!reply) {
            reply = "معلش، مش عارفة أرد على السؤال ده دلوقتي! 🐾";
        }

        addSaroMessage(reply, "bot");
        saroSpeak(reply);

    }, 1500);
}


saroSend.addEventListener("click", sendSaroMessage);

saroInput.addEventListener("keydown", function(event) {
    if (event.key === "Enter") {
        sendSaroMessage();
    }
});

// Voice button repeats the last assistant response
saroVoice.addEventListener("click", () => {
    const botMessages = saroMessages.querySelectorAll(".bot");

    if (botMessages.length > 0) {
        saroSpeak(botMessages[botMessages.length - 1].textContent);
    }
});

// Suggested questions
document.querySelectorAll(".saro-suggestion").forEach(button => {
    button.addEventListener("click", () => {
        saroInput.value = button.textContent;
        sendSaroMessage();
    });
});
// ===================================
// AUTHENTICATION SYSTEM
// ===================================

let isRegisterMode = false;

const authForm = document.getElementById("authForm");
const authTitle = document.getElementById("authTitle");
const authSubtitle = document.getElementById("authSubtitle");
const authSubmit = document.getElementById("authSubmit");
const authSwitch = document.getElementById("authSwitch");
const switchAuth = document.getElementById("switchAuth");
const confirmPasswordGroup = document.getElementById("confirmPasswordGroup");


// SWITCH BETWEEN LOGIN AND REGISTER

switchAuth.addEventListener("click", function() {

    isRegisterMode = !isRegisterMode;

    if (isRegisterMode) {

        authTitle.textContent = "Create Account";
        authSubtitle.textContent = "Register to start using Saraha.";
        authSubmit.textContent = "Register";
        authSwitch.firstChild.textContent = "Already have an account? ";
        switchAuth.textContent = "Login";
        confirmPasswordGroup.hidden = false;

    } else {

        authTitle.textContent = "Welcome Back!";
        authSubtitle.textContent = "Login to continue to your account.";
        authSubmit.textContent = "Login";
        authSwitch.firstChild.textContent = "Don't have an account? ";
        switchAuth.textContent = "Register";
        confirmPasswordGroup.hidden = true;

    }

    authForm.reset();

});


// REGISTER AND LOGIN

authForm.addEventListener("submit", function(event) {

    event.preventDefault();

    const username = document.getElementById("authUsername").value.trim();
    const password = document.getElementById("authPassword").value;
    const confirmPassword = document.getElementById("confirmPassword").value;


    // REGISTER

    if (isRegisterMode) {

        const existingUser = users.find(user =>
            user.username.toLowerCase() === username.toLowerCase()
        );

        if (existingUser) {
            alert("Username already exists!");
            return;
        }

        if (password.length < 6) {
            alert("Password must be at least 6 characters.");
            return;
        }

        if (password !== confirmPassword) {
            alert("Passwords do not match!");
            return;
        }

        const newUser = {
            id: nextUserId++,
            username: username,
            password: password
        };

        users.push(newUser);
        saveUsers();

        alert("Account created successfully! You can now login.");

        isRegisterMode = false;

        authTitle.textContent = "Welcome Back!";
        authSubtitle.textContent = "Login to continue to your account.";
        authSubmit.textContent = "Login";
        authSwitch.firstChild.textContent = "Don't have an account? ";
        switchAuth.textContent = "Register";

        confirmPasswordGroup.hidden = true;

        authForm.reset();

    }


    // LOGIN

    else {

        const user = users.find(user =>
            user.username.toLowerCase() === username.toLowerCase() &&
            user.password === password
        );

        if (!user) {
            alert("Invalid username or password!");
            return;
        }

        currentUser = user;

// Load this user's contacts
contacts = JSON.parse(
    localStorage.getItem("sarahaContacts_" + currentUser.id)
) || [];

// Automatically add users who sent messages
messages.forEach(message => {
    if (message.receiverId === currentUser.id) {

        const senderExists = contacts.some(contact =>
            contact.id === message.senderId
        );

        if (!senderExists) {
            contacts.push({
                id: message.senderId,
                username: message.senderName || "User " + message.senderId
            });
        }
    }
});

saveContacts();

// Refresh the app data
renderInbox();
renderSentMessages();
renderContacts();
displayFavoriteMessages();
filterMessages();
updateDashboardStats();

alert("Login successful! Welcome " + currentUser.username);

document.getElementById("authScreen").hidden = true;
document.querySelector(".app").hidden = false;
    }

});
