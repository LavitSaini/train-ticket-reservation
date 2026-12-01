package com.railway.servlets;
import com.railway.beans.UserBean; import com.railway.service.UserService; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
import static com.railway.utility.Util.esc;
@WebServlet({"/profile", "/password"})
public class ProfileServlet extends HttpServlet {
  private void show(HttpServletRequest rq, HttpServletResponse rs, UserBean u, String msg) throws IOException {
    String body = rq.getServletPath().equals("/profile")
      ? "<h4>My Profile</h4><form method='post'><input class='form-control mb-2' value='" + esc(u.mail) + "' disabled>"
        + "<input name='fname' class='form-control mb-2' value='" + esc(u.fname) + "' required><input name='lname' class='form-control mb-2' value='" + esc(u.lname) + "'>"
        + "<input name='addr' class='form-control mb-2' value='" + esc(u.addr) + "'><input name='phno' pattern='[0-9]{10}' class='form-control mb-2' value='" + u.phno + "' required><button class='btn btn-primary'>Update Profile</button></form>"
      : "<h4>Change Password</h4><form method='post'><input name='old' type='password' class='form-control mb-2' placeholder='Old password' required>"
        + "<input name='new' type='password' minlength='6' class='form-control mb-2' placeholder='New password' required><button class='btn btn-primary'>Change Password</button></form>";
    Layout.page(rq, rs, "Profile", msg + body);
  }
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
    UserBean u = Layout.require(rq, rs, "USER"); if (u != null) show(rq, rs, u, "");
  }
  protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    UserBean u = Layout.require(rq, rs, "USER"); if (u == null) return;
    try {
      UserService us = new UserService(); String msg;
      if (rq.getServletPath().equals("/profile")) {
        u.fname = Util.p(rq, "fname"); u.lname = Util.p(rq, "lname"); u.addr = Util.p(rq, "addr"); u.phno = Long.parseLong(Util.p(rq, "phno"));
        msg = us.updateProfile(u) ? Layout.alert("success", "Profile updated.") : Layout.alert("danger", "Update failed.");
      } else msg = us.changePassword(u.mail, rq.getParameter("old"), rq.getParameter("new")) ? Layout.alert("success", "Password changed.") : Layout.alert("danger", "Old password is incorrect.");
      show(rq, rs, u, msg);
    } catch (NumberFormatException e) { show(rq, rs, u, Layout.alert("danger", "Invalid phone number."));
    } catch (SQLException e) { throw new ServletException(e); }
  }
}
