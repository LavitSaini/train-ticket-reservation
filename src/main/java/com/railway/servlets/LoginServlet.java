package com.railway.servlets;
import com.railway.beans.UserBean; import com.railway.service.UserService; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
  static String form(String msg) {
    return (msg == null ? "" : Layout.alert("danger", msg)) + "<div class='card'><div class='card-body'><h4>Login</h4><form method='post'>"
      + "<select name='role' class='form-select mb-2'><option value='user'>Login as User</option><option value='admin'>Login as Admin</option></select>"
      + "<input name='mail' type='email' class='form-control mb-2' placeholder='E-mail id' required>"
      + "<input name='pw' type='password' class='form-control mb-2' placeholder='Password' required>"
      + "<button class='btn btn-primary'>Login</button> <a href='register' class='btn btn-link'>New user? Register</a></form></div></div>";
  }
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException { Layout.page(rq, rs, "Login", form(null)); }
  protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    try {
      UserBean u = new UserService().login(Util.p(rq, "mail"), rq.getParameter("pw"), "admin".equals(rq.getParameter("role")));
      if (u == null) { Layout.page(rq, rs, "Login", form("Invalid e-mail id or password.")); return; }
      rq.getSession().invalidate(); rq.getSession(true).setAttribute("user", u);
      rs.sendRedirect(rq.getContextPath() + "/home");
    } catch (SQLException e) { throw new ServletException(e); }
  }
}
