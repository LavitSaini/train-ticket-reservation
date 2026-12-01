package com.railway.servlets;
import com.railway.beans.*; import com.railway.service.TrainService; import com.railway.utility.*; import java.io.IOException; import java.sql.SQLException; import javax.servlet.ServletException; import javax.servlet.annotation.WebServlet; import javax.servlet.http.*;
import static com.railway.utility.Util.esc;
@WebServlet({"/admin/add", "/admin/update", "/admin/cancel"})
public class AdminServlet extends HttpServlet {
  private static String in(String n, String ph, Object v, String type) { return "<input name='" + n + "' type='" + type + "' class='form-control form-control-sm' placeholder='" + ph + "' value='" + esc(v) + "' required>"; }
  private void show(HttpServletRequest rq, HttpServletResponse rs, String msg) throws IOException, ServletException {
    String p = rq.getServletPath(); StringBuilder b = new StringBuilder(msg);
    try {
      if (p.equals("/admin/add")) {
        b.append("<h4>Add Train</h4><form method='post' class='card card-body'>");
        for (String[] f : new String[][]{{"trNo","Train number","number"},{"name","Train name","text"},{"from","From station","text"},{"to","To station","text"},{"seats","Seats available","number"},{"fare","Fare (INR)","number"}})
          b.append("<div class='mb-2'>").append(in(f[0], f[1], "", f[2])).append("</div>");
        b.append("<button class='btn btn-primary'>Add Train</button></form>");
      } else {
        boolean upd = p.equals("/admin/update");
        b.append("<h4>").append(upd ? "Update Train Details" : "Cancel (Remove) Train").append("</h4><div class='table-responsive'><table class='table bg-white'>");
        for (TrainBean t : new TrainService().all()) {
          b.append("<tr><form method='post'><input type='hidden' name='trNo' value='").append(t.trNo).append("'><td>").append(t.trNo).append("</td>");
          if (upd) b.append("<td>").append(in("name","Name",t.name,"text")).append("</td><td>").append(in("from","From",t.from,"text")).append("</td><td>").append(in("to","To",t.to,"text"))
              .append("</td><td>").append(in("seats","Seats",t.seats,"number")).append("</td><td>").append(in("fare","Fare",t.fare,"number")).append("</td><td><button class='btn btn-sm btn-primary'>Update</button></td>");
          else b.append("<td>").append(esc(t.name)).append("</td><td>").append(esc(t.from)).append(" &rarr; ").append(esc(t.to)).append("</td><td><button class='btn btn-sm btn-danger' onclick=\"return confirm('Cancel this train?')\">Cancel Train</button></td>");
          b.append("</form></tr>");
        }
        b.append("</table></div>");
      }
    } catch (SQLException e) { throw new ServletException(e); }
    Layout.page(rq, rs, "Admin", b.toString());
  }
  protected void doGet(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    if (Layout.require(rq, rs, "ADMIN") != null) show(rq, rs, "");
  }
  protected void doPost(HttpServletRequest rq, HttpServletResponse rs) throws IOException, ServletException {
    if (Layout.require(rq, rs, "ADMIN") == null) return;
    String p = rq.getServletPath(); TrainService ts = new TrainService();
    try {
      long no = Long.parseLong(Util.p(rq, "trNo")); String msg; boolean ok;
      if (p.equals("/admin/cancel")) { ok = ts.delete(no); msg = ok ? "Train " + no + " cancelled." : "Train not found or has bookings."; }
      else {
        TrainBean t = new TrainBean(no, Util.p(rq, "name"), Util.p(rq, "from"), Util.p(rq, "to"), Integer.parseInt(Util.p(rq, "seats")), Double.parseDouble(Util.p(rq, "fare")));
        ok = p.equals("/admin/add") ? ts.add(t) : ts.update(t);
        msg = ok ? "Train saved successfully." : "Could not save (train number may already exist).";
      }
      show(rq, rs, Layout.alert(ok ? "success" : "danger", msg));
    } catch (NumberFormatException e) { show(rq, rs, Layout.alert("danger", "Invalid numeric input."));
    } catch (SQLException e) { show(rq, rs, Layout.alert("danger", "Database error: " + e.getMessage())); }
  }
}
