package com.biac.vehicle.fleet.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="CONTRACTOR_WORKER_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "contractorWorkerId")

public class ContractorWorker implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CONTRACTOR_WORKER_ID")
	private int contractorWorkerId;
	
	@Column(name = "CONTRACTOR_ID")
	private int contractorId;
	
	@Column(name="UNIT_ID")
	private int unitID;
	
	@Column(name="NAME_OF_WORKER")
	private String nameOfWorker;
	
	@Column(name="VILLAGE")
	private String village;
	
	@Column(name="ID_PROOFTYPE")
	private String iDProofType;
	
	@Column(name="ID_PROOFNO")
	private String iDProofNo;
	
	@Column(name="VEHICLE_NO")
	private String vehicleNo;
	
	@Column(name="PHOTO")
	private String photo;
	
	@Column(name="REMARKS")
	private String remarks;
	
	@Column(name="STATUS")
	private String status;
	
	@Column(name="DESIGNATION")
	private String designation;
	
	@Column(name="CONTACT_NO")
	private String contactNo;
	
	@Column(name="GENDER")
	private String gender;

	public int getContractorWorkerId() {
		return contractorWorkerId;
	}

	public void setContractorWorkerId(int contractorWorkerId) {
		this.contractorWorkerId = contractorWorkerId;
	}

	public int getContractorId() {
		return contractorId;
	}

	public void setContractorId(int contractorId) {
		this.contractorId = contractorId;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getNameOfWorker() {
		return nameOfWorker;
	}

	public void setNameOfWorker(String nameOfWorker) {
		this.nameOfWorker = nameOfWorker;
	}

	public String getVillage() {
		return village;
	}

	public void setVillage(String village) {
		this.village = village;
	}

	public String getiDProofType() {
		return iDProofType;
	}

	public void setiDProofType(String iDProofType) {
		this.iDProofType = iDProofType;
	}

	public String getiDProofNo() {
		return iDProofNo;
	}

	public void setiDProofNo(String iDProofNo) {
		this.iDProofNo = iDProofNo;
	}

	public String getVehicleNo() {
		return vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}

	public String getPhoto() {
		return photo;
	}

	public void setPhoto(String photo) {
		this.photo = photo;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getContactNo() {
		return contactNo;
	}

	public void setContactNo(String contactNo) {
		this.contactNo = contactNo;
	}

	public String getGender() {
		return gender;
	}

	public void setGender(String gender) {
		this.gender = gender;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((contactNo == null) ? 0 : contactNo.hashCode());
		result = prime * result + contractorId;
		result = prime * result + contractorWorkerId;
		result = prime * result + ((designation == null) ? 0 : designation.hashCode());
		result = prime * result + ((gender == null) ? 0 : gender.hashCode());
		result = prime * result + ((iDProofNo == null) ? 0 : iDProofNo.hashCode());
		result = prime * result + ((iDProofType == null) ? 0 : iDProofType.hashCode());
		result = prime * result + ((nameOfWorker == null) ? 0 : nameOfWorker.hashCode());
		result = prime * result + ((photo == null) ? 0 : photo.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((vehicleNo == null) ? 0 : vehicleNo.hashCode());
		result = prime * result + ((village == null) ? 0 : village.hashCode());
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
		ContractorWorker other = (ContractorWorker) obj;
		if (contactNo == null) {
			if (other.contactNo != null)
				return false;
		} else if (!contactNo.equals(other.contactNo))
			return false;
		if (contractorId != other.contractorId)
			return false;
		if (contractorWorkerId != other.contractorWorkerId)
			return false;
		if (designation == null) {
			if (other.designation != null)
				return false;
		} else if (!designation.equals(other.designation))
			return false;
		if (gender == null) {
			if (other.gender != null)
				return false;
		} else if (!gender.equals(other.gender))
			return false;
		if (iDProofNo == null) {
			if (other.iDProofNo != null)
				return false;
		} else if (!iDProofNo.equals(other.iDProofNo))
			return false;
		if (iDProofType == null) {
			if (other.iDProofType != null)
				return false;
		} else if (!iDProofType.equals(other.iDProofType))
			return false;
		if (nameOfWorker == null) {
			if (other.nameOfWorker != null)
				return false;
		} else if (!nameOfWorker.equals(other.nameOfWorker))
			return false;
		if (photo == null) {
			if (other.photo != null)
				return false;
		} else if (!photo.equals(other.photo))
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (unitID != other.unitID)
			return false;
		if (vehicleNo == null) {
			if (other.vehicleNo != null)
				return false;
		} else if (!vehicleNo.equals(other.vehicleNo))
			return false;
		if (village == null) {
			if (other.village != null)
				return false;
		} else if (!village.equals(other.village))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "ContractorWorker [contractorWorkerId=" + contractorWorkerId + ", contractorId=" + contractorId
				+ ", unitID=" + unitID + ", nameOfWorker=" + nameOfWorker + ", village=" + village + ", iDProofType="
				+ iDProofType + ", iDProofNo=" + iDProofNo + ", vehicleNo=" + vehicleNo + ", photo=" + photo
				+ ", remarks=" + remarks + ", status=" + status + ", designation=" + designation + ", contactNo="
				+ contactNo + ", gender=" + gender + "]";
	}


	
			
	
}
