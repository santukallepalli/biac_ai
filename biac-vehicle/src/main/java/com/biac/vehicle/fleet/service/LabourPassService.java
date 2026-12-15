package com.biac.vehicle.fleet.service;

import java.util.List;

import com.biac.vehicle.fleet.entity.LabourPass;

public interface LabourPassService {

	
	LabourPass saveLabour(LabourPass labourPass);
	
    List<LabourPass> getAllLabourPass();
	
    LabourPass getLabourPassById(Long labourPassId);
	
    LabourPass editLabourPass(LabourPass labourPass);

	void photoUpload(Long labourPassId,String photourl);
	
	public void updateIsActiveAndRejectedRemarks(Long labourPassId,String status,String rejectedRemarks);
	
	public void submissionUpdate(Long labourPassId,String submission);
	
	public void updateStatusRemarks(Long labourPassId,String status,String remarks);
	
	List<LabourPass> getListByStatus(String status);
	
	List<LabourPass> getListBySubmission(String submission);
	
	List<LabourPass> getListByUnitId(int requestUnitId);
	
	List<LabourPass> getListByContractorId(int contractorId);
	
	List<LabourPass> getListByUnitIdAndStatus(int requestUnitId,String status);
	
	List<LabourPass> getListByUnitIdAndSubmission(int requestUnitId,String submission);
	
	
}
