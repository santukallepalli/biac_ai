package com.biac.vehicle.fleet.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.biac.vehicle.fleet.entity.LabourPass;
import com.biac.vehicle.fleet.repository.LabourPassRepository;

@Service
public class LabourPassServiceImpl implements LabourPassService {

	@Autowired
	private LabourPassRepository  labourPassRepos;
	
	
	@Override
	public LabourPass saveLabour(LabourPass labourPass) {
		
		return labourPassRepos.save(labourPass);
	}

	@Override
	public List<LabourPass> getAllLabourPass() {
		
		return labourPassRepos.findAll();
	}

	@Override
	public LabourPass getLabourPassById(Long labourPassId) {
		
		return labourPassRepos.findById(labourPassId).orElse(null);
	}

	@Override
	public LabourPass editLabourPass(LabourPass labourPass) {
		
		return labourPassRepos.save(labourPass);
	}

	@Override
	public void photoUpload(Long labourPassId, String photourl) {
		labourPassRepos.uploadPhoto(labourPassId, photourl);
		
	}

	@Override
	public void updateIsActiveAndRejectedRemarks(Long labourPassId, String status, String rejectedRemarks) {
		labourPassRepos.isActiveAndRemarksById(labourPassId, status, rejectedRemarks);		
	}

	@Override
	public void submissionUpdate(Long labourPassId, String submission) {
		labourPassRepos.updateSubmission(labourPassId, submission);
		
	}

	@Override
	public void updateStatusRemarks(Long labourPassId, String status, String remarks) {
		labourPassRepos.statusRemarksById(labourPassId, status, remarks);
		
	}

	@Override
	public List<LabourPass> getListByStatus(String status) {
		
		return labourPassRepos.getAllDetailsByStatus(status);
	}

	@Override
	public List<LabourPass> getListBySubmission(String submission) {
		
		return labourPassRepos.getAllDetailsBySubmission(submission);
	}

	@Override
	public List<LabourPass> getListByUnitId(int requestUnitId) {
		
		return labourPassRepos.getByUnitId(requestUnitId);
	}

	@Override
	public List<LabourPass> getListByContractorId(int contractorId) {
		
		return labourPassRepos.getByContractorId(contractorId);
	}

	@Override
	public List<LabourPass> getListByUnitIdAndStatus(int requestUnitId, String status) {
		
		return labourPassRepos.getByUnitIdStatus(requestUnitId, status);
	}

	@Override
	public List<LabourPass> getListByUnitIdAndSubmission(int requestUnitId, String submission) {
		
		return labourPassRepos.getByUnitIdSubmission(requestUnitId, submission);
	}

}
