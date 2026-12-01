package com.railway.utility;
import com.railway.beans.*; import java.io.IOException; import java.util.List; import javax.servlet.http.*;
import static com.railway.utility.Util.esc;
public class Layout {
  public static UserBean user(HttpServletRequest r) { HttpSession s = r.getSession(false); return s == null ? null : (UserBean) s.getAttribute("user"); }
  /** Returns the logged-in user (optionally of a given role) or redirects to login and returns null. */
  public static UserBean require(HttpServletRequest rq, HttpServletResponse rs, String role) throws IOException {
    UserBean u = user(rq);
    if (u == null || (role != null && !role.equals(u.role))) { rs.sendRedirect(rq.getContextPath() + "/login"); return null; }
    return u;
  }
  public static String alert(String type, String msg) { return "<div class='alert alert-" + type + "'>" + esc(msg) + "</div>"; }
  public static void page(HttpServletRequest rq, HttpServletResponse rs, String title, String body) throws IOException {
    rs.setContentType("text/html;charset=UTF-8");
    UserBean u = user(rq); String c = rq.getContextPath();
    String[][] items = u == null ? new String[0][] : "ADMIN".equals(u.role)
      ? new String[][]{{"home","Home"},{"trains","View Trains"},{"admin/add","Add Train"},{"admin/update","Update Train"},{"admin/cancel","Cancel Train"},{"admin/bookings","Bookings & Reports"},{"logout","Logout"}}
      : new String[][]{{"home","Home"},{"trains","View Trains"},{"search","Search / Fare Enquiry"},{"availability","Availability"},{"book","Book Tickets"},{"history","Booking History"},{"profile","Profile"},{"password","Change Password"},{"logout","Logout"}};
    StringBuilder m = new StringBuilder();
    for (String[] i : items) m.append("<a class='list-group-item list-group-item-action' href='").append(c).append('/').append(i[0]).append("'>").append(i[1]).append("</a>");
    String side = u == null ? "" : "<div class='col-md-3 mb-3'><div class='list-group'>" + m + "</div></div>";
    rs.getWriter().write("<!DOCTYPE html><html><head><meta charset='UTF-8'><meta name='viewport' content='width=device-width,initial-scale=1'><title>" + esc(title)
      + "</title><link rel='stylesheet' href='https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css'></head><body class='bg-light'>"
      + "<nav class='navbar navbar-dark bg-primary mb-4'><div class='container'><span class='navbar-brand'>Train Ticket Reservation System</span>"
      + (u == null ? "" : "<span class='navbar-text text-white'>" + esc(u.fname) + " (" + u.role + ")</span>") + "</div></nav>"
      + "<div class='container'><div class='row'>" + side + "<div class='" + (u == null ? "col-md-6 mx-auto" : "col-md-9") + "'>" + body + "</div></div></div></body></html>");
  }
  public static String trainTable(List<TrainBean> l, boolean bookable) {
    StringBuilder b = new StringBuilder("<div class='table-responsive'><table class='table table-bordered table-striped bg-white'><thead><tr><th>Train No</th><th>Name</th><th>From</th><th>To</th><th>Seats</th><th>Fare (INR)</th>"
      + (bookable ? "<th>Book</th>" : "") + "</tr></thead><tbody>");
    for (TrainBean t : l) {
      b.append("<tr><td>").append(t.trNo).append("</td><td>").append(esc(t.name)).append("</td><td>").append(esc(t.from)).append("</td><td>").append(esc(t.to))
       .append("</td><td>").append(t.seats).append("</td><td>").append(t.fare).append("</td>");
      if (bookable) b.append("<td><form method='post' action='book' class='d-flex gap-1'><input type='hidden' name='trNo' value='").append(t.trNo)
        .append("'><input type='date' name='date' required class='form-control form-control-sm'><input type='number' name='seats' min='1' max='").append(t.seats)
        .append("' value='1' required class='form-control form-control-sm' style='width:70px'><button class='btn btn-sm btn-success'>Pay &amp; Book</button></form></td>");
      b.append("</tr>");
    }
    return b.append("</tbody></table></div>").toString();
  }
}
