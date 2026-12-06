package com.santa;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.sql.Connection;

import org.json.JSONArray;
import org.json.JSONObject;

public class DBManager {

    private static final Path DB_PATH =
    Path.of(System.getProperty("santa.db", "data/secret-santa.db")).toAbsolutePath();
    private static final String URL = "jdbc:sqlite:" + DB_PATH;

    private static void exec(Connection conn, String sql, String... params) throws SQLException {
        try (var ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) ps.setString(i + 1, params[i]);
            ps.executeUpdate();
        }
    }

    static {
        try {
            Files.createDirectories(DB_PATH.getParent());
            if (Files.notExists(DB_PATH)) {
                try (InputStream in = DBManager.class.getResourceAsStream("/db/secret-santa.db")) {
                    if (in == null) throw new IllegalStateException("Template DB missing from jar");
                    Files.copy(in, DB_PATH);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    public static HashMap<String, String> readEvent(String id) {
        HashMap<String, String> data = new HashMap<>();
        String query = "SELECT * FROM Events WHERE EventID = ?";

        try (var conn = DriverManager.getConnection(URL);
            var ps = conn.prepareStatement(query)) {
            ps.setString(1, id);
            System.out.println("Connection to SQLite has been established.");
            var rs = ps.executeQuery();
            if (rs.next()) {
                data.put("EventID", Integer.toString(rs.getInt("EventID")));
                data.put("CreationDate", rs.getString("CreationDate"));
                data.put("EventName", rs.getString("EventName"));
                data.put("EventDescription", rs.getString("EventDescription"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return data;
    }

    public static void InsertEvent(HashMap<String, String> EventData) {
        String query = "INSERT INTO Events (EventID, CreationDate, EventName, EventDescription) VALUES (?, ?, ?, ?)";

        System.out.println(query);
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, EventData.get("EventID"));
            ps.setString(2, EventData.get("CreationDate"));
            ps.setString(3, EventData.get("EventName"));
            ps.setString(4, EventData.get("EventDescription"));
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static HashMap<String, String> readUser(String id) {
        HashMap<String, String> data = new HashMap<>();
        String query = "SELECT * FROM User WHERE UserID = ?";

        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, id);
            var rs = ps.executeQuery();

            if (rs.next()) {
                data.put("UserID", Integer.toString(rs.getInt("UserID")));
                data.put("EventID", Integer.toString(rs.getInt("EventID")));
                data.put("Email", rs.getString("Email "));
                data.put("PasswordHash", rs.getString("PasswordHash"));
                data.put("Name", rs.getString("Name"));
                if (rs.getObject("RecieverID") != null) {
                    data.put("RecieverID", Integer.toString(rs.getInt("RecieverID")));
                }
                data.put("GiftDescription", rs.getString("GiftDescription"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return data;
    }

    public static ArrayList<Integer> getUsersFromEvent(String eventId) {
        String query = "SELECT * FROM User WHERE EventID = ?";

        ArrayList<Integer> users = new ArrayList<>();
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, eventId);
            var rs = ps.executeQuery();

            while (rs.next()) {
                users.add(rs.getInt("UserID"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return users;
    }

    public static void InsertUser(HashMap<String, String> UserData) {
        String query = "INSERT INTO User (EventID, [Email ], PasswordHash, Name, GiftDescription) VALUES (?, ?, ?, ?, ?)";

        System.out.println(query);
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, UserData.get("EventID"));
            ps.setString(2, UserData.get("Email"));
            ps.setString(3, UserData.get("PasswordHash"));
            ps.setString(4, UserData.get("Name"));
            ps.setString(5, UserData.get("GiftDescription"));
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static boolean ValidateEventID(String id) {
        String query = "SELECT * FROM Events WHERE EventID = ?";
        ArrayList<Integer> events = new ArrayList<>();
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, id);
            var rs = ps.executeQuery();

            while (rs.next()) {
                events.add(rs.getInt("EventID"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return !events.isEmpty();

    }

    public static String AuthenticateUser(String email, String passwordHash) {
        String query = "SELECT UserID FROM User WHERE [Email ] = ? AND PasswordHash = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            var rs = ps.executeQuery();

            if (rs.next()) {
                return Integer.toString(rs.getInt("UserID"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null; // Authentication failed
    }

    public static boolean AuthenticateEvent(String eventId, String passwordHash) {
        String query = "SELECT EventId FROM Auth WHERE EventId = ? AND PwHash = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, eventId);
            ps.setString(2, passwordHash);
            var rs = ps.executeQuery();

            if (rs.next()) {
                return true;
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false; // Authentication failed
    }

    public static void Deauthenticate(String tkn) {
        String query1 = "DELETE FROM Tokens WHERE Token = ?";
        String query2 = "DELETE FROM UserToken WHERE Token = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps1 = conn.prepareStatement(query1);
            ps1.setString(1, tkn);
            ps1.executeUpdate();
            var ps2 = conn.prepareStatement(query2);
            ps2.setString(1, tkn);
            ps2.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void InsertEventAuth(String eventId, String passwordHash) {
        // Insert event authentication
        String query = "INSERT INTO Auth (EventId, PwHash) VALUES (?, ?)";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, eventId);
            ps.setString(2, passwordHash);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void InsertToken(String eventId, String token) {
        // Insert a new token
        String query = "INSERT INTO Tokens (Token, EventId, Created) VALUES (?, ?, ?)";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, token);
            ps.setString(2, eventId);
            ps.setString(3, Instant.now().toString());
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static void InsertUserToken(String userId, String token) {
        String query = "INSERT INTO UserToken (UserId, Token) VALUES (?, ?)";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, userId);
            ps.setString(2, token);
            ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public static String AuthVerifyEventToken(String token) {
        // Verify an event token
        String query = "SELECT EventId FROM Tokens WHERE Token = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, token);
            var rs = ps.executeQuery();

            if (rs.next()) {
                return rs.getString("EventId");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null; // Token not found or expired
    }

    public static String AuthVerifyUserToken(String token) {
        // Verify a user token
        String query = "SELECT UserId FROM UserToken WHERE Token = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, token);
            var rs = ps.executeQuery();

            if (rs.next()) {
                return Integer.toString(rs.getInt("UserId"));
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null; // Token not found
    }

    public static HashMap<String, String> getEventSummary(String EventId) {
        HashMap<String, String> results = new HashMap<>();

        HashMap<String, String> EventInfo = readEvent(EventId);
        results.put("EventName", EventInfo.get("EventName"));
        results.put("EventDescription", EventInfo.get("EventDescription"));

        // Get the number of users in the event
        String query = "SELECT COUNT(*) FROM User WHERE EventID = ?";
        int count = 0;
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, EventId);
            var rs = ps.executeQuery();

            if (rs.next()) {
                count = rs.getInt("COUNT(*)");
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        results.put("UserCount", Integer.toString(count));

        return results;
    }

    public static ArrayList<String> housekeepEvents() {
        ArrayList<String> toPurge = new ArrayList<>();
        // Clean up events that are older than 14 days
        String query = "SELECT EventID, CreationDate FROM Events";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var stmt = conn.createStatement();
            var rs = stmt.executeQuery(query);

            while (rs.next()) {
                if (ChronoUnit.DAYS.between(Instant.parse(rs.getString("CreationDate")), Instant.now()) > 14) {
                    toPurge.add(rs.getString("EventID"));
                }
            }

            for (String event : toPurge) {
                DBManager.DeleteEvent(event);
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return toPurge;
    }

    public static ArrayList<String> housekeepTokens() {
        ArrayList<String> toPurge = new ArrayList<>();
        String query = "SELECT Token, Created FROM Tokens";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var stmt = conn.createStatement();
            var rs = stmt.executeQuery(query);

            while (rs.next()) {
                if (ChronoUnit.DAYS.between(Instant.parse(rs.getString("Created")), Instant.now()) > 1) {
                    toPurge.add(rs.getString("Token"));
                }
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return toPurge;
    }

    public static String getPresJson(String EventId) {
        JSONArray assignments = new JSONArray();
        String query = "SELECT u1.UserID, u1.Name as SenderName, u2.Name as RecipientName, u1.GiftDescription " + "FROM User u1 LEFT JOIN User u2 ON u1.RecieverID = u2.UserID WHERE u1.EventID = ?";
        try (var conn = DriverManager.getConnection(URL);
            var ps = conn.prepareStatement(query)) {
            ps.setString(1, EventId);
            var rs = ps.executeQuery();
            int id = 0;

            while (rs.next()) {
                JSONObject assignment = new JSONObject();
                assignment.put("UserId", rs.getString("UserID"));
                assignment.put("SenderName", rs.getString("SenderName"));
                assignment.put("RecipientName", rs.getString("RecipientName"));
                assignment.put("GiftDescription", rs.getString("GiftDescription"));

                assignments.put(id, assignment);
                id++;
            }

        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }

        return assignments.toString();
    }

    // Additional helper methods for the new schema
    
    public static String getUserIdByEmail(String email) {
        // Get the user ID by email
        String query = "SELECT UserID FROM User WHERE [Email ] = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, email);
            var rs = ps.executeQuery();
            
            if (rs.next()) {
                return Integer.toString(rs.getInt("UserID"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }
    
    public static void DeleteEvent(String id) {
    try (var conn = DriverManager.getConnection(URL)) {
        conn.setAutoCommit(false);
        try {
            exec(conn, "DELETE FROM UserToken WHERE UserId IN (SELECT UserID FROM User WHERE EventID = ?)", id);
            exec(conn, "DELETE FROM User WHERE EventID = ?", id);
            exec(conn, "DELETE FROM Auth WHERE EventId = ?", id);
            exec(conn, "DELETE FROM Tokens WHERE EventId = ?", id);
            exec(conn, "DELETE FROM Events WHERE EventID = ?", id);
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        }
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
}

public static void deleteUser(String userId) {
    try (var conn = DriverManager.getConnection(URL)) {
        exec(conn, "DELETE FROM UserToken WHERE UserId = ?", userId);
        exec(conn, "DELETE FROM User WHERE UserID = ?", userId);
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
}

public static void assignSecretSanta(String giverId, String receiverId) {
    try (var conn = DriverManager.getConnection(URL)) {
        exec(conn, "UPDATE User SET RecieverID = ? WHERE UserID = ?", receiverId, giverId);
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
}

public static void updateGiftDescription(String userId, String giftDescription) {
    try (var conn = DriverManager.getConnection(URL)) {
        exec(conn, "UPDATE User SET GiftDescription = ? WHERE UserID = ?", giftDescription, userId);
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
}

public static String getSecretSanta(String userId) {
    try (var conn = DriverManager.getConnection(URL);
         var ps = conn.prepareStatement("SELECT RecieverID FROM User WHERE UserID = ?")) {
        ps.setString(1, userId);
        var rs = ps.executeQuery();
        if (rs.next() && rs.getString("RecieverID") != null) {
            return rs.getString("RecieverID");
        }
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
    return "-1"; // No receiver assigned
}

public static String getUserName(String userId) {
    try (var conn = DriverManager.getConnection(URL);
         var ps = conn.prepareStatement("SELECT Name FROM User WHERE UserID = ?")) {
        ps.setString(1, userId);
        var rs = ps.executeQuery();
        if (rs.next()) {
            return rs.getString("Name");
        }
    } catch (SQLException e) {
        System.out.println(e.getMessage());
    }
    return null;
}

    public static boolean isEmailTaken(String email, String eventId) {
        // Check if an email is already taken by another user in the same event
        String query = "SELECT COUNT(*) FROM User WHERE [Email ] = ? AND EventID = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, email);
            ps.setString(2, eventId);
            var rs = ps.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("COUNT(*)") > 0;
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return false;
    }
    
    public static String getUserEventId(String userId) {
        // Get the event ID for a user
        String query = "SELECT EventID FROM User WHERE UserID = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, userId);
            var rs = ps.executeQuery();
            
            if (rs.next()) {
                return Integer.toString(rs.getInt("EventID"));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return null;
    }
    
    // Additional authentication helper methods
    
    public static void DeauthenticateUser(String userId) {
        // Deauthenticate a user by removing their token
        String query = "DELETE FROM UserToken WHERE UserId = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, userId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
    
    public static void DeauthenticateEvent(String eventId) {
        // Deauthenticate an event by removing its tokens
        String query = "DELETE FROM Tokens WHERE EventId = ?";
        try (var conn = DriverManager.getConnection(URL)) {
            System.out.println("Connection to SQLite has been established.");
            var ps = conn.prepareStatement(query);
            ps.setString(1, eventId);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }
    
    public static boolean isValidEventToken(String token) {
        return AuthVerifyEventToken(token) != null;
    }
    
    public static boolean isValidUserToken(String token) {
        return AuthVerifyUserToken(token) != null;
    }
    
    public static String getUserByToken(String token) {
        return AuthVerifyUserToken(token);
    }
    
    public static String getEventByToken(String token) {
        return AuthVerifyEventToken(token);
    }

}
