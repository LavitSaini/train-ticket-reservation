package com.railway.servlets;
import java.io.IOException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException {
    HttpSession s = rq.getSession(false); if (s != null) s.invalidate(); rs.sendRedirect(rq.getContextPath() + "/login");
  }
}
