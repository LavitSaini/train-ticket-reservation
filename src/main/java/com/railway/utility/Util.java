package com.railway.utility;
import java.security.MessageDigest;
public class Util {
  public static String hash(String s) {
    try { StringBuilder sb = new StringBuilder();
      for (byte b : MessageDigest.getInstance("SHA-256").digest(s.getBytes("UTF-8"))) sb.append(String.format("%02x", b));
      return sb.toString();
    } catch (Exception e) { throw new RuntimeException(e); }
  }
  public static String esc(Object o) {
    return o == null ? "" : o.toString().replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#39;");
  }
  public static String p(javax.servlet.http.HttpServletRequest r, String n) { String v = r.getParameter(n); return v == null ? "" : v.trim(); }
}
