package com.railway.servlets;
import com.railway.beans.*; import com.railway.service.*; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import java.util.List; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
@WebServlet({"/book", "/history", "/cancel"})
public class BookServlet extends HttpServlet {
  /** Shared history table; user view has Ticket/Cancel actions, admin view shows the customer id. */
  public static String historyTable(List<HistoryBean> l, boolean userView) {
    StringBuilder b = new StringBuilder("<div class='table-responsive'><table class='table table-bordered bg-white table-sm'><thead><tr><th>Transaction Id</th>" + (userView ? "" : "<th>Customer</th>")
      + "<th>Train</th><th>Date</th><th>From</th><th>To</th><th>Seats</th><th>Amount</th><th>Status</th>" + (userView ? "<th>Actions</th>" : "<th>Refund</th>") + "</tr></thead><tbody>");
    for (HistoryBean h : l) {
      boolean ok = "BOOKED".equals(h.status);
      b.append("<tr><td><small>").append(h.transId).append("</small></td>").append(userView ? "" : "<td>" + Util.esc(h.mail) + "</td>").append("<td>").append(h.trNo).append("</td><td>").append(h.date)
       .append("</td><td>").append(Util.esc(h.from)).append("</td><td>").append(Util.esc(h.to)).append("</td><td>").append(h.seats).append("</td><td>").append(h.amount)
       .append("</td><td><span class='badge bg-").append(ok ? "success" : "secondary").append("'>").append(h.status).append("</span></td><td>");
      if (userView) { b.append("<a class='btn btn-sm btn-outline-primary' href='ticket?id=").append(h.transId).append("'>E-Ticket</a> ");
        if (ok) b.append("<form method='post' action='cancel' class='d-inline' onsubmit=\"return confirm('Cancel this ticket? Refund: 100% if 3+ days before journey, 50% if 1-2 days.')\"><input type='hidden' name='id' value='")
          .append(h.transId).append("'><button class='btn btn-sm btn-outline-danger'>Cancel</button></form>"); else b.append("Refunded: ").append(h.refund); }
      else b.append(h.refund);
      b.append("</td></tr>");
    }
    if (l.isEmpty()) b.append("<tr><td colspan='10' class='text-center'>No bookings.</td></tr>");
    return b.append("</tbody></table></div>").toString();
  }
  private void showTrains(HttpServletRequest rq, HttpServletResponse rs, String msg) throws IOException, ServletException {
    try { Layout.page(rq, rs, "Book Tickets", msg + "<h4>Book Tickets</h4>" + Layout.trainTable(new TrainService().all(), true)); }
    catch (SQLException e) { throw new ServletException(e); }
  }
  private void showHistory(HttpServletRequest rq, HttpServletResponse rs, UserBean u, String msg) throws IOException, ServletException {
    try { Layout.page(rq, rs, "History", msg + "<h4>Ticket Booking History</h4>" + historyTable(new BookingService().history(u.mail), true)); }
    catch (SQLException e) { throw new ServletException(e); }
  }
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    UserBean u = Layout.require(rq, rs, "USER"); if (u == null) return;
    if (rq.getServletPath().equals("/book")) showTrains(rq, rs, ""); else showHistory(rq, rs, u, "");
  }
  protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    UserBean u = Layout.require(rq, rs, "USER"); if (u == null) return;
    try {
      if (rq.getServletPath().equals("/cancel")) {
        double refund = new BookingService().cancel(u.mail, Util.p(rq, "id"));
        showHistory(rq, rs, u, Layout.alert("success", "Ticket cancelled. Refund amount: INR " + refund + ". Seats released."));
        return;
      }
      String id = new BookingService().book(u.mail, Long.parseLong(Util.p(rq, "trNo")), Util.p(rq, "date"), Integer.parseInt(Util.p(rq, "seats")));
      showTrains(rq, rs, Layout.alert("success", "Booking confirmed! Transaction id: " + id) + "<a class='btn btn-sm btn-outline-primary mb-3' href='ticket?id=" + id + "'>View E-Ticket</a>");
    } catch (TrainException e) {
      if (rq.getServletPath().equals("/cancel")) showHistory(rq, rs, u, Layout.alert("danger", e.getMessage())); else showTrains(rq, rs, Layout.alert("danger", e.getMessage()));
    } catch (NumberFormatException e) { showTrains(rq, rs, Layout.alert("danger", "Invalid input."));
    } catch (SQLException e) { throw new ServletException(e); }
  }
}
