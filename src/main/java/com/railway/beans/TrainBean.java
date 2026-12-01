package com.railway.beans;
public class TrainBean {
  public long trNo; public String name, from, to; public int seats; public double fare;
  public TrainBean() {}
  public TrainBean(long trNo,String name,String from,String to,int seats,double fare){this.trNo=trNo;this.name=name;this.from=from;this.to=to;this.seats=seats;this.fare=fare;}
}
