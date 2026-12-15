package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@Table(name="CONTRACTOR_DRIVER_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "contractorDriverId")

public class ContractorDriver implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CONTRACTOR_DRIVER_ID")
	private int contractorDriverId;
	
	@Column(name = "CONTRACTOR_ID")
	private int contractorId;
	
	@Column(name="UNIT_ID")
	private int unitID;
	
	@Column(name="DRIVER_NAME")
	private String driverName;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="DATE_OF_BIRTH")
	private Date dateOfBirth;
	
	@Column(name="CONTACT_NO")
	private String contactNo;
	
	@Column(name="ID_PROOFTYPE")
	private String iDProofType;
	
	@Column(name="ID_PROOFNO")
	private String iDProofNo;

	@Column(name="DRIVERID_LICENSEID_AVAILABLE")
	private String driverIdLicenseIdAvaliable;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="DRIVERID_LICENSEID_VALIDITY")
	private Date driverIdLicenseIdValidity;
	
	@Column(name="DRIVERID_TYPE")
	private String driverIdType;
	
	@Column(name="STATUS")
	private String status;
	
	@Column(name="PHOTO")
	private String photo;
	
	@Column(name="DESIGNATION")
	private String designation;
		
	@Column(name="VILLAGE")
	private String village;
	
	@Column(name="VEHICLE_NO")
	private String vehicleNo;

	@Column(name="REMARKS")
	private String remarks;
	
	@Column(name="GENDER")
	private String gender;

	public int getContractorDriverId() {
		return contractorDriverId;
	}

	public void setContractorDriverId(int contractorDriverId) {
		this.contractorDriverId = contractorDriverId;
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

	public String getDriverName() {
		return driverName;
	}

	public void setDriverName(String driverName) {
		this.driverName = driverName;
	}

	public Date getDateOfBirth() {
		return dateOfBirth;
	}

	public void setDateOfBirth(Date dateOfBirth) {
		this.dateOfBirth = dateOfBirth;
	}

	public String getContactNo() {
		return contactNo;
	}

	public void setContactNo(String contactNo) {
		this.contactNo = contactNo;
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

	public String getDriverIdLicenseIdAvaliable() {
		return driverIdLicenseIdAvaliable;
	}

	public void setDriverIdLicenseIdAvaliable(String driverIdLicenseIdAvaliable) {
		this.driverIdLicenseIdAvaliable = driverIdLicenseIdAvaliable;
	}

	public Date getDriverIdLicenseIdValidity() {
		return driverIdLicenseIdValidity;
	}

	public void setDriverIdLicenseIdValidity(Date driverIdLicenseIdValidity) {
		this.driverIdLicenseIdValidity = driverIdLicenseIdValidity;
	}

	public String getDriverIdType() {
		return driverIdType;
	}

	public void setDriverIdType(String driverIdType) {
		this.driverIdType = driverIdType;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public String getPhoto() {
		return photo;
	}

	public void setPhoto(String photo) {
		this.photo = photo;
	}

	public String getDesignation() {
		return designation;
	}

	public void setDesignation(String designation) {
		this.designation = designation;
	}

	public String getVillage() {
		return village;
	}

	public void setVillage(String village) {
		this.village = village;
	}

	public String getVehicleNo() {
		return vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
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
		result = prime * result + contractorDriverId;
		result = prime * result + contractorId;
		result = prime * result + ((dateOfBirth == null) ? 0 : dateOfBirth.hashCode());
		result = prime * result + ((designation == null) ? 0 : designation.hashCode());
		result = prime * result + ((driverIdLicenseIdAvaliable == null) ? 0 : driverIdLicenseIdAvaliable.hashCode());
		result = prime * result + ((driverIdLicenseIdValidity == null) ? 0 : driverIdLicenseIdValidity.hashCode());
		result = prime * result + ((driverIdType == null) ? 0 : driverIdType.hashCode());
		result = prime * result + ((driverName == null) ? 0 : driverName.hashCode());
		result = prime * result + ((gender == null) ? 0 : gender.hashCode());
		result = prime * result + ((iDProofNo == null) ? 0 : iDProofNo.hashCode());
		result = prime * result + ((iDProofType == null) ? 0 : iDProofType.hashCode());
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
		ContractorDriver other = (ContractorDriver) obj;
		if (contactNo == null) {
			if (other.contactNo != null)
				return false;
		} else if (!contactNo.equals(other.contactNo))
			return false;
		if (contractorDriverId != other.contractorDriverId)
			return false;
		if (contractorId != other.contractorId)
			return false;
		if (dateOfBirth == null) {
			if (other.dateOfBirth != null)
				return false;
		} else if (!dateOfBirth.equals(other.dateOfBirth))
			return false;
		if (designation == null) {
			if (other.designation != null)
				return false;
		} else if (!designation.equals(other.designation))
			return false;
		if (driverIdLicenseIdAvaliable == null) {
			if (other.driverIdLicenseIdAvaliable != null)
				return false;
		} else if (!driverIdLicenseIdAvaliable.equals(other.driverIdLicenseIdAvaliable))
			return false;
		if (driverIdLicenseIdValidity == null) {
			if (other.driverIdLicenseIdValidity != null)
				return false;
		} else if (!driverIdLicenseIdValidity.equals(other.driverIdLicenseIdValidity))
			return false;
		if (driverIdType == null) {
			if (other.driverIdType != null)
				return false;
		} else if (!driverIdType.equals(other.driverIdType))
			return false;
		if (driverName == null) {
			if (other.driverName != null)
				return false;
		} else if (!driverName.equals(other.driverName))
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
		return "ContractorDriver [contractorDriverId=" + contractorDriverId + ", contractorId=" + contractorId
				+ ", unitID=" + unitID + ", driverName=" + driverName + ", dateOfBirth=" + dateOfBirth + ", contactNo="
				+ contactNo + ", iDProofType=" + iDProofType + ", iDProofNo=" + iDProofNo
				+ ", driverIdLicenseIdAvaliable=" + driverIdLicenseIdAvaliable + ", driverIdLicenseIdValidity="
				+ driverIdLicenseIdValidity + ", driverIdType=" + driverIdType + ", status=" + status + ", photo="
				+ photo + ", designation=" + designation + ", village=" + village + ", vehicleNo=" + vehicleNo
				+ ", remarks=" + remarks + ", gender=" + gender + "]";
	}

	
}
