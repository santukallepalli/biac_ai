package com.biac.vehicle.fleet.entity;

import java.io.Serializable;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;

import com.biac.vehicle.fleet.model.MContractStaff;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@SqlResultSetMappings({
	   
	 @SqlResultSetMapping(
	            name = "MContractStaffmapping",
	            classes = @ConstructorResult(
	                    targetClass = MContractStaff.class,
	                    columns = {
	                    		 @ColumnResult(name = "unitID",type = Integer.class),
	                        @ColumnResult(name = "noOfSupervisingStaff",type = String.class),
	                        @ColumnResult(name = "noOfWorkers",type = String.class),
	                        @ColumnResult(name = "noOfContractDrivers",type = String.class),
	                        @ColumnResult(name = "noOfContractVehicles",type = String.class),
	                        @ColumnResult(name = "noOfTemporaryPassesObtainedFromUnit",type = String.class),
	                        @ColumnResult(name = "remarks",type = String.class),
	                       
	                        @ColumnResult(name = "contractorId",type = Integer.class),
	                        @ColumnResult(name = "contractAgencyStaffId",type = Integer.class),
	                        @ColumnResult(name = "shiftTimings",type = String.class)
	                        }))

})
@Table(name="CONTRACT_AGENCY_STAFF_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "contractAgencyStaffId")

public class ContractAgencyStaff implements Serializable{

	
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CONTRACT_AGENCYSTAFF_ID")
	private int contractAgencyStaffId;
	
	@Column(name="NO_OF_SUPERVISINGSTAFF")
	private int noOfSupervisingStaff;
	
	@Column(name="NO_OF_WORKERS")
	private int noOfWorkers;
	
	@Column(name="NO_OF_CONTRACTDRIVERS")
	private int noOfContractDrivers;
	
	@Column(name="NO_OF_CONTRACTVEHICLES")
	private int noOfContractVehicles;
	
	@Column(name="NO_OF_TEMPORARYPASSES_OBTAINEDFROM_UNIT")
	private int noOfTemporaryPassesObtainedFromUnit;
	
	@Column(name="REMARKS")
	private String remarks;
	
	@Column(name="UNIT_ID")
	private int unitID;
	
	@Column(name = "CONTRACTOR_ID")
	private int contractorId;
	
	@Column(name="SHIFT_TIMINGS")
	private String shiftTimings;

	public int getContractAgencyStaffId() {
		return contractAgencyStaffId;
	}

	public void setContractAgencyStaffId(int contractAgencyStaffId) {
		this.contractAgencyStaffId = contractAgencyStaffId;
	}

	public int getNoOfSupervisingStaff() {
		return noOfSupervisingStaff;
	}

	public void setNoOfSupervisingStaff(int noOfSupervisingStaff) {
		this.noOfSupervisingStaff = noOfSupervisingStaff;
	}

	public int getNoOfWorkers() {
		return noOfWorkers;
	}

	public void setNoOfWorkers(int noOfWorkers) {
		this.noOfWorkers = noOfWorkers;
	}

	public int getNoOfContractDrivers() {
		return noOfContractDrivers;
	}

	public void setNoOfContractDrivers(int noOfContractDrivers) {
		this.noOfContractDrivers = noOfContractDrivers;
	}

	public int getNoOfContractVehicles() {
		return noOfContractVehicles;
	}

	public void setNoOfContractVehicles(int noOfContractVehicles) {
		this.noOfContractVehicles = noOfContractVehicles;
	}

	public int getNoOfTemporaryPassesObtainedFromUnit() {
		return noOfTemporaryPassesObtainedFromUnit;
	}

	public void setNoOfTemporaryPassesObtainedFromUnit(int noOfTemporaryPassesObtainedFromUnit) {
		this.noOfTemporaryPassesObtainedFromUnit = noOfTemporaryPassesObtainedFromUnit;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public int getContractorId() {
		return contractorId;
	}

	public void setContractorId(int contractorId) {
		this.contractorId = contractorId;
	}

	public String getShiftTimings() {
		return shiftTimings;
	}

	public void setShiftTimings(String shiftTimings) {
		this.shiftTimings = shiftTimings;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + contractAgencyStaffId;
		result = prime * result + contractorId;
		result = prime * result + noOfContractDrivers;
		result = prime * result + noOfContractVehicles;
		result = prime * result + noOfSupervisingStaff;
		result = prime * result + noOfTemporaryPassesObtainedFromUnit;
		result = prime * result + noOfWorkers;
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((shiftTimings == null) ? 0 : shiftTimings.hashCode());
		result = prime * result + unitID;
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		ContractAgencyStaff other = (ContractAgencyStaff) obj;
		if (contractAgencyStaffId != other.contractAgencyStaffId)
			return false;
		if (contractorId != other.contractorId)
			return false;
		if (noOfContractDrivers != other.noOfContractDrivers)
			return false;
		if (noOfContractVehicles != other.noOfContractVehicles)
			return false;
		if (noOfSupervisingStaff != other.noOfSupervisingStaff)
			return false;
		if (noOfTemporaryPassesObtainedFromUnit != other.noOfTemporaryPassesObtainedFromUnit)
			return false;
		if (noOfWorkers != other.noOfWorkers)
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		if (shiftTimings == null) {
			if (other.shiftTimings != null)
				return false;
		} else if (!shiftTimings.equals(other.shiftTimings))
			return false;
		if (unitID != other.unitID)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "ContractAgencyStaff [contractAgencyStaffId=" + contractAgencyStaffId + ", noOfSupervisingStaff="
				+ noOfSupervisingStaff + ", noOfWorkers=" + noOfWorkers + ", noOfContractDrivers=" + noOfContractDrivers
				+ ", noOfContractVehicles=" + noOfContractVehicles + ", noOfTemporaryPassesObtainedFromUnit="
				+ noOfTemporaryPassesObtainedFromUnit + ", remarks=" + remarks + ", unitID=" + unitID
				+ ", contractorId=" + contractorId + ", shiftTimings=" + shiftTimings + "]";
	}


	
	
//	@ManyToOne(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
//	@JoinColumn(name="CONTRACTOR_ID")
//	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) 
//	private ContractAgency contractAgency;


	

	
	
}
