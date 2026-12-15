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

import com.biac.vehicle.fleet.model.MContractDrivers;
import com.biac.vehicle.fleet.model.MParameterValidityDates;
import com.biac.vehicle.fleet.model.MParameterValidityPercent;
import com.biac.vehicle.fleet.model.MVehicleAllDetails;
import com.biac.vehicle.fleet.model.VehicleDropDown;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@SqlResultSetMappings({
	   
	 @SqlResultSetMapping(
	            name = "MVehicleAllDetailsmapping",
	            classes = @ConstructorResult(
	                    targetClass = MVehicleAllDetails.class,
	                    columns = {
	                        @ColumnResult(name = "vehicleRegId",type = Integer.class),
	                        @ColumnResult(name = "unitID",type = String.class),
	                        @ColumnResult(name = "vendorId",type = String.class),
	                        @ColumnResult(name = "isActive",type = String.class),
	                        @ColumnResult(name = "documentUpload",type = String.class),
	                        @ColumnResult(name = "description",type = String.class),
	                        @ColumnResult(name = "effectiveDate",type = String.class),
	                        @ColumnResult(name = "vehicleRegNo",type = String.class),
	                        @ColumnResult(name = "vehiclepollutionId",type = Integer.class),
	                        @ColumnResult(name = "pollutionValidity",type = String.class),
	                        @ColumnResult(name = "isPollutionValid",type = String.class),
	                        @ColumnResult(name = "isPollutionSubmitted",type = String.class),
	                        @ColumnResult(name = "vehiclefitnessId",type = Integer.class),
	                        @ColumnResult(name = "isFitnessValid",type = String.class),
	                        @ColumnResult(name = "isFitnessSubmitted",type = String.class),
	                        @ColumnResult(name = "fitnessValidity",type = String.class),
	                        @ColumnResult(name = "vehiclepermitId",type = Integer.class),
	                        @ColumnResult(name = "permitValidity",type = String.class),
	                        @ColumnResult(name = "isPermitValid",type = String.class),
	                        @ColumnResult(name = "isPermitSubmitted",type = String.class),
	                        @ColumnResult(name = "vehicleroadtaxId",type = Integer.class),
	                        @ColumnResult(name = "roadTaxValidity",type = String.class),
	                        @ColumnResult(name = "isRoadTaxValid",type = String.class),
	                        @ColumnResult(name = "isRoadTaxSubmitted",type = String.class),
	                        @ColumnResult(name = "vehicleInsuranceId",type = Integer.class),
	                        @ColumnResult(name = "vehicleNumber",type = String.class),
	                        @ColumnResult(name = "vendorName",type = String.class),
	                        @ColumnResult(name = "basicPremium",type = String.class),
	                        @ColumnResult(name = "insuranceCompanyName",type = String.class),
	                        @ColumnResult(name = "insuranceValidUpto",type = String.class),
	                        @ColumnResult(name = "isInsuranceSubmitted",type = String.class),
	                        @ColumnResult(name = "isInsuranceValid",type = String.class),
	                        @ColumnResult(name = "remarks",type = String.class),
	                        @ColumnResult(name = "taxes",type = String.class),
	                        @ColumnResult(name = "totalAmount",type = String.class)
	                        })),
	 
	 
	 @SqlResultSetMapping(
	            name = "VehicleDropDownmapping",
	            classes = @ConstructorResult(
	                    targetClass = VehicleDropDown.class,
	                    columns = {
	                        @ColumnResult(name = "VehicleId",type = Integer.class),
	                        @ColumnResult(name = "VehicleNumber",type = String.class)
	                        })),
	 
	 
	 
	 @SqlResultSetMapping(
	            name = "MParameterValidityDatesmapping",
	            classes = @ConstructorResult(
	                    targetClass = MParameterValidityDates.class,
	                    columns = {
	                        @ColumnResult(name = "PollutionValidityDate",type = String.class),
	                        @ColumnResult(name = "InsureanceValidityDate",type = String.class),
	                        @ColumnResult(name = "FitnessValidityDate",type = String.class),
	                        @ColumnResult(name = "PermitValidityDate",type = String.class),
	                        @ColumnResult(name = "RoadValidityDate",type = String.class)
	                        })),
	 
	 
	 
	 
	 @SqlResultSetMapping(
	            name = "MParameterValidityPercentmapping",
	            classes = @ConstructorResult(
	                    targetClass = MParameterValidityPercent.class,
	                    columns = {
	                    		@ColumnResult(name = "TotalVehicles",type = String.class),	
	                        @ColumnResult(name = "RoadTaxValidity",type = String.class),
	                        @ColumnResult(name = "fitnessValidity",type = String.class),
	                        @ColumnResult(name = "InsuranceValidity",type = String.class),
	                        @ColumnResult(name = "PermitValidity",type = String.class),
	                        @ColumnResult(name = "PollutionValidity",type = String.class)
	                        }))

	 
})




@Table(name="VEHICLEREG_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehicleRegId")
public class VehicleReg implements Serializable{

	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLEREG_ID")
	private int vehicleRegId;
	
	@Column(name = "VENDOR_ID")
	private int vendorId;
	
	@Column(name = "VEHICLE_REG_NO")
	private String vehicleRegNo;
	
	@Column(name = "MANUFACTURE")
	private String manufacture;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "MANUFACTURE_DATE")
	private Date manufactureDate;
	
	@Column(name = "SEATING_CAPACITY")
	private int seatingCapaciy;
	
	@Column(name = "DESCRIPTION")
	private String description;
	
	@Column(name = "IS_ACTIVE")
	private Boolean isActive;
	
	@JsonFormat(pattern = "yyyy-MM-dd")
	@Temporal(TemporalType.DATE)
	@Column(name = "EFFECTIVE_DATE")
	private Date effectiveDate;
	
	@Column(name="UNIT_ID")
	private Integer unitID;
	
	@Column(name="VEHICLE_TYPE")
	private String vehicleType;

	@Column(name="DOCUMENT_UPLOAD")
	private String documentUpload;

	public int getVehicleRegId() {
		return vehicleRegId;
	}

	public void setVehicleRegId(int vehicleRegId) {
		this.vehicleRegId = vehicleRegId;
	}

	public int getVendorId() {
		return vendorId;
	}

	public void setVendorId(int vendorId) {
		this.vendorId = vendorId;
	}

	public String getVehicleRegNo() {
		return vehicleRegNo;
	}

	public void setVehicleRegNo(String vehicleRegNo) {
		this.vehicleRegNo = vehicleRegNo;
	}

	public String getManufacture() {
		return manufacture;
	}

	public void setManufacture(String manufacture) {
		this.manufacture = manufacture;
	}

	public Date getManufactureDate() {
		return manufactureDate;
	}

	public void setManufactureDate(Date manufactureDate) {
		this.manufactureDate = manufactureDate;
	}

	public int getSeatingCapaciy() {
		return seatingCapaciy;
	}

	public void setSeatingCapaciy(int seatingCapaciy) {
		this.seatingCapaciy = seatingCapaciy;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Boolean getIsActive() {
		return isActive;
	}

	public void setIsActive(Boolean isActive) {
		this.isActive = isActive;
	}

	public Date getEffectiveDate() {
		return effectiveDate;
	}

	public void setEffectiveDate(Date effectiveDate) {
		this.effectiveDate = effectiveDate;
	}

	public Integer getUnitID() {
		return unitID;
	}

	public void setUnitID(Integer unitID) {
		this.unitID = unitID;
	}

	public String getVehicleType() {
		return vehicleType;
	}

	public void setVehicleType(String vehicleType) {
		this.vehicleType = vehicleType;
	}

	public String getDocumentUpload() {
		return documentUpload;
	}

	public void setDocumentUpload(String documentUpload) {
		this.documentUpload = documentUpload;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((description == null) ? 0 : description.hashCode());
		result = prime * result + ((documentUpload == null) ? 0 : documentUpload.hashCode());
		result = prime * result + ((effectiveDate == null) ? 0 : effectiveDate.hashCode());
		result = prime * result + ((isActive == null) ? 0 : isActive.hashCode());
		result = prime * result + ((manufacture == null) ? 0 : manufacture.hashCode());
		result = prime * result + ((manufactureDate == null) ? 0 : manufactureDate.hashCode());
		result = prime * result + seatingCapaciy;
		result = prime * result + ((unitID == null) ? 0 : unitID.hashCode());
		result = prime * result + vehicleRegId;
		result = prime * result + ((vehicleRegNo == null) ? 0 : vehicleRegNo.hashCode());
		result = prime * result + ((vehicleType == null) ? 0 : vehicleType.hashCode());
		result = prime * result + vendorId;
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
		VehicleReg other = (VehicleReg) obj;
		if (description == null) {
			if (other.description != null)
				return false;
		} else if (!description.equals(other.description))
			return false;
		if (documentUpload == null) {
			if (other.documentUpload != null)
				return false;
		} else if (!documentUpload.equals(other.documentUpload))
			return false;
		if (effectiveDate == null) {
			if (other.effectiveDate != null)
				return false;
		} else if (!effectiveDate.equals(other.effectiveDate))
			return false;
		if (isActive == null) {
			if (other.isActive != null)
				return false;
		} else if (!isActive.equals(other.isActive))
			return false;
		if (manufacture == null) {
			if (other.manufacture != null)
				return false;
		} else if (!manufacture.equals(other.manufacture))
			return false;
		if (manufactureDate == null) {
			if (other.manufactureDate != null)
				return false;
		} else if (!manufactureDate.equals(other.manufactureDate))
			return false;
		if (seatingCapaciy != other.seatingCapaciy)
			return false;
		if (unitID == null) {
			if (other.unitID != null)
				return false;
		} else if (!unitID.equals(other.unitID))
			return false;
		if (vehicleRegId != other.vehicleRegId)
			return false;
		if (vehicleRegNo == null) {
			if (other.vehicleRegNo != null)
				return false;
		} else if (!vehicleRegNo.equals(other.vehicleRegNo))
			return false;
		if (vehicleType == null) {
			if (other.vehicleType != null)
				return false;
		} else if (!vehicleType.equals(other.vehicleType))
			return false;
		if (vendorId != other.vendorId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleReg [vehicleRegId=" + vehicleRegId + ", vendorId=" + vendorId + ", vehicleRegNo=" + vehicleRegNo
				+ ", manufacture=" + manufacture + ", manufactureDate=" + manufactureDate + ", seatingCapaciy="
				+ seatingCapaciy + ", description=" + description + ", isActive=" + isActive + ", effectiveDate="
				+ effectiveDate + ", unitID=" + unitID + ", vehicleType=" + vehicleType + ", documentUpload="
				+ documentUpload + "]";
	}

	
	
}
