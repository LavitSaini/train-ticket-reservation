package com.railway.servlets;
import com.railway.beans.*; import com.railway.service.BookingService; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
import static com.railway.utility.Util.esc;
@WebServlet("/ticket")
public class TicketServlet extends HttpServlet {
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    UserBean u = Layout.require(rq, rs, "USER"); if (u == null) return;
    try {
      HistoryBean h = new BookingService().get(u.mail, Util.p(rq, "id"));
      if (h == null) { Layout.page(rq, rs, "E-Ticket", Layout.alert("danger", "Ticket not found.")); return; }
      Layout.page(rq, rs, "E-Ticket", "<style>@media print{nav,.list-group,.no-print{display:none!important}.col-md-9{width:100%}}</style>"
        + "<div class='card border-primary'><div class='card-header bg-primary text-white'>E-TICKET &mdash; " + h.status + "</div><div class='card-body'><table class='table table-borderless mb-0'>"
        + "<tr><th>Transaction / PNR</th><td>" + h.transId + "</td></tr><tr><th>Passenger</th><td>" + esc(u.fname) + " " + esc(u.lname) + " (" + esc(u.mail) + ")</td></tr>"
        + "<tr><th>Train</th><td>" + h.trNo + "</td></tr><tr><th>Route</th><td>" + esc(h.from) + " &rarr; " + esc(h.to) + "</td></tr>"
        + "<tr><th>Journey date</th><td>" + h.date + "</td></tr><tr><th>Seats</th><td>" + h.seats + "</td></tr><tr><th>Amount paid</th><td>INR " + h.amount + "</td></tr>"
        + ("BOOKED".equals(h.status) ? "" : "<tr><th>Refund</th><td>INR " + h.refund + "</td></tr>") + "</table></div></div>"
        + "<button class='btn btn-primary mt-3 no-print' onclick='window.print()'>Print Ticket</button> <a class='btn btn-link mt-3 no-print' href='history'>Back to history</a>");
    } catch (SQLException e) { throw new ServletException(e); }
  }
}
