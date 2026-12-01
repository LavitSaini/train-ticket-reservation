package com.railway.servlets;
import com.railway.beans.UserBean; import com.railway.service.BookingService; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import java.util.List; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
@WebServlet("/home")
public class HomeServlet extends HttpServlet {
  static String statsHtml(BookingService bs) throws SQLException {
    double[] s = bs.stats(); String[] n = {"Trains", "Customers", "Active bookings", "Revenue (INR)", "Refunded (INR)"};
    StringBuilder b = new StringBuilder("<div class='row g-2 mb-3'>");
    for (int i = 0; i < 5; i++) b.append("<div class='col-6 col-md'><div class='card text-center'><div class='card-body p-2'><div class='fs-4 fw-bold'>").append(i < 3 ? String.valueOf((long) s[i]) : String.valueOf(s[i])).append("</div><small>").append(n[i]).append("</small></div></div></div>");
    b.append("</div><h6>Popular routes (seats booked)</h6><ul class='list-group mb-3'>");
    List<String[]> r = bs.popularRoutes();
    for (String[] x : r) b.append("<li class='list-group-item d-flex justify-content-between'>").append(Util.esc(x[0])).append(" &rarr; ").append(Util.esc(x[1])).append("<span class='badge bg-primary'>").append(x[2]).append("</span></li>");
    if (r.isEmpty()) b.append("<li class='list-group-item'>No bookings yet.</li>");
    return b.append("</ul>").toString();
  }
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    UserBean u = Layout.require(rq, rs, null); if (u == null) return;
    boolean admin = "ADMIN".equals(u.role);
    try {
      String t = admin ? "Dashboard overview" : "Check train details, seat availability and fares, book tickets, and manage your bookings from the side menu.";
      Layout.page(rq, rs, "Home", "<div class='card mb-3'><div class='card-body'><h4>Hello " + Util.esc(u.fname) + "! Welcome.</h4><p class='mb-0'>" + t + "</p></div></div>" + (admin ? statsHtml(new BookingService()) : ""));
    } catch (SQLException e) { throw new ServletException(e); }
  }
}
