package com.railway.servlets;
import com.railway.beans.UserBean; import com.railway.service.UserService; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
@WebServlet("/register")
public class RegisterServlet extends HttpServlet {
  static String form(String msg) {
    return (msg == null ? "" : msg) + "<div class='card'><div class='card-body'><h4>New User Registration</h4><form method='post'>"
      + "<input name='mail' type='email' class='form-control mb-2' placeholder='E-mail id (used as username)' required>"
      + "<input name='pw' type='password' class='form-control mb-2' placeholder='Password' minlength='6' required>"
      + "<input name='fname' class='form-control mb-2' placeholder='First name' required><input name='lname' class='form-control mb-2' placeholder='Last name'>"
      + "<input name='addr' class='form-control mb-2' placeholder='Address'><input name='phno' pattern='[0-9]{10}' class='form-control mb-2' placeholder='Phone no (10 digits)' required>"
      + "<button class='btn btn-primary'>Register</button> <a href='login' class='btn btn-link'>Back to login</a></form></div></div>";
  }
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException { Layout.page(rq, rs, "Register", form(null)); }
  protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    UserBean u = new UserBean(); u.mail = Util.p(rq, "mail"); u.fname = Util.p(rq, "fname"); u.lname = Util.p(rq, "lname"); u.addr = Util.p(rq, "addr");
    try {
      u.phno = Long.parseLong(Util.p(rq, "phno"));
      if (new UserService().register(u, rq.getParameter("pw"))) Layout.page(rq, rs, "Registered", Layout.alert("success", "Registration successful. Please log in.") + "<a href='login' class='btn btn-primary'>Login</a>");
      else Layout.page(rq, rs, "Register", form(Layout.alert("danger", "This e-mail id is already registered.")));
    } catch (NumberFormatException e) { Layout.page(rq, rs, "Register", form(Layout.alert("danger", "Invalid phone number.")));
    } catch (SQLException e) { throw new ServletException(e); }
  }
}
