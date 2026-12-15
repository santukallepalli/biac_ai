package com.biac.vehicle.fleet.model;

public class MContractStaff {
	
	private int unitID;
	
	private String noOfSupervisingStaff;
	
	private String noOfWorkers;
	
	private String noOfContractDrivers;
	
	private String noOfContractVehicles;
	
	private String noOfTemporaryPassesObtainedFromUnit;
	
	private String remarks;
	
	private int contractorId;

	private int contractAgencyStaffId;
	
	private String shiftTimings;

	public MContractStaff(int unitID, String noOfSupervisingStaff, String noOfWorkers, String noOfContractDrivers,
			String noOfContractVehicles, String noOfTemporaryPassesObtainedFromUnit, String remarks, int contractorId,
			int contractAgencyStaffId, String shiftTimings) {
		super();
		this.unitID = unitID;
		this.noOfSupervisingStaff = noOfSupervisingStaff;
		this.noOfWorkers = noOfWorkers;
		this.noOfContractDrivers = noOfContractDrivers;
		this.noOfContractVehicles = noOfContractVehicles;
		this.noOfTemporaryPassesObtainedFromUnit = noOfTemporaryPassesObtainedFromUnit;
		this.remarks = remarks;
		this.contractorId = contractorId;
		this.contractAgencyStaffId = contractAgencyStaffId;
		this.shiftTimings = shiftTimings;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getNoOfSupervisingStaff() {
		return noOfSupervisingStaff;
	}

	public void setNoOfSupervisingStaff(String noOfSupervisingStaff) {
		this.noOfSupervisingStaff = noOfSupervisingStaff;
	}

	public String getNoOfWorkers() {
		return noOfWorkers;
	}

	public void setNoOfWorkers(String noOfWorkers) {
		this.noOfWorkers = noOfWorkers;
	}

	public String getNoOfContractDrivers() {
		return noOfContractDrivers;
	}

	public void setNoOfContractDrivers(String noOfContractDrivers) {
		this.noOfContractDrivers = noOfContractDrivers;
	}

	public String getNoOfContractVehicles() {
		return noOfContractVehicles;
	}

	public void setNoOfContractVehicles(String noOfContractVehicles) {
		this.noOfContractVehicles = noOfContractVehicles;
	}

	public String getNoOfTemporaryPassesObtainedFromUnit() {
		return noOfTemporaryPassesObtainedFromUnit;
	}

	public void setNoOfTemporaryPassesObtainedFromUnit(String noOfTemporaryPassesObtainedFromUnit) {
		this.noOfTemporaryPassesObtainedFromUnit = noOfTemporaryPassesObtainedFromUnit;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public int getContractorId() {
		return contractorId;
	}

	public void setContractorId(int contractorId) {
		this.contractorId = contractorId;
	}

	public int getContractAgencyStaffId() {
		return contractAgencyStaffId;
	}

	public void setContractAgencyStaffId(int contractAgencyStaffId) {
		this.contractAgencyStaffId = contractAgencyStaffId;
	}

	public String getShiftTimings() {
		return shiftTimings;
	}

	public void setShiftTimings(String shiftTimings) {
		this.shiftTimings = shiftTimings;
	}

				
	
		

}
