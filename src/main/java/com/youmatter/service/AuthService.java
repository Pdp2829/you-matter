package com.youmatter.service;
import com.youmatter.dao.AppDao; import org.mindrot.jbcrypt.BCrypt; import java.sql.SQLException; import java.util.Map;
public class AuthService { private final AppDao dao=new AppDao(); public long register(String n,String e,String p,String a)throws SQLException{return dao.register(n,e,BCrypt.hashpw(p,BCrypt.gensalt(12)),a);} public Map<String,Object> login(String e,String p)throws SQLException{Map<String,Object>u=dao.user(e);return u!=null&&BCrypt.checkpw(p,(String)u.get("hash"))?u:null;} }
