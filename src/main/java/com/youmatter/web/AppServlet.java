package com.youmatter.web;
import com.youmatter.dao.AppDao; import com.youmatter.service.AuthService; import jakarta.servlet.*; import jakarta.servlet.annotation.*; import jakarta.servlet.http.*; import java.io.IOException; import java.util.*;
@WebServlet(urlPatterns={"/app/*"}) public class AppServlet extends HttpServlet{
 private final AppDao dao=new AppDao(); private final AuthService auth=new AuthService();
 protected void doGet(HttpServletRequest q,HttpServletResponse s)throws ServletException,IOException{String p=q.getPathInfo();if(p==null||p.equals("/")){s.sendRedirect(q.getContextPath()+"/app/dashboard");return;}if(p.equals("/logout")){q.getSession().invalidate();s.sendRedirect(q.getContextPath()+"/");return;}HttpSession h=q.getSession();if(h.getAttribute("user")==null){s.sendRedirect(q.getContextPath()+"/");return;}try{long uid=(long)((Map)h.getAttribute("user")).get("id");q.setAttribute("joined",dao.list("SELECT group_id id FROM group_members WHERE user_id=?",uid).stream().map(m->m.get("id")).toList());q.setAttribute("registered",dao.list("SELECT activity_id id FROM activity_participants WHERE user_id=?",uid).stream().map(m->m.get("id")).toList());q.setAttribute("moods",dao.moods(uid));q.setAttribute("interests",dao.interests());q.setAttribute("groups",dao.groups());q.setAttribute("activities",dao.activities());q.setAttribute("contacts",dao.contacts(uid));q.setAttribute("journeys",dao.journeys(uid));String view=switch(p){case "/wellbeing"->"wellbeing";case "/connect"->"connect";case "/safety"->"safety";case "/scanner"->"scanner";default->"dashboard";};q.getRequestDispatcher("/WEB-INF/views/"+view+".jsp").forward(q,s);}catch(Exception e){throw new ServletException(e);}}
 public void init()throws ServletException{try{com.youmatter.config.Db.init();}catch(Exception e){throw new ServletException("Database setup failed",e);}}
 protected void doPost(HttpServletRequest q,HttpServletResponse s)throws ServletException,IOException{
  q.setCharacterEncoding("UTF-8");HttpSession h=q.getSession();String ctx=q.getContextPath(),action=f(q,"action"),origin=q.getHeader("Origin");
  if(origin!=null&&!origin.endsWith("//"+q.getHeader("Host"))){s.sendError(403);return;}
  boolean open=action.equals("login")||action.equals("register");
  Map u=(Map)h.getAttribute("user");if(!open&&u==null){s.sendRedirect(ctx+"/");return;}
  String back=f(q,"returnTo");if(!back.matches("wellbeing|connect|safety"))back="dashboard";
  String to=open?ctx+"/#signin":ctx+"/app/"+back;
  try{
   if(action.equals("login")){u=auth.login(f(q,"email").toLowerCase(),f(q,"password"));need(u!=null,"Email or password did not match.");u.remove("hash");q.changeSessionId();h.setAttribute("user",u);to=ctx+"/app/dashboard";}
   else if(action.equals("register")){String e=f(q,"email").toLowerCase(),pw=f(q,"password");need(!f(q,"name").isEmpty()&&e.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+"),"Enter your name and a valid email.");need(pw.length()>=8&&pw.length()<=72,"Password must be 8 to 72 characters.");need(dao.user(e)==null,"That email is already registered. Please sign in.");auth.register(f(q,"name"),e,pw,f(q,"age"));h.setAttribute("notice","Account created. You can now sign in.");}
   else{long uid=(long)u.get("id");switch(action){
    case "mood"->{need(f(q,"mood").matches("Happy|Good|Okay|Low|Very Low"),"Choose a mood.");dao.mood(uid,f(q,"mood"),f(q,"note"));}
    case "join"->dao.join(uid,id(q,"id"));
    case "activity"->dao.registerActivity(uid,id(q,"id"));
    case "contact"->{need(!f(q,"name").isEmpty()&&f(q,"phone").matches("[0-9+()\\- ]{3,20}"),"Enter a name and a valid phone number.");dao.contact(uid,f(q,"name"),f(q,"phone"),f(q,"relationship"));}
    case "deleteContact"->dao.run("DELETE FROM trusted_contacts WHERE id=? AND user_id=?",id(q,"id"),uid);
    case "journey"->{need(!f(q,"destination").isEmpty()&&java.time.LocalDateTime.parse(f(q,"eta")).isAfter(java.time.LocalDateTime.now()),"Enter a destination and a future arrival time.");long c=id(q,"contact");need(c==0||!dao.list("SELECT id FROM trusted_contacts WHERE id=? AND user_id=?",c,uid).isEmpty(),"Unknown contact.");dao.journey(uid,f(q,"destination"),f(q,"eta"),c);}
    case "arrive"->dao.run("UPDATE journeys SET status='ARRIVED',arrived_at=CURRENT_TIMESTAMP WHERE id=? AND user_id=?",id(q,"id"),uid);
    case "checkin"->dao.run("INSERT INTO journey_checkins(journey_id,note) SELECT id,'Safe so far' FROM journeys WHERE id=? AND user_id=?",id(q,"id"),uid);
    default->need(false,"Unknown action.");}
    h.setAttribute("notice","Saved.");}
  }catch(IllegalArgumentException e){h.setAttribute("error",e.getMessage());}
  catch(Exception e){log("POST failed",e);h.setAttribute("error","That action could not be completed. Check your input.");}
  s.sendRedirect(to);}
 static String f(HttpServletRequest q,String n){String v=q.getParameter(n);return v==null?"":v.trim();}
 static long id(HttpServletRequest q,String n){return Long.parseLong(f(q,n));}
 static void need(boolean ok,String m){if(!ok)throw new IllegalArgumentException(m);}
}
