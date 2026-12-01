package com.railway.service;
import com.railway.beans.TrainBean; import com.railway.utility.DBUtil; import java.sql.*; import java.util.*;
public class TrainService {
  private static final String COLS = "SELECT TR_NO,TR_NAME,FROM_STN,TO_STN,SEATS,FARE FROM TRAIN ";
  private TrainBean map(ResultSet r) throws SQLException { return new TrainBean(r.getLong(1), r.getString(2), r.getString(3), r.getString(4), r.getInt(5), r.getDouble(6)); }
  private List<TrainBean> query(String where, String... args) throws SQLException {
    List<TrainBean> l = new ArrayList<>();
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(COLS + where)) {
      for (int i = 0; i < args.length; i++) ps.setString(i + 1, args[i]);
      try (ResultSet r = ps.executeQuery()) { while (r.next()) l.add(map(r)); }
    }
    return l;
  }
  public List<TrainBean> all() throws SQLException { return query("ORDER BY TR_NO"); }
  public TrainBean find(long no) throws SQLException { List<TrainBean> l = query("WHERE TR_NO=?", String.valueOf(no)); return l.isEmpty() ? null : l.get(0); }
  public List<TrainBean> between(String from, String to) throws SQLException { return query("WHERE UPPER(FROM_STN)=UPPER(?) AND UPPER(TO_STN)=UPPER(?) ORDER BY TR_NO", from, to); }
  public List<TrainBean> search(String q) throws SQLException { String k = "%" + q.toUpperCase() + "%"; return query("WHERE UPPER(TR_NAME) LIKE ? OR UPPER(FROM_STN) LIKE ? OR UPPER(TO_STN) LIKE ? OR CAST(TR_NO AS TEXT) LIKE ? ORDER BY TR_NO", k, k, k, k); }
  public boolean add(TrainBean t) throws SQLException {
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("INSERT INTO TRAIN VALUES (?,?,?,?,?,?)")) {
      ps.setLong(1, t.trNo); ps.setString(2, t.name); ps.setString(3, t.from); ps.setString(4, t.to); ps.setInt(5, t.seats); ps.setDouble(6, t.fare);
      return ps.executeUpdate() > 0;
    } catch (SQLException e) { if ("23505".equals(e.getSQLState())) return false; throw e; }
  }
  public boolean update(TrainBean t) throws SQLException {
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("UPDATE TRAIN SET TR_NAME=?,FROM_STN=?,TO_STN=?,SEATS=?,FARE=? WHERE TR_NO=?")) {
      ps.setString(1, t.name); ps.setString(2, t.from); ps.setString(3, t.to); ps.setInt(4, t.seats); ps.setDouble(5, t.fare); ps.setLong(6, t.trNo);
      return ps.executeUpdate() > 0;
    }
  }
  public boolean delete(long no) throws SQLException {
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM TRAIN WHERE TR_NO=?")) { ps.setLong(1, no); return ps.executeUpdate() > 0; }
  }
}
