package com.biac.vehicle.fleet.entity;

import java.io.Serializable;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.ColumnResult;
import javax.persistence.ConstructorResult;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.SqlResultSetMapping;
import javax.persistence.SqlResultSetMappings;
import javax.persistence.Table;
import javax.persistence.Temporal;
import javax.persistence.TemporalType;

import com.biac.vehicle.fleet.model.MPassEntryDt;
import com.biac.vehicle.fleet.model.PassRequestBarCode;
import com.biac.vehicle.fleet.model.PassTabRequest;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;


@Entity
@SqlResultSetMappings({
   
	 @SqlResultSetMapping(
	            name = "PassTabRequestmapping",
	            classes = @ConstructorResult(
	                    targetClass = PassTabRequest.class,
	                    columns = {
	                       
	                        @ColumnResult(name = "Name",type = String.class),
	                        @ColumnResult(name = "passId",type = Integer.class),
	                        @ColumnResult(name = "gatePassStatus",type = String.class),
	                        @ColumnResult(name = "passGenerationId",type = Integer.class),
	                        @ColumnResult(name = "passValidity",type = String.class),
	                        @ColumnResult(name = "VendorName",type = String.class),
	                        @ColumnResult(name = "unitID",type = Integer.class),
	                        @ColumnResult(name = "status",type = String.class),
	                        @ColumnResult(name = "UnitName",type = String.class)
	                        })),
	 
	 
	 
	 @SqlResultSetMapping(
	            name = "PassRequestBarCodemapping",
	            classes = @ConstructorResult(
	                    targetClass = PassRequestBarCode.class,
	                    columns = {
	                       
	                        @ColumnResult(name = "Name",type = String.class),
	                        @ColumnResult(name = "passId",type = Integer.class),
	                        @ColumnResult(name = "gatePassStatus",type = String.class),
	                        @ColumnResult(name = "passGenerationId",type = Integer.class),
	                        @ColumnResult(name = "passValidity",type = String.class),
	                        @ColumnResult(name = "passValidFromDate",type = String.class),
	                        @ColumnResult(name = "passValidToDate",type = String.class),
	                        @ColumnResult(name = "VendorName",type = String.class),
	                        @ColumnResult(name = "unitID",type = Integer.class),
	                        @ColumnResult(name = "status",type = String.class),
	                        @ColumnResult(name = "contactNo",type = String.class),
	                        @ColumnResult(name = "iDProofNo",type = String.class),
	                        @ColumnResult(name = "vehicleNo",type = String.class),
	                        @ColumnResult(name = "village",type = String.class),
	                        @ColumnResult(name = "UnitName",type = String.class),
	                        @ColumnResult(name = "checkInTime",type = String.class),
	                        @ColumnResult(name = "checkOutTime",type = String.class),
	                        @ColumnResult(name = "photo",type = String.class),
	                        @ColumnResult(name = "PassFor",type = Integer.class)
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "PassEntryDetails",
	            classes = @ConstructorResult(
	                    targetClass = MPassEntryDt.class,
	                    columns = {
	                       
	                        @ColumnResult(name = "PassTransactionID",type = int.class),
	                        @ColumnResult(name = "PassID",type = int.class),
	                        @ColumnResult(name = "DeptID",type = int.class),
	                        @ColumnResult(name = "UnitID",type = int.class),
	                        @ColumnResult(name = "PassFor",type = String.class),
	                        @ColumnResult(name = "WorkLocation",type = String.class),
	                        @ColumnResult(name = "Time",type = String.class),
	                        @ColumnResult(name = "PStatus",type = String.class),
	                        @ColumnResult(name = "PassType",type = String.class),
	                        @ColumnResult(name = "VendorID",type = int.class),
	                        @ColumnResult(name = "PassGenerationId",type = int.class),
	                        @ColumnResult(name = "Name",type = String.class),
	                        @ColumnResult(name = "date",type = String.class),
	                       
	                        }))
	 
})


@Table(name="PASS_GENERATION_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "passGenerationId")

public class PassGeneration implements Serializable{
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PASS_GENERATION_ID")
	private int passGenerationId;
	
	@Column(name = "LETTER_NO")
	private String letterNo;
	
	@Column(name = "WORK_LOCATION")
	private String workLocation;
	
	@Column(name = "OTHERS")
	private String others;
	
	@Column(name = "PASSFOR")
	private String passFor;
	
	@Column(name = "TYPE_OF_PASS")
	private String typeOfPass;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "PASSVALID_FROMDATE")
	private Date passValidFromDate;
	
	@JsonFormat(pattern="yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "PASSVALID_TODATE")
	private Date passValidToDate;
	
	@Column(name = "DAYS")
	private String days;
	
	@Column(name = "REFFERENCE")
	private String refference;
	
	@Column(name = "VENDOR_ID")
	private int vendorId;
	
	@Column(name = "APPROVED_STATUS")
	private String approvedStatus;
	
	@Column(name="UNIT_ID")
	private int unitID;
	
	@Column(name="APPROVEDBY")
	private String approvedBy;
	
	@Column(name="REMARKS")
	private String remarks;
	
	@Column(name="PASSVALID_DAYS")
	private String passValidDays;
	
	@Column(name="BARCODE_URL")
	private String barCodeUrl;
	
	@Column(name="BARCODE_ID")
	private String barCodeId;
	
	@Column(name="DEPARTMENT")
	private String department;
	
	@Column(name="SUBMISSION")
	private String submission;
	
	@Column(name="PASS_ID")
	private int passId;

	@Column(name="REJECTED_REMARKS")
	private String rejectedRemarks;
	
	@Column(name="GATEPASS_STATUS")
	private String gatePassStatus;
	
	@Column(name="UNIT_APPROVAL")
	private String unitApproval;

	public int getPassGenerationId() {
		return passGenerationId;
	}

	public void setPassGenerationId(int passGenerationId) {
		this.passGenerationId = passGenerationId;
	}

	public String getLetterNo() {
		return letterNo;
	}

	public void setLetterNo(String letterNo) {
		this.letterNo = letterNo;
	}

	public String getWorkLocation() {
		return workLocation;
	}

	public void setWorkLocation(String workLocation) {
		this.workLocation = workLocation;
	}

	public String getOthers() {
		return others;
	}

	public void setOthers(String others) {
		this.others = others;
	}

	public String getPassFor() {
		return passFor;
	}

	public void setPassFor(String passFor) {
		this.passFor = passFor;
	}

	public String getTypeOfPass() {
		return typeOfPass;
	}

	public void setTypeOfPass(String typeOfPass) {
		this.typeOfPass = typeOfPass;
	}

	public Date getPassValidFromDate() {
		return passValidFromDate;
	}

	public void setPassValidFromDate(Date passValidFromDate) {
		this.passValidFromDate = passValidFromDate;
	}

	public Date getPassValidToDate() {
		return passValidToDate;
	}

	public void setPassValidToDate(Date passValidToDate) {
		this.passValidToDate = passValidToDate;
	}

	public String getDays() {
		return days;
	}

	public void setDays(String days) {
		this.days = days;
	}

	public String getRefference() {
		return refference;
	}

	public void setRefference(String refference) {
		this.refference = refference;
	}

	public int getVendorId() {
		return vendorId;
	}

	public void setVendorId(int vendorId) {
		this.vendorId = vendorId;
	}

	public String getApprovedStatus() {
		return approvedStatus;
	}

	public void setApprovedStatus(String approvedStatus) {
		this.approvedStatus = approvedStatus;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public String getApprovedBy() {
		return approvedBy;
	}

	public void setApprovedBy(String approvedBy) {
		this.approvedBy = approvedBy;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getPassValidDays() {
		return passValidDays;
	}

	public void setPassValidDays(String passValidDays) {
		this.passValidDays = passValidDays;
	}

	public String getBarCodeUrl() {
		return barCodeUrl;
	}

	public void setBarCodeUrl(String barCodeUrl) {
		this.barCodeUrl = barCodeUrl;
	}

	public String getBarCodeId() {
		return barCodeId;
	}

	public void setBarCodeId(String barCodeId) {
		this.barCodeId = barCodeId;
	}

	public String getDepartment() {
		return department;
	}

	public void setDepartment(String department) {
		this.department = department;
	}

	public String getSubmission() {
		return submission;
	}

	public void setSubmission(String submission) {
		this.submission = submission;
	}

	public int getPassId() {
		return passId;
	}

	public void setPassId(int passId) {
		this.passId = passId;
	}

	public String getRejectedRemarks() {
		return rejectedRemarks;
	}

	public void setRejectedRemarks(String rejectedRemarks) {
		this.rejectedRemarks = rejectedRemarks;
	}

	public String getGatePassStatus() {
		return gatePassStatus;
	}

	public void setGatePassStatus(String gatePassStatus) {
		this.gatePassStatus = gatePassStatus;
	}

	public String getUnitApproval() {
		return unitApproval;
	}

	public void setUnitApproval(String unitApproval) {
		this.unitApproval = unitApproval;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((approvedBy == null) ? 0 : approvedBy.hashCode());
		result = prime * result + ((approvedStatus == null) ? 0 : approvedStatus.hashCode());
		result = prime * result + ((barCodeId == null) ? 0 : barCodeId.hashCode());
		result = prime * result + ((barCodeUrl == null) ? 0 : barCodeUrl.hashCode());
		result = prime * result + ((days == null) ? 0 : days.hashCode());
		result = prime * result + ((department == null) ? 0 : department.hashCode());
		result = prime * result + ((gatePassStatus == null) ? 0 : gatePassStatus.hashCode());
		result = prime * result + ((letterNo == null) ? 0 : letterNo.hashCode());
		result = prime * result + ((others == null) ? 0 : others.hashCode());
		result = prime * result + ((passFor == null) ? 0 : passFor.hashCode());
		result = prime * result + passGenerationId;
		result = prime * result + passId;
		result = prime * result + ((passValidDays == null) ? 0 : passValidDays.hashCode());
		result = prime * result + ((passValidFromDate == null) ? 0 : passValidFromDate.hashCode());
		result = prime * result + ((passValidToDate == null) ? 0 : passValidToDate.hashCode());
		result = prime * result + ((refference == null) ? 0 : refference.hashCode());
		result = prime * result + ((rejectedRemarks == null) ? 0 : rejectedRemarks.hashCode());
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((submission == null) ? 0 : submission.hashCode());
		result = prime * result + ((typeOfPass == null) ? 0 : typeOfPass.hashCode());
		result = prime * result + ((unitApproval == null) ? 0 : unitApproval.hashCode());
		result = prime * result + unitID;
		result = prime * result + vendorId;
		result = prime * result + ((workLocation == null) ? 0 : workLocation.hashCode());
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
		PassGeneration other = (PassGeneration) obj;
		if (approvedBy == null) {
			if (other.approvedBy != null)
				return false;
		} else if (!approvedBy.equals(other.approvedBy))
			return false;
		if (approvedStatus == null) {
			if (other.approvedStatus != null)
				return false;
		} else if (!approvedStatus.equals(other.approvedStatus))
			return false;
		if (barCodeId == null) {
			if (other.barCodeId != null)
				return false;
		} else if (!barCodeId.equals(other.barCodeId))
			return false;
		if (barCodeUrl == null) {
			if (other.barCodeUrl != null)
				return false;
		} else if (!barCodeUrl.equals(other.barCodeUrl))
			return false;
		if (days == null) {
			if (other.days != null)
				return false;
		} else if (!days.equals(other.days))
			return false;
		if (department == null) {
			if (other.department != null)
				return false;
		} else if (!department.equals(other.department))
			return false;
		if (gatePassStatus == null) {
			if (other.gatePassStatus != null)
				return false;
		} else if (!gatePassStatus.equals(other.gatePassStatus))
			return false;
		if (letterNo == null) {
			if (other.letterNo != null)
				return false;
		} else if (!letterNo.equals(other.letterNo))
			return false;
		if (others == null) {
			if (other.others != null)
				return false;
		} else if (!others.equals(other.others))
			return false;
		if (passFor == null) {
			if (other.passFor != null)
				return false;
		} else if (!passFor.equals(other.passFor))
			return false;
		if (passGenerationId != other.passGenerationId)
			return false;
		if (passId != other.passId)
			return false;
		if (passValidDays == null) {
			if (other.passValidDays != null)
				return false;
		} else if (!passValidDays.equals(other.passValidDays))
			return false;
		if (passValidFromDate == null) {
			if (other.passValidFromDate != null)
				return false;
		} else if (!passValidFromDate.equals(other.passValidFromDate))
			return false;
		if (passValidToDate == null) {
			if (other.passValidToDate != null)
				return false;
		} else if (!passValidToDate.equals(other.passValidToDate))
			return false;
		if (refference == null) {
			if (other.refference != null)
				return false;
		} else if (!refference.equals(other.refference))
			return false;
		if (rejectedRemarks == null) {
			if (other.rejectedRemarks != null)
				return false;
		} else if (!rejectedRemarks.equals(other.rejectedRemarks))
			return false;
		if (remarks == null) {
			if (other.remarks != null)
				return false;
		} else if (!remarks.equals(other.remarks))
			return false;
		if (submission == null) {
			if (other.submission != null)
				return false;
		} else if (!submission.equals(other.submission))
			return false;
		if (typeOfPass == null) {
			if (other.typeOfPass != null)
				return false;
		} else if (!typeOfPass.equals(other.typeOfPass))
			return false;
		if (unitApproval == null) {
			if (other.unitApproval != null)
				return false;
		} else if (!unitApproval.equals(other.unitApproval))
			return false;
		if (unitID != other.unitID)
			return false;
		if (vendorId != other.vendorId)
			return false;
		if (workLocation == null) {
			if (other.workLocation != null)
				return false;
		} else if (!workLocation.equals(other.workLocation))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "PassGeneration [passGenerationId=" + passGenerationId + ", letterNo=" + letterNo + ", workLocation="
				+ workLocation + ", others=" + others + ", passFor=" + passFor + ", typeOfPass=" + typeOfPass
				+ ", passValidFromDate=" + passValidFromDate + ", passValidToDate=" + passValidToDate + ", days=" + days
				+ ", refference=" + refference + ", vendorId=" + vendorId + ", approvedStatus=" + approvedStatus
				+ ", unitID=" + unitID + ", approvedBy=" + approvedBy + ", remarks=" + remarks + ", passValidDays="
				+ passValidDays + ", barCodeUrl=" + barCodeUrl + ", barCodeId=" + barCodeId + ", department="
				+ department + ", submission=" + submission + ", passId=" + passId + ", rejectedRemarks="
				+ rejectedRemarks + ", gatePassStatus=" + gatePassStatus + ", unitApproval=" + unitApproval + "]";
	}

	
	
	
}
