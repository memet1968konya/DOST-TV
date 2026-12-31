package com.flextv.livestore.models;
import java.util.*;
public class AppInfoModel {
 List<UrlModel> data=new ArrayList<>();
 public List<UrlModel> getResult(){return data;}
 public void setResult(List<UrlModel> rows){data=rows;}
 public static class UrlModel {
  String name,url,id;
  public void setName(String s){name=s;} public String getName(){return name;}
  public void setUrl(String s){url=s;} public String getUrl(){return url;}
  public void setId(String s){id=s;} public String getId(){return id;}
 }
}
