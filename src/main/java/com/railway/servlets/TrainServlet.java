package com.railway.servlets;
import com.railway.beans.*; import com.railway.service.TrainService; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import java.util.List; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
@WebServlet({"/trains", "/search", "/availability"})
public class TrainServlet extends HttpServlet {
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    UserBean u = Layout.require(rq, rs, null); if (u == null) return;
    String p = rq.getServletPath(); StringBuilder b = new StringBuilder(); TrainService ts = new TrainService();
    try {
      if (p.equals("/trains")) {
        String q = Util.p(rq, "q");
        b.append("<h4>Running Trains</h4><form class='row g-2 mb-3'><div class='col'><input name='q' value='" + Util.esc(q) + "' class='form-control' placeholder='Filter by train no, name or station'></div><div class='col-auto'><button class='btn btn-primary'>Filter</button></div></form>");
        List<TrainBean> l = q.isEmpty() ? ts.all() : ts.search(q);
        b.append(l.isEmpty() ? Layout.alert("warning", "No trains found.") : Layout.trainTable(l, "USER".equals(u.role)));
      } else if (p.equals("/search")) {
        b.append("<h4>Search Trains / Fare Enquiry</h4><form class='row g-2 mb-3'><div class='col'><input name='from' class='form-control' placeholder='From station' required></div>"
          + "<div class='col'><input name='to' class='form-control' placeholder='To station' required></div><div class='col-auto'><button class='btn btn-primary'>Get Trains &amp; Fare</button></div></form>");
        String f = Util.p(rq, "from"), t = Util.p(rq, "to");
        if (!f.isEmpty() && !t.isEmpty()) { List<TrainBean> l = ts.between(f, t);
          b.append(l.isEmpty() ? Layout.alert("warning", "No trains between " + f + " and " + t + ".") : Layout.trainTable(l, false)); }
      } else {
        b.append("<h4>Seat Availability</h4><form class='row g-2 mb-3'><div class='col'><input name='no' type='number' class='form-control' placeholder='Train number' required></div><div class='col-auto'><button class='btn btn-primary'>Check</button></div></form>");
        String no = Util.p(rq, "no");
        if (!no.isEmpty()) { try { TrainBean t = ts.find(Long.parseLong(no));
            b.append(t == null ? Layout.alert("warning", "Train not found.") : "<div class='alert alert-info'>Available seats: <b>" + t.seats + "</b></div>" + Layout.trainTable(java.util.Collections.singletonList(t), false));
          } catch (NumberFormatException e) { b.append(Layout.alert("danger", "Invalid train number.")); } }
      }
    } catch (SQLException e) { throw new ServletException(e); }
    Layout.page(rq, rs, "Trains", b.toString());
  }
}
