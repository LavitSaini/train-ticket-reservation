package com.railway.service;
import com.railway.beans.*; import com.railway.utility.DBUtil; import java.sql.*; import java.time.LocalDate; import java.time.temporal.ChronoUnit; import java.util.*;
public class BookingService {
  /** Books seats atomically: reduces availability, stores the booking in HISTORY and returns the transaction id. */
  public String book(String mail, long trNo, String date, int seats) throws SQLException, TrainException {
    if (seats < 1) throw new TrainException("Number of seats must be at least 1.");
    java.sql.Date d;
    try { d = java.sql.Date.valueOf(date); } catch (IllegalArgumentException e) { throw new TrainException("Invalid journey date."); }
    if (d.toLocalDate().isBefore(LocalDate.now())) throw new TrainException("Journey date cannot be in the past.");
    try (Connection c = DBUtil.getConnection()) {
      c.setAutoCommit(false);
      try {
        String from, to; double fare;
        try (PreparedStatement ps = c.prepareStatement("SELECT FROM_STN,TO_STN,FARE FROM TRAIN WHERE TR_NO=? FOR UPDATE")) {
          ps.setLong(1, trNo);
          try (ResultSet r = ps.executeQuery()) {
            if (!r.next()) throw new TrainException("Train " + trNo + " not found.");
            from = r.getString(1); to = r.getString(2); fare = r.getDouble(3);
          }
        }
        try (PreparedStatement ps = c.prepareStatement("UPDATE TRAIN SET SEATS=SEATS-? WHERE TR_NO=? AND SEATS>=?")) {
          ps.setInt(1, seats); ps.setLong(2, trNo); ps.setInt(3, seats);
          if (ps.executeUpdate() == 0) throw new TrainException("Not enough seats available.");
        }
        String id = UUID.randomUUID().toString();
        try (PreparedStatement ps = c.prepareStatement("INSERT INTO HISTORY (TRANSID,MAILID,TR_NO,TRAVEL_DATE,FROM_STN,TO_STN,SEATS,AMOUNT,STATUS,REFUND) VALUES (?,?,?,?,?,?,?,?,'BOOKED',0)")) {
          ps.setString(1, id); ps.setString(2, mail); ps.setLong(3, trNo); ps.setDate(4, d);
          ps.setString(5, from); ps.setString(6, to); ps.setInt(7, seats); ps.setDouble(8, fare * seats);
          ps.executeUpdate();
        }
        c.commit(); return id;
      } catch (Exception e) { c.rollback(); throw e; }
    }
  }

  /** Cancels a booking: 100% refund if 3+ days before journey, 50% if 1-2 days, not allowed on/after journey date. Seats are released. */
  public double cancel(String mail, String id) throws SQLException, TrainException {
    try (Connection c = DBUtil.getConnection()) {
      c.setAutoCommit(false);
      try {
        long trNo; int seats; double amount; LocalDate d;
        try (PreparedStatement ps = c.prepareStatement("SELECT TR_NO,TRAVEL_DATE,SEATS,AMOUNT FROM HISTORY WHERE TRANSID=? AND MAILID=? AND STATUS='BOOKED' FOR UPDATE")) {
          ps.setString(1, id); ps.setString(2, mail);
          try (ResultSet r = ps.executeQuery()) {
            if (!r.next()) throw new TrainException("Booking not found or already cancelled.");
            trNo = r.getLong(1); d = r.getDate(2).toLocalDate(); seats = r.getInt(3); amount = r.getDouble(4);
          }
        }
        long days = ChronoUnit.DAYS.between(LocalDate.now(), d);
        if (days < 1) throw new TrainException("Tickets cannot be cancelled on or after the journey date.");
        double refund = amount * (days >= 3 ? 1.0 : 0.5);
        try (PreparedStatement ps = c.prepareStatement("UPDATE HISTORY SET STATUS='CANCELLED',REFUND=? WHERE TRANSID=?")) { ps.setDouble(1, refund); ps.setString(2, id); ps.executeUpdate(); }
        try (PreparedStatement ps = c.prepareStatement("UPDATE TRAIN SET SEATS=SEATS+? WHERE TR_NO=?")) { ps.setInt(1, seats); ps.setLong(2, trNo); ps.executeUpdate(); }
        c.commit(); return refund;
      } catch (Exception e) { c.rollback(); throw e; }
    }
  }

  private static final String SEL = "SELECT TRANSID,MAILID,TR_NO,TRAVEL_DATE,FROM_STN,TO_STN,SEATS,AMOUNT,STATUS,REFUND FROM HISTORY ";
  private List<HistoryBean> list(String where, String... args) throws SQLException {
    List<HistoryBean> l = new ArrayList<>();
    try (Connection c = DBUtil.getConnection(); PreparedStatement ps = c.prepareStatement(SEL + where)) {
      for (int i = 0; i < args.length; i++) ps.setString(i + 1, args[i]);
      try (ResultSet r = ps.executeQuery()) {
        while (r.next()) { HistoryBean h = new HistoryBean(); h.transId = r.getString(1); h.mail = r.getString(2); h.trNo = r.getLong(3); h.date = r.getDate(4).toString();
          h.from = r.getString(5); h.to = r.getString(6); h.seats = r.getInt(7); h.amount = r.getDouble(8); h.status = r.getString(9); h.refund = r.getDouble(10); l.add(h); }
      }
    }
    return l;
  }
  public List<HistoryBean> history(String mail) throws SQLException { return list("WHERE MAILID=? ORDER BY TRAVEL_DATE DESC", mail); }
  public List<HistoryBean> all() throws SQLException { return list("ORDER BY TRAVEL_DATE DESC"); }
  public HistoryBean get(String mail, String id) throws SQLException { List<HistoryBean> l = list("WHERE MAILID=? AND TRANSID=?", mail, id); return l.isEmpty() ? null : l.get(0); }

  /** {trains, customers, active bookings, revenue, refunds} */
  public double[] stats() throws SQLException {
    try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement(); ResultSet r = st.executeQuery(
      "SELECT (SELECT COUNT(*) FROM TRAIN),(SELECT COUNT(*) FROM CUSTOMER),(SELECT COUNT(*) FROM HISTORY WHERE STATUS='BOOKED'),"
      + "(SELECT COALESCE(SUM(AMOUNT),0) FROM HISTORY WHERE STATUS='BOOKED'),(SELECT COALESCE(SUM(REFUND),0) FROM HISTORY)")) {
      r.next(); double[] s = new double[5]; for (int i = 0; i < 5; i++) s[i] = r.getDouble(i + 1); return s;
    }
  }
  /** Top 5 routes by seats booked: {from, to, seats} */
  public List<String[]> popularRoutes() throws SQLException {
    List<String[]> l = new ArrayList<>();
    try (Connection c = DBUtil.getConnection(); Statement st = c.createStatement(); ResultSet r = st.executeQuery(
      "SELECT FROM_STN,TO_STN,SUM(SEATS) S FROM HISTORY WHERE STATUS='BOOKED' GROUP BY FROM_STN,TO_STN ORDER BY S DESC FETCH FIRST 5 ROWS ONLY")) {
      while (r.next()) l.add(new String[]{r.getString(1), r.getString(2), String.valueOf(r.getInt(3))});
    }
    return l;
  }
}
