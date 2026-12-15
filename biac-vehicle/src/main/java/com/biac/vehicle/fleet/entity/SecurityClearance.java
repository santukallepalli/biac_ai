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
@Table(name="SECURITY_CLEARANCE_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "securityClearanceId")
public class SecurityClearance implements Serializable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "SECURITY_CLEARANCE_ID")
	private int securityClearanceId;
	
	@Column(name = "CONTRACTOR_ID")
	private int contractorId;
	
	@Column(name = "LETTER_REFFERENCE_NO")
	private String letterRefferenceNo;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name="DATE")
	private Date date;
	
	@Column(name = "COPY_OF_CERTIFICATE")
	private String copyOfCertificate;
	
	@Column(name = "COMPANYS_PROFILE")
	private String companysProfile;
	
	@Column(name = "COPY_OF_VALIDCONTRACT")
	private String copyOfValidContract;
	
	@Column(name = "PF_AND_ESI_PAYING")
	private String pfAndESIpaying;
	
	@Column(name = "ANY_OTHER_SECURITY_CLEARANCE")
	private String anyOtherSecurityClearance;

	public int getSecurityClearanceId() {
		return securityClearanceId;
	}

	public void setSecurityClearanceId(int securityClearanceId) {
		this.securityClearanceId = securityClearanceId;
	}

	public int getContractorId() {
		return contractorId;
	}

	public void setContractorId(int contractorId) {
		this.contractorId = contractorId;
	}

	public String getLetterRefferenceNo() {
		return letterRefferenceNo;
	}

	public void setLetterRefferenceNo(String letterRefferenceNo) {
		this.letterRefferenceNo = letterRefferenceNo;
	}

	public Date getDate() {
		return date;
	}

	public void setDate(Date date) {
		this.date = date;
	}

	public String getCopyOfCertificate() {
		return copyOfCertificate;
	}

	public void setCopyOfCertificate(String copyOfCertificate) {
		this.copyOfCertificate = copyOfCertificate;
	}

	public String getCompanysProfile() {
		return companysProfile;
	}

	public void setCompanysProfile(String companysProfile) {
		this.companysProfile = companysProfile;
	}

	public String getCopyOfValidContract() {
		return copyOfValidContract;
	}

	public void setCopyOfValidContract(String copyOfValidContract) {
		this.copyOfValidContract = copyOfValidContract;
	}

	public String getPfAndESIpaying() {
		return pfAndESIpaying;
	}

	public void setPfAndESIpaying(String pfAndESIpaying) {
		this.pfAndESIpaying = pfAndESIpaying;
	}

	public String getAnyOtherSecurityClearance() {
		return anyOtherSecurityClearance;
	}

	public void setAnyOtherSecurityClearance(String anyOtherSecurityClearance) {
		this.anyOtherSecurityClearance = anyOtherSecurityClearance;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((anyOtherSecurityClearance == null) ? 0 : anyOtherSecurityClearance.hashCode());
		result = prime * result + ((companysProfile == null) ? 0 : companysProfile.hashCode());
		result = prime * result + contractorId;
		result = prime * result + ((copyOfCertificate == null) ? 0 : copyOfCertificate.hashCode());
		result = prime * result + ((copyOfValidContract == null) ? 0 : copyOfValidContract.hashCode());
		result = prime * result + ((date == null) ? 0 : date.hashCode());
		result = prime * result + ((letterRefferenceNo == null) ? 0 : letterRefferenceNo.hashCode());
		result = prime * result + ((pfAndESIpaying == null) ? 0 : pfAndESIpaying.hashCode());
		result = prime * result + securityClearanceId;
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
		SecurityClearance other = (SecurityClearance) obj;
		if (anyOtherSecurityClearance == null) {
			if (other.anyOtherSecurityClearance != null)
				return false;
		} else if (!anyOtherSecurityClearance.equals(other.anyOtherSecurityClearance))
			return false;
		if (companysProfile == null) {
			if (other.companysProfile != null)
				return false;
		} else if (!companysProfile.equals(other.companysProfile))
			return false;
		if (contractorId != other.contractorId)
			return false;
		if (copyOfCertificate == null) {
			if (other.copyOfCertificate != null)
				return false;
		} else if (!copyOfCertificate.equals(other.copyOfCertificate))
			return false;
		if (copyOfValidContract == null) {
			if (other.copyOfValidContract != null)
				return false;
		} else if (!copyOfValidContract.equals(other.copyOfValidContract))
			return false;
		if (date == null) {
			if (other.date != null)
				return false;
		} else if (!date.equals(other.date))
			return false;
		if (letterRefferenceNo == null) {
			if (other.letterRefferenceNo != null)
				return false;
		} else if (!letterRefferenceNo.equals(other.letterRefferenceNo))
			return false;
		if (pfAndESIpaying == null) {
			if (other.pfAndESIpaying != null)
				return false;
		} else if (!pfAndESIpaying.equals(other.pfAndESIpaying))
			return false;
		if (securityClearanceId != other.securityClearanceId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "SecurityClearance [securityClearanceId=" + securityClearanceId + ", contractorId=" + contractorId
				+ ", letterRefferenceNo=" + letterRefferenceNo + ", date=" + date + ", copyOfCertificate="
				+ copyOfCertificate + ", companysProfile=" + companysProfile + ", copyOfValidContract="
				+ copyOfValidContract + ", pfAndESIpaying=" + pfAndESIpaying + ", anyOtherSecurityClearance="
				+ anyOtherSecurityClearance + "]";
	}
	
	
}
