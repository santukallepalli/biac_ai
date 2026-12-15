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
@Table(name="CONTRACTOR_SUPERVISORY_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "contractorSupervisoryId")

public class ContractorSupervisory implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "CONTRACTOR_SUPERVISORY_ID")
	private int contractorSupervisoryId;
	
	@Column(name = "CONTRACTOR_ID")
	private int contractorId;
	
	@Column(name="UNIT_ID")
	private int unitID;
	
	@Column(name="NAME_OF_SUPERVISOR")
	private String nameOfSupervisor;
	
	@Column(name="DESIGNATION")
	private String designation;
	
	@Column(name="CONTACT_NO")
	private String contactNo;
	
	@Column(name="ID_PROOFTYPE")
	private String iDProofType;
	
	@Column(name="ID_PROOFNO")
	private String iDProofNo;

	@Column(name="DRIVER_PHONENO")
	private String driverPhoneNo;
	
	@Column(name="COUNTRY")
	private String country;
	
	@Column(name="PASSPORT_NO")
	private String passportNo;
	
	@Column(name="VISA_TYPE")
	private String visaType;
	
	@Column(name="VISA_NO")
	private String visaNo;
	
	@Column(name="PERSONAL_VEHICLEREG_NO")
	private String personalVehicleRegNo;
	
	@Column(name="REMARKS")
	private String remarks;
	
	@Column(name="STATUS")
	private String status;
	
	@Column(name="PHOTO")
	private String photo;
	
	@Column(name="VILLAGE")
	private String village;
	
	@Column(name="GENDER")
	private String gender;

	public int getContractorSupervisoryId() {
		return contractorSupervisoryId;
	}

	public void setContractorSupervisoryId(int contractorSupervisoryId) {
		this.contractorSupervisoryId = contractorSupervisoryId;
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

	public String getNameOfSupervisor() {
		return nameOfSupervisor;
	}

	public void setNameOfSupervisor(String nameOfSupervisor) {
		this.nameOfSupervisor = nameOfSupervisor;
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

	public String getDriverPhoneNo() {
		return driverPhoneNo;
	}

	public void setDriverPhoneNo(String driverPhoneNo) {
		this.driverPhoneNo = driverPhoneNo;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public String getPassportNo() {
		return passportNo;
	}

	public void setPassportNo(String passportNo) {
		this.passportNo = passportNo;
	}

	public String getVisaType() {
		return visaType;
	}

	public void setVisaType(String visaType) {
		this.visaType = visaType;
	}

	public String getVisaNo() {
		return visaNo;
	}

	public void setVisaNo(String visaNo) {
		this.visaNo = visaNo;
	}

	public String getPersonalVehicleRegNo() {
		return personalVehicleRegNo;
	}

	public void setPersonalVehicleRegNo(String personalVehicleRegNo) {
		this.personalVehicleRegNo = personalVehicleRegNo;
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

	public String getPhoto() {
		return photo;
	}

	public void setPhoto(String photo) {
		this.photo = photo;
	}

	public String getVillage() {
		return village;
	}

	public void setVillage(String village) {
		this.village = village;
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
		result = prime * result + contractorSupervisoryId;
		result = prime * result + ((country == null) ? 0 : country.hashCode());
		result = prime * result + ((designation == null) ? 0 : designation.hashCode());
		result = prime * result + ((driverPhoneNo == null) ? 0 : driverPhoneNo.hashCode());
		result = prime * result + ((gender == null) ? 0 : gender.hashCode());
		result = prime * result + ((iDProofNo == null) ? 0 : iDProofNo.hashCode());
		result = prime * result + ((iDProofType == null) ? 0 : iDProofType.hashCode());
		result = prime * result + ((nameOfSupervisor == null) ? 0 : nameOfSupervisor.hashCode());
		result = prime * result + ((passportNo == null) ? 0 : passportNo.hashCode());
		result = prime * result + ((personalVehicleRegNo == null) ? 0 : personalVehicleRegNo.hashCode());
		result = prime * result + ((photo == null) ? 0 : photo.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((village == null) ? 0 : village.hashCode());
		result = prime * result + ((visaNo == null) ? 0 : visaNo.hashCode());
		result = prime * result + ((visaType == null) ? 0 : visaType.hashCode());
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
		ContractorSupervisory other = (ContractorSupervisory) obj;
		if (contactNo == null) {
			if (other.contactNo != null)
				return false;
		} else if (!contactNo.equals(other.contactNo))
			return false;
		if (contractorId != other.contractorId)
			return false;
		if (contractorSupervisoryId != other.contractorSupervisoryId)
			return false;
		if (country == null) {
			if (other.country != null)
				return false;
		} else if (!country.equals(other.country))
			return false;
		if (designation == null) {
			if (other.designation != null)
				return false;
		} else if (!designation.equals(other.designation))
			return false;
		if (driverPhoneNo == null) {
			if (other.driverPhoneNo != null)
				return false;
		} else if (!driverPhoneNo.equals(other.driverPhoneNo))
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
		if (nameOfSupervisor == null) {
			if (other.nameOfSupervisor != null)
				return false;
		} else if (!nameOfSupervisor.equals(other.nameOfSupervisor))
			return false;
		if (passportNo == null) {
			if (other.passportNo != null)
				return false;
		} else if (!passportNo.equals(other.passportNo))
			return false;
		if (personalVehicleRegNo == null) {
			if (other.personalVehicleRegNo != null)
				return false;
		} else if (!personalVehicleRegNo.equals(other.personalVehicleRegNo))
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
		if (village == null) {
			if (other.village != null)
				return false;
		} else if (!village.equals(other.village))
			return false;
		if (visaNo == null) {
			if (other.visaNo != null)
				return false;
		} else if (!visaNo.equals(other.visaNo))
			return false;
		if (visaType == null) {
			if (other.visaType != null)
				return false;
		} else if (!visaType.equals(other.visaType))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "ContractorSupervisory [contractorSupervisoryId=" + contractorSupervisoryId + ", contractorId="
				+ contractorId + ", unitID=" + unitID + ", nameOfSupervisor=" + nameOfSupervisor + ", designation="
				+ designation + ", contactNo=" + contactNo + ", iDProofType=" + iDProofType + ", iDProofNo=" + iDProofNo
				+ ", driverPhoneNo=" + driverPhoneNo + ", country=" + country + ", passportNo=" + passportNo
				+ ", visaType=" + visaType + ", visaNo=" + visaNo + ", personalVehicleRegNo=" + personalVehicleRegNo
				+ ", remarks=" + remarks + ", status=" + status + ", photo=" + photo + ", village=" + village
				+ ", gender=" + gender + "]";
	}


	
	
}
