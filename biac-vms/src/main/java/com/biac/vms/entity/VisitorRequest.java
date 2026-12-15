package com.biac.vms.entity;

import java.util.Date;
import java.util.List;

public class VisitorRequest {

	private Visitor visitor;
	private VisitingDetails visitingDetails;
	private VisitingSchedule visitingSchedule;
	private List<AdditionalVisitor> additionalVisitor; 
	private String status;
	private Date fromDate;
	private Date toDate;
	private int unitID;
	
	
	
	
	
	public List<AdditionalVisitor> getAdditionalVisitor() {
		return additionalVisitor;
	}
	public void setAdditionalVisitor(List<AdditionalVisitor> additionalVisitor) {
		this.additionalVisitor = additionalVisitor;
	}
	public Visitor getVisitor() {
		return visitor;
	}
	public void setVisitor(Visitor visitor) {
		this.visitor = visitor;
	}
	public VisitingDetails getVisitingDetails() {
		return visitingDetails;
	}
	public void setVisitingDetails(VisitingDetails visitingDetails) {
		this.visitingDetails = visitingDetails;
	}
	public VisitingSchedule getVisitingSchedule() {
		return visitingSchedule;
	}
	public void setVisitingSchedule(VisitingSchedule visitingSchedule) {
		this.visitingSchedule = visitingSchedule;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	public Date getFromDate() {
		return fromDate;
	}
	public void setFromDate(Date fromDate) {
		this.fromDate = fromDate;
	}
	public Date getToDate() {
		return toDate;
	}
	public void setToDate(Date toDate) {
		this.toDate = toDate;
	}
	
	public int getUnitID() {
		return unitID;
	}
	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}
	
}
