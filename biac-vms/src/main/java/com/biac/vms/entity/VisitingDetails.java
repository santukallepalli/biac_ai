package com.biac.vms.entity;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;

import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;


@Entity
@Table(name="VISITING_DETAILS")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "visitorDetailsId")
public class VisitingDetails implements Serializable{	

	/**
	 * 
	 */
	private static final long serialVersionUID = 3275829810187818120L;

	@Id	
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name="VISITING_DETAILS_ID")
	private Long visitorDetailsId;
	
	@Column(name="UNQ_VISITING_CODE")
	private String uniqueVisitingCode;
	
	@Column(name="VISTING_COMPANY_ID")
	private Integer visitingCompanyId;
	
	@Column(name="VISTING_PERSON_ID")
	private String visitingPersonId;
	
	@Column(name="VISITING_PURPOSE")
	private String visitingPurpose;
	
	@Column(name="REQUEST_REGISTERED_EMPCODE")
	private Long requestRegisteredEmpCode;
	
	@Column (name="WHOM_TO_MEET")
	private Integer whomToMeet;
	
	@Column (name="IS_MULTI_PERSON_VISITING")
	private String isMultiplePersonVisiting;
	
	@Column(name="NO_OF_VISITORS")
	private Integer noOfVisitors;
	
	@Column(name="LIST_OF_VISITORS")
	private String listOfVisitors;
	
	@Column(name="IS_MATERIAL")
	private String isMaterial;
	
	@Column(name="MATERIAL_DESCRIPTION")
	private String materialDescription;
	
	@Column(name="VECH_NO")
	private String vehicleNo;
	
	@Column(name="TYPE_OF_VECH")
	private String typeOfVehicle;
	
	@Column(name="BLOCK_STATUS")
	private String blockStatus;
	
	@Column(name="REASON")
	private String reason;
	
	@Column(name="VISITOR_TYPE")
	private String visitorType;
	
	@Column(name="PATIENT_NAME")
	private String patientName;
	
	@Column(name="PATIENT_EMPLOYEE_CODE")
	private String patientEmployeeCode;
	
	@Column(name="PATIENT_UNIT_ID")
	private Integer patientUnitId;
	
	@Column(name="IS_ACTIVE")
	private String isActive;
	
	@OneToMany(mappedBy = "visitingDetails",cascade = CascadeType.ALL,fetch = FetchType.LAZY )
	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
	private Set<VisitingSchedule> visitingSchedule = new HashSet<VisitingSchedule>();
	
	@ManyToOne(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
	@JoinColumn(name="VISITOR_ID")
	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) 
	private Visitor visitor;

//	@ManyToOne(cascade = CascadeType.ALL,fetch = FetchType.LAZY)
////	@JoinColumn(name="ADDITIONAL_VISITOR_ID")
//	@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"}) 
//	private AdditionalVisitor   additionalVisitor;

	
	public Long getVisitorDetailsId() {
		return visitorDetailsId;
	}

	public void setVisitorDetailsId(Long visitorDetailsId) {
		this.visitorDetailsId = visitorDetailsId;
	}

	public String getUniqueVisitingCode() {
		return uniqueVisitingCode;
	}

	public void setUniqueVisitingCode(String uniqueVisitingCode) {
		this.uniqueVisitingCode = uniqueVisitingCode;
	}

	public Integer getVisitingCompanyId() {
		return visitingCompanyId;
	}

	public void setVisitingCompanyId(Integer visitingCompanyId) {
		this.visitingCompanyId = visitingCompanyId;
	}

	public String getVisitingPersonId() {
		return visitingPersonId;
	}

	public void setVisitingPersonId(String visitingPersonId) {
		this.visitingPersonId = visitingPersonId;
	}

	public String getVisitingPurpose() {
		return visitingPurpose;
	}

	public void setVisitingPurpose(String visitingPurpose) {
		this.visitingPurpose = visitingPurpose;
	}

	public Long getRequestRegisteredEmpCode() {
		return requestRegisteredEmpCode;
	}

	public void setRequestRegisteredEmpCode(Long requestRegisteredEmpCode) {
		this.requestRegisteredEmpCode = requestRegisteredEmpCode;
	}

	public Integer getWhomToMeet() {
		return whomToMeet;
	}

	public void setWhomToMeet(Integer whomToMeet) {
		this.whomToMeet = whomToMeet;
	}

	public String getIsMultiplePersonVisiting() {
		return isMultiplePersonVisiting;
	}

	public void setIsMultiplePersonVisiting(String isMultiplePersonVisiting) {
		this.isMultiplePersonVisiting = isMultiplePersonVisiting;
	}

	public Integer getNoOfVisitors() {
		return noOfVisitors;
	}

	public void setNoOfVisitors(Integer noOfVisitors) {
		this.noOfVisitors = noOfVisitors;
	}

	public String getListOfVisitors() {
		return listOfVisitors;
	}

	public void setListOfVisitors(String listOfVisitors) {
		this.listOfVisitors = listOfVisitors;
	}

	public String getIsMaterial() {
		return isMaterial;
	}

	public void setIsMaterial(String isMaterial) {
		this.isMaterial = isMaterial;
	}

	public String getMaterialDescription() {
		return materialDescription;
	}

	public void setMaterialDescription(String materialDescription) {
		this.materialDescription = materialDescription;
	}

	public String getVehicleNo() {
		return vehicleNo;
	}

	public void setVehicleNo(String vehicleNo) {
		this.vehicleNo = vehicleNo;
	}
	
	
	public String getTypeOfVehicle() {
		return typeOfVehicle;
	}

	public void setTypeOfVehicle(String typeOfVehicle) {
		this.typeOfVehicle = typeOfVehicle;
	}

	public String getBlockStatus() {
		return blockStatus;
	}

	public void setBlockStatus(String blockStatus) {
		this.blockStatus = blockStatus;
	}

	public String getReason() {
		return reason;
	}

	public void setReason(String reason) {
		this.reason = reason;
	}

	public String getVisitorType() {
		return visitorType;
	}

	public void setVisitorType(String visitorType) {
		this.visitorType = visitorType;
	}

	public String getPatientName() {
		return patientName;
	}

	public void setPatientName(String patientName) {
		this.patientName = patientName;
	}

	public String getPatientEmployeeCode() {
		return patientEmployeeCode;
	}

	public void setPatientEmployeeCode(String patientEmployeeCode) {
		this.patientEmployeeCode = patientEmployeeCode;
	}

	public Integer getPatientUnitId() {
		return patientUnitId;
	}

	public void setPatientUnitId(Integer patientUnitId) {
		this.patientUnitId = patientUnitId;
	}

	public Set<VisitingSchedule> getVisitingSchedule() {
		return visitingSchedule;
	}

	public void setVisitingSchedule(Set<VisitingSchedule> visitingSchedule) {
		this.visitingSchedule = visitingSchedule;
	}

	public Visitor getVisitor() {
		return visitor;
	}

	public void setVisitor(Visitor visitor) {
		this.visitor = visitor;
	}

	public String getIsActive() {
		return isActive;
	}

	public void setIsActive(String isActive) {
		this.isActive = isActive;
	}
	
	
	

//	public AdditionalVisitor getAdditionalVisitor() {
//		return additionalVisitor;
//	}
//
//	public void setAdditionalVisitor(AdditionalVisitor additionalVisitor) {
//		this.additionalVisitor = additionalVisitor;
//	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((blockStatus == null) ? 0 : blockStatus.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((isMaterial == null) ? 0 : isMaterial.hashCode());
		result = prime * result + ((isMultiplePersonVisiting == null) ? 0 : isMultiplePersonVisiting.hashCode());
		result = prime * result + ((listOfVisitors == null) ? 0 : listOfVisitors.hashCode());
		result = prime * result + ((materialDescription == null) ? 0 : materialDescription.hashCode());
		result = prime * result + ((noOfVisitors == null) ? 0 : noOfVisitors.hashCode());
		result = prime * result + ((patientEmployeeCode == null) ? 0 : patientEmployeeCode.hashCode());
		result = prime * result + ((patientName == null) ? 0 : patientName.hashCode());
		result = prime * result + ((patientUnitId == null) ? 0 : patientUnitId.hashCode());
		result = prime * result + ((reason == null) ? 0 : reason.hashCode());
		result = prime * result + ((requestRegisteredEmpCode == null) ? 0 : requestRegisteredEmpCode.hashCode());
		result = prime * result + ((typeOfVehicle == null) ? 0 : typeOfVehicle.hashCode());
		result = prime * result + ((uniqueVisitingCode == null) ? 0 : uniqueVisitingCode.hashCode());
		result = prime * result + ((vehicleNo == null) ? 0 : vehicleNo.hashCode());
		result = prime * result + ((visitingCompanyId == null) ? 0 : visitingCompanyId.hashCode());
		result = prime * result + ((visitingPersonId == null) ? 0 : visitingPersonId.hashCode());
		result = prime * result + ((visitingPurpose == null) ? 0 : visitingPurpose.hashCode());
		result = prime * result + ((visitorDetailsId == null) ? 0 : visitorDetailsId.hashCode());
		result = prime * result + ((visitorType == null) ? 0 : visitorType.hashCode());
		result = prime * result + ((whomToMeet == null) ? 0 : whomToMeet.hashCode());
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
		VisitingDetails other = (VisitingDetails) obj;
		if (blockStatus == null) {
			if (other.blockStatus != null)
				return false;
		} else if (!blockStatus.equals(other.blockStatus))
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (isMaterial == null) {
			if (other.isMaterial != null)
				return false;
		} else if (!isMaterial.equals(other.isMaterial))
			return false;
		if (isMultiplePersonVisiting == null) {
			if (other.isMultiplePersonVisiting != null)
				return false;
		} else if (!isMultiplePersonVisiting.equals(other.isMultiplePersonVisiting))
			return false;
		if (listOfVisitors == null) {
			if (other.listOfVisitors != null)
				return false;
		} else if (!listOfVisitors.equals(other.listOfVisitors))
			return false;
		if (materialDescription == null) {
			if (other.materialDescription != null)
				return false;
		} else if (!materialDescription.equals(other.materialDescription))
			return false;
		if (noOfVisitors == null) {
			if (other.noOfVisitors != null)
				return false;
		} else if (!noOfVisitors.equals(other.noOfVisitors))
			return false;
		if (patientEmployeeCode == null) {
			if (other.patientEmployeeCode != null)
				return false;
		} else if (!patientEmployeeCode.equals(other.patientEmployeeCode))
			return false;
		if (patientName == null) {
			if (other.patientName != null)
				return false;
		} else if (!patientName.equals(other.patientName))
			return false;
		if (patientUnitId == null) {
			if (other.patientUnitId != null)
				return false;
		} else if (!patientUnitId.equals(other.patientUnitId))
			return false;
		if (reason == null) {
			if (other.reason != null)
				return false;
		} else if (!reason.equals(other.reason))
			return false;
		if (requestRegisteredEmpCode == null) {
			if (other.requestRegisteredEmpCode != null)
				return false;
		} else if (!requestRegisteredEmpCode.equals(other.requestRegisteredEmpCode))
			return false;
		if (typeOfVehicle == null) {
			if (other.typeOfVehicle != null)
				return false;
		} else if (!typeOfVehicle.equals(other.typeOfVehicle))
			return false;
		if (uniqueVisitingCode == null) {
			if (other.uniqueVisitingCode != null)
				return false;
		} else if (!uniqueVisitingCode.equals(other.uniqueVisitingCode))
			return false;
		if (vehicleNo == null) {
			if (other.vehicleNo != null)
				return false;
		} else if (!vehicleNo.equals(other.vehicleNo))
			return false;
		if (visitingCompanyId == null) {
			if (other.visitingCompanyId != null)
				return false;
		} else if (!visitingCompanyId.equals(other.visitingCompanyId))
			return false;
		if (visitingPersonId == null) {
			if (other.visitingPersonId != null)
				return false;
		} else if (!visitingPersonId.equals(other.visitingPersonId))
			return false;
		if (visitingPurpose == null) {
			if (other.visitingPurpose != null)
				return false;
		} else if (!visitingPurpose.equals(other.visitingPurpose))
			return false;
		if (visitorDetailsId == null) {
			if (other.visitorDetailsId != null)
				return false;
		} else if (!visitorDetailsId.equals(other.visitorDetailsId))
			return false;
		if (visitorType == null) {
			if (other.visitorType != null)
				return false;
		} else if (!visitorType.equals(other.visitorType))
			return false;
		if (whomToMeet == null) {
			if (other.whomToMeet != null)
				return false;
		} else if (!whomToMeet.equals(other.whomToMeet))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VisitingDetails [visitorDetailsId=" + visitorDetailsId + ", uniqueVisitingCode=" + uniqueVisitingCode
				+ ", visitingCompanyId=" + visitingCompanyId + ", visitingPersonId=" + visitingPersonId
				+ ", visitingPurpose=" + visitingPurpose + ", requestRegisteredEmpCode=" + requestRegisteredEmpCode
				+ ", whomToMeet=" + whomToMeet + ", isMultiplePersonVisiting=" + isMultiplePersonVisiting
				+ ", noOfVisitors=" + noOfVisitors + ", listOfVisitors=" + listOfVisitors + ", isMaterial=" + isMaterial
				+ ", materialDescription=" + materialDescription + ", vehicleNo=" + vehicleNo + ", typeOfVehicle="
				+ typeOfVehicle + ", blockStatus=" + blockStatus + ", reason=" + reason + ", visitorType=" + visitorType
				+ ", patientName=" + patientName + ", patientEmployeeCode=" + patientEmployeeCode + ", patientUnitId="
				+ patientUnitId + ", isActive=" + isActive + "]";
	}

	
}
