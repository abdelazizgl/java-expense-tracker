package gestiondepenses.util;

public class AppSession {
    private static Integer userId;
    private static String username;

    public static Integer getUserId() { return userId; }
    public static String getUsername() { return username; }

    public static void login(Integer id, String user) {
        userId = id;
        username = user;
    }

    public static void clear() {
        userId = null;
        username = null;
    }
}
