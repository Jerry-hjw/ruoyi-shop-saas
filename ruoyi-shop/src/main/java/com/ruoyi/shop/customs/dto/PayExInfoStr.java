package com.ruoyi.shop.customs.dto;

import java.util.List;

public class PayExInfoStr {
	private String sessionID;
	private PayExchangeInfoHead payExchangeInfoHead;
	private List<PayExchangeInfoList> payExchangeInfoLists;
	private String serviceTime;
	private String certNo;
	private String signValue;
	public String getSessionID() {
		return sessionID;
	}
	public void setSessionID(String sessionID) {
		this.sessionID = sessionID;
	}
	public PayExchangeInfoHead getPayExchangeInfoHead() {
		return payExchangeInfoHead;
	}
	public void setPayExchangeInfoHead(PayExchangeInfoHead payExchangeInfoHead) {
		this.payExchangeInfoHead = payExchangeInfoHead;
	}
	
	public List<PayExchangeInfoList> getPayExchangeInfoLists() {
		return payExchangeInfoLists;
	}
	public void setPayExchangeInfoLists(List<PayExchangeInfoList> payExchangeInfoLists) {
		this.payExchangeInfoLists = payExchangeInfoLists;
	}
	public String getServiceTime() {
		return serviceTime;
	}
	public void setServiceTime(String serviceTime) {
		this.serviceTime = serviceTime;
	}
	public String getCertNo() {
		return certNo;
	}
	public void setCertNo(String certNo) {
		this.certNo = certNo;
	}
	public String getSignValue() {
		return signValue;
	}
	public void setSignValue(String signValue) {
		this.signValue = signValue;
	}
	
}
