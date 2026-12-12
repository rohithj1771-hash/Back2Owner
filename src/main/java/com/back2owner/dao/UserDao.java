package com.back2owner.dao;
import com.back2owner.database.Database;
import com.back2owner.model.Models.*;
import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;
public class UserDao {
    public void seed() {
        try (Connection c = Database.open(); PreparedStatement q = c.prepareStatement("SELECT COUNT(*) FROM users"); ResultSet r = q.executeQuery()) {
            if (r.next() && r.getInt(1) == 0) {
                add(c,"Maya Patel","maya@campus.edu","student123","USER"); add(c,"Arjun Mehta","arjun@campus.edu","student123","USER"); add(c,"Campus Desk","desk@campus.edu","admin123","ADMIN");
            }
            try (Statement s = c.createStatement()) {
                s.executeUpdate("INSERT OR IGNORE INTO lost_reports(id,reporter_id,category,name,description,lost_date,location,status) VALUES(1,1,'Electronics','Black Sony headphones','Black over-ear Sony headphones with a small blue sticker on the left ear cup.','2026-12-08','Central Library','Possible Match')");
                s.executeUpdate("INSERT OR IGNORE INTO found_reports(id,finder_id,category,name,description,found_date,location,storage_location,status) VALUES(1,3,'Electronics','Wireless over-ear headphones','Black Sony over-ear headphones, blue sticker on left ear cup. Found near the library study tables.','2026-12-09','Central Library','Campus Desk · Room A104','Possible Match')");
            }
        } catch (SQLException e) { throw new IllegalStateException(e); }
    }
    private void add(Connection c,String n,String e,String p,String role)throws SQLException { try(PreparedStatement s=c.prepareStatement("INSERT OR IGNORE INTO users(name,email,password_hash,role) VALUES(?,?,?,?)")){s.setString(1,n);s.setString(2,e);s.setString(3,BCrypt.hashpw(p,BCrypt.gensalt(10)));s.setString(4,role);s.executeUpdate();} }
    public User login(String email,String password) {
        try(Connection c=Database.open();PreparedStatement s=c.prepareStatement("SELECT id,name,email,password_hash,role FROM users WHERE email=? COLLATE NOCASE")){s.setString(1,email.trim());try(ResultSet r=s.executeQuery()){if(r.next()&&BCrypt.checkpw(password,r.getString(4)))return new User(r.getLong(1),r.getString(2),r.getString(3),Role.valueOf(r.getString(5)));}}catch(SQLException e){throw new IllegalStateException(e);} return null;
    }
    public User register(String name,String email,String password) {
        try(Connection c=Database.open();PreparedStatement s=c.prepareStatement("INSERT INTO users(name,email,password_hash,role) VALUES(?,?,?,'USER')",Statement.RETURN_GENERATED_KEYS)){s.setString(1,name.trim());s.setString(2,email.trim().toLowerCase());s.setString(3,BCrypt.hashpw(password,BCrypt.gensalt(10)));s.executeUpdate();try(ResultSet r=s.getGeneratedKeys()){if(r.next())return new User(r.getLong(1),name.trim(),email.trim().toLowerCase(),Role.USER);}}catch(SQLException e){if(e.getMessage()!=null&&e.getMessage().contains("UNIQUE"))throw new IllegalArgumentException("That email already has an account.");throw new IllegalStateException(e);} return null;
    }
}
