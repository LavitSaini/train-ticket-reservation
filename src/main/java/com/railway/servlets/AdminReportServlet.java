package com.railway.servlets;
import com.railway.service.BookingService; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
@WebServlet("/admin/bookings")
public class AdminReportServlet extends HttpServlet {
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    if (Layout.require(rq, rs, "ADMIN") == null) return;
    try {
      BookingService bs = new BookingService();
      Layout.page(rq, rs, "Bookings", "<h4>Reports</h4>" + HomeServlet.statsHtml(bs) + "<h4 class='mt-4'>All Bookings</h4>" + BookServlet.historyTable(bs.all(), false));
    } catch (SQLException e) { throw new ServletException(e); }
  }
}
