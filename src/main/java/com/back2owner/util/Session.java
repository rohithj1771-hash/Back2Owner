package com.back2owner.util;
import com.back2owner.model.Models.User;
public final class Session {
    private static User user;
    private Session() {}
    public static User user() { return user; }
    public static void signIn(User value) { user = value; }
    public static void signOut() { user = null; }
    public static boolean isAdmin() { return user != null && user.role() == com.back2owner.model.Models.Role.ADMIN; }
}
