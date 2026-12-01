package com.railway.service;
import com.railway.beans.UserBean; import com.railway.utility.*; import java.sql.*;
public class UserService {
  private UserBean map(ResultSet r, String role) throws SQLException {
    UserBean u = new UserBean(); u.mail = r.getString(1); u.fname = r.getString(2); u.lname = r.getString(3); u.addr = r.getString(4); u.phno = r.getLong(5); u.role = role; return u;
  }
  public UserBean login(String mail, String pw, boolean admin) throws SQLException {
    String t = admin ? "ADMIN" : "CUSTOMER";
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT MAILID,FNAME,LNAME,ADDR,PHNO FROM " + t + " WHERE MAILID=? AND PWORD=?")) {
      ps.setString(1, mail); ps.setString(2, Util.hash(pw));
      try (ResultSet r = ps.executeQuery()) { return r.next() ? map(r, admin ? "ADMIN" : "USER") : null; }
    }
  }
  public boolean register(UserBean u, String pw) throws SQLException {
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO CUSTOMER VALUES (?,?,?,?,?,?)")) {
      ps.setString(1, u.mail); ps.setString(2, Util.hash(pw)); ps.setString(3, u.fname); ps.setString(4, u.lname); ps.setString(5, u.addr); ps.setLong(6, u.phno);
      return ps.executeUpdate() > 0;
    } catch (SQLException e) { if ("23505".equals(e.getSQLState())) return false; throw e; }
  }
  public boolean updateProfile(UserBean u) throws SQLException {
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE CUSTOMER SET FNAME=?,LNAME=?,ADDR=?,PHNO=? WHERE MAILID=?")) {
      ps.setString(1, u.fname); ps.setString(2, u.lname); ps.setString(3, u.addr); ps.setLong(4, u.phno); ps.setString(5, u.mail);
      return ps.executeUpdate() > 0;
    }
  }
  public boolean changePassword(String mail, String oldPw, String newPw) throws SQLException {
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE CUSTOMER SET PWORD=? WHERE MAILID=? AND PWORD=?")) {
      ps.setString(1, Util.hash(newPw)); ps.setString(2, mail); ps.setString(3, Util.hash(oldPw));
      return ps.executeUpdate() > 0;
    }
  }
}
