
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Browser interface for the existing Saraha application.
 */
public class SarahaWeb {

    private final SarahaProjectDS app = new SarahaProjectDS();
    private final Map<String, Integer> sessions = new ConcurrentHashMap<>();

    public static void main(String[] args) throws Exception {
        new SarahaWeb().start();
    }

    private void start() throws Exception {
        app.load();
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "9080"));
        HttpServer server = HttpServer.create(new InetSocketAddress("0.0.0.0", port), 0);
        server.createContext("/", this::handle);
        server.setExecutor(java.util.concurrent.Executors.newCachedThreadPool());
        Runtime.getRuntime().addShutdownHook(new Thread(app::save));
        server.start();
        System.out.println("Saraha is listening on port " + port);
    }

    private void handle(HttpExchange exchange) throws IOException {
        String sessionId = sessionId(exchange);
        User user = userFor(sessionId);
        Map<String, String> params = params(exchange);
        String notice = "";
        String view = params.getOrDefault("view", "home");

        if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            String action = params.getOrDefault("action", "");
            if ("logout".equals(action)) {
                sessions.remove(sessionId);
                user = null;
            } else if ("login".equals(action) || "register".equals(action)) {
                String name = params.getOrDefault("username", "").trim();
                String password = params.getOrDefault("password", "");
                if (name.isEmpty() || password.isEmpty()) {
                    notice = "Enter a username and password.";
                } else {
                    user = "register".equals(action) ? app.register(name, password) : app.login(name, password);
                    if (user == null) {
                        notice = "register".equals(action) ? "That username is already taken." : "Username or password is incorrect.";
                    } else {
                        sessions.put(sessionId, user.id);
                        app.save();
                        view = "home";
                        notice = "Welcome, " + user.username + ".";
                    }
                }
            } else if (user == null) {
                notice = "Please log in first.";
            } else {
                notice = perform(action, params, user);
                app.save();
                view = params.getOrDefault("view", "home");
            }
        }
        if (user == null) {
            send(exchange, loginPage(notice));
        } else {
            send(exchange, dashboard(user, view, notice, params));
        }
    }

    private String perform(String action, Map<String, String> p, User user) {
        switch (action) {
            case "send": {
                Integer id = integer(p.get("userId"));
                boolean ok = id != null && app.sendMessage(user, id, p.get("message"));
                return ok ? "Message sent." : "Could not send. Check the user ID and message.";
            }
            case "undo":
                return app.undoLast(user) ? "Last message undone." : "Nothing to undo.";
            case "addContact": {
                Integer id = integer(p.get("userId"));
                return id != null && app.addContact(user, id) ? "Contact added." : "Could not add that contact. They must have messaged you first.";
            }
            case "removeContact": {
                Integer id = integer(p.get("userId"));
                return id != null && app.removeContact(user, id) ? "Contact removed." : "Contact not found.";
            }
            case "favorite": {
                Integer id = integer(p.get("messageId"));
                return id != null && app.addFavorite(user, id) ? "Added to favorites." : "Message not found in your inbox, or already favorited.";
            }
            case "removeFavorite":
                return app.removeOldestFavorite(user) ? "Oldest favorite removed." : "No favorites to remove.";
            default:
                return "Unknown action.";
        }
    }

    private String dashboard(User user, String view, String notice, Map<String, String> params) {
        StringBuilder h = new StringBuilder("<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'>")
                .append("<title>Saraha</title><style>")
                .append("body{font:16px system-ui,sans-serif;background:#f4f6fb;color:#202638;margin:0}.wrap{max-width:1000px;margin:auto;padding:24px}.card{background:white;border-radius:12px;padding:18px;margin:14px 0;box-shadow:0 2px 12px #16213e12}.grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(240px,1fr));gap:12px}nav a{display:inline-block;margin:4px;padding:8px 12px;background:#e7ebf8;border-radius:8px;color:#21305b;text-decoration:none}input,textarea,button{font:inherit;padding:9px;border:1px solid #ccd2e0;border-radius:7px;max-width:100%}button{background:#354b9b;color:white;border:0;cursor:pointer}form{margin:10px 0}.notice{background:#e6f4ea;padding:10px;border-radius:8px}.muted{color:#667085}li{margin:7px 0;overflow-wrap:anywhere}</style></head><body><main class='wrap'>")
                .append("<h1>Saraha</h1><p>Welcome, <b>").append(esc(user.username)).append("</b> · Your ID: ").append(user.id).append("</p>")
                ;
        h.append("<form method='post'><input type='hidden' name='action' value='logout'><button type='submit'>Log out</button></form>");
        if (!notice.isEmpty() && !notice.startsWith("Welcome, ")) {
            h.append("<p class='notice'>").append(esc(notice)).append("</p>");
        }
        h.append("<section class='grid'><div class='card'><h2>Send a message</h2><form method='post'><input type='hidden' name='action' value='send'><label>Recipient ID <input name='userId' type='number' required></label><br><textarea name='message' placeholder='Your message' required></textarea><br><button>Send</button></form></div>")
                .append("<div class='card'><h2>Contacts</h2><form method='post'><input type='hidden' name='action' value='addContact'><input name='userId' type='number' placeholder='User ID' required><button>Add</button></form><p class='muted'>A user must message you before you can add them.</p>")
                .append("<form method='post'><input type='hidden' name='action' value='removeContact'><input name='userId' type='number' placeholder='User ID' required><button>Remove</button></form></div>")
                .append("<div class='card'><h2>Undo last sent message</h2><form method='post'><input type='hidden' name='action' value='undo'><button>Undo</button></form></div></section>")
                .append("<section class='grid content-grid'><div class='card'><h2>Contacts sorted by messages</h2>");
        renderContacts(h, user);
        h.append("</div><div class='card'><h2>Sent messages (latest first)</h2>");
        renderMessages(h, app.sentLatestFirst(user), true, false);
        h.append("</div><div class='card'><h2>Received messages</h2>");
        renderReceived(h, user, integer(params.get("from")));
        h.append("</div><div class='card'><h2>Favorites (oldest first)</h2>");
        renderFavorites(h, user);
        h.append("</div><div class='card'><h2>Search your contacts</h2>");
        renderSearch(h, user, integer(params.get("userId")));
        h.append("</div></section></main></body></html>");
        return h.toString();
    }

    private void renderContacts(StringBuilder h, User user) {
        List<Integer> ids = app.contactsSortedByMessages(user);
        if (ids.isEmpty()) {
            h.append("<p class='muted'>No contacts yet.</p>");
            return;
        }
        h.append("<ul>");
        for (int id : ids) {
            User contact = app.findUserById(id);
            h.append("<li>").append(contact == null ? "ID " + id : esc(contact.username) + " (ID " + id + ")")
                    .append(" — ").append(app.countBetween(user, id)).append(" messages</li>");
        }
        h.append("</ul>");
    }

    private void renderReceived(StringBuilder h, User user, Integer senderId) {
        h.append("<form method='get'><input type='hidden' name='view' value='received'><label>Sender ID <input name='from' type='number' required></label><button>Show</button></form>");
        renderMessages(h, senderId == null ? user.received : app.receivedFrom(user, senderId), false, true);
    }

    private void renderFavorites(StringBuilder h, User user) {
        renderMessages(h, new ArrayList<>(user.favorites), false, false);
        h.append("<form method='post'><input type='hidden' name='action' value='removeFavorite'><input type='hidden' name='view' value='favorites'><button>Remove oldest favorite</button></form>");
    }

    private void renderSearch(StringBuilder h, User user, Integer id) {
        h.append("<form method='get'><input type='hidden' name='view' value='search'><label>Contact ID <input name='userId' type='number' required></label><button>Search</button></form>");
        if (id == null) {
            return;
        }
        if (!user.contacts.contains(id)) {
            h.append("<p>NOT FOUND</p>");
            return;
        }
        User contact = app.findUserById(id);
        h.append(contact == null ? "<p>NOT FOUND</p>" : "<p>Found: " + esc(contact.username) + " (ID " + contact.id + ")</p>");
    }

    private void renderMessages(StringBuilder h, List<Message> messages, boolean sent, boolean allowFavorite) {
        if (messages.isEmpty()) {
            h.append("<p class='muted'>No messages.</p>");
            return;
        }
        h.append("<ul>");
        for (Message m : messages) {
            h.append("<li><b>#").append(m.id).append("</b> ").append(sent ? "To" : "From").append(" ID ")
                    .append(sent ? m.receiverId : m.senderId).append(": ").append(esc(m.text));
            if (allowFavorite) {
                h.append(" <form style='display:inline' method='post'><input type='hidden' name='action' value='favorite'><input type='hidden' name='messageId' value='").append(m.id).append("'><input type='hidden' name='view' value='received'><button>Add to favorites</button></form>");
            }
            h.append("</li>");
        }
        h.append("</ul>");
    }

    private String loginPage(String notice) {
        return "<!doctype html><html><head><meta charset='utf-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>Saraha</title><style>body{font:16px system-ui;background:#f4f6fb;color:#202638}.box{max-width:380px;margin:8vh auto;background:white;padding:24px;border-radius:12px}input,button{font:inherit;padding:10px;margin:7px 0;width:100%;box-sizing:border-box}button{background:#354b9b;color:white;border:0;border-radius:7px}</style></head><body><main class='box'><h1>Saraha</h1>" + (notice.isEmpty() ? "" : "<p>" + esc(notice) + "</p>")
                + "<h2>Log in</h2><form method='post'><input type='hidden' name='action' value='login'><input name='username' placeholder='Username' required><input name='password' type='password' placeholder='Password' required><button>Log in</button></form><h2>Create account</h2><form method='post'><input type='hidden' name='action' value='register'><input name='username' placeholder='Username' required><input name='password' type='password' placeholder='Password' required><button>Register</button></form></main></body></html>";
    }

    private String sessionId(HttpExchange exchange) {
        String cookie = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookie != null) {
            for (String part : cookie.split(";")) {
                String[] pair = part.trim().split("=", 2);
                if (pair.length == 2 && pair[0].equals("SARAHASESSID")) {
                    return pair[1];
                }
            }
        }
        String id = UUID.randomUUID().toString();
        exchange.getResponseHeaders().add("Set-Cookie", "SARAHASESSID=" + id + "; Path=/; HttpOnly; SameSite=Lax");
        return id;
    }

    private User userFor(String sessionId) {
        Integer id = sessions.get(sessionId);
        return id == null ? null : app.findUserById(id);
    }

    private Map<String, String> params(HttpExchange exchange) throws IOException {
        String raw = "POST".equalsIgnoreCase(exchange.getRequestMethod())
                ? new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8)
                : exchange.getRequestURI().getRawQuery();
        Map<String, String> result = new HashMap<>();
        if (raw != null) {
            for (String item : raw.split("&")) {
                String[] pair = item.split("=", 2);
                result.put(decode(pair[0]), pair.length == 2 ? decode(pair[1]) : "");
            }
        }
        return result;
    }

    private void send(HttpExchange exchange, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("X-Frame-Options", "DENY");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }

    private static String title(String view) {
        switch (view) {
            case "sent":
                return "Sent messages (latest first)";
            case "received":
                return "Received messages";
            case "favorites":
                return "Favorites (oldest first)";
            case "contacts":
                return "Contacts sorted by messages";
            default:
                return "Your contacts";
        }
    }

    private static Integer integer(String s) {
        try {
            return Integer.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static String decode(String s) {
        return URLDecoder.decode(s, StandardCharsets.UTF_8);
    }

    private static String esc(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;").replace("'", "&#39;");
    }
}
