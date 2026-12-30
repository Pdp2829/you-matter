package com.youmatter.config;
import java.sql.*;
public final class Db {
  public static Connection get() throws SQLException {
    String base=System.getProperty("catalina.base",".").replace('\\','/');
    String url=env("YM_DB_URL","jdbc:h2:"+base+"/data/youmatter;MODE=MySQL;DATABASE_TO_LOWER=TRUE");
    boolean h2=url.startsWith("jdbc:h2:");
    String d=h2?"org.h2.Driver":url.startsWith("jdbc:mariadb:")?"org.mariadb.jdbc.Driver":"com.mysql.cj.jdbc.Driver";
    try{Class.forName(d);}catch(ClassNotFoundException e){throw new SQLException("Database driver missing: "+d,e);}
    return DriverManager.getConnection(url,env("YM_DB_USER",h2?"sa":"root"),env("YM_DB_PASSWORD",""));
  }
  public static void init() throws Exception {
    try(Connection c=get();Statement s=c.createStatement();var in=Db.class.getResourceAsStream("/schema.sql")){
      for(String q:new String(in.readAllBytes(),"UTF-8").split(";"))
        if(!q.isBlank()&&!q.trim().startsWith("CREATE DATABASE")&&!q.trim().startsWith("USE "))s.execute(q);
    }
  }
  private static String env(String k,String d){String v=System.getenv(k);return v==null||v.isBlank()?d:v;}
}
