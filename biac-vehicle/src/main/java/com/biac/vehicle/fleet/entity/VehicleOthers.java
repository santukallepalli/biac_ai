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
@Table(name="VEHICLE_OTHERS_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vehicleOthersId")

public class VehicleOthers implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VEHICLE_OTHERS_ID")
	private int vehicleOthersId;
	
	@Column(name="DRIVER_NAME")
	private String driverName;
	
	@Column(name="DRIVER_IDENTITY_TYPE")
	private String driverIdentityType;
	
	@Column(name="DRIVER_IDENTITY_NO")
	private String driverIdentityNo;
	
	@Column(name="DRIVER_PHONE_NO")
	private String driverPhoneNo;
	
	@Column(name="OPTING_DRIVER_NAME")
	private String optingDriverName;
	
//	@Column(name="OPTING_DRIVER_AADHAR_NO")
//	private String optingDriverAadharNo;
//	
	@Column(name="UNIT_ID")
	private int unitID;
	
	@Column(name = "VENDOR_ID")
	private int vendorId;

	@Column(name="STATUS")
	private String status;
	
	@Column(name="REGISTRATION_ID")
	private int registrationId;
	
	@Column(name="REMARKS")
	private String remarks;
	
	@Column(name="OPTING_DRIVER_IDENTITY_NO")
	private String optingDriverIdentityNo;
	
	@Column(name="VEHICLE_FOR")
	private String vehicleFor;
	
	@Column(name="OPTING_DRIVER_IDENTITY_TYPE")
	private String optingDriverIdentityType;
	
	@Column(name="OPTING_DRIVER_PHONE_NO")
	private String optingDriverPhoneNo;

	public int getVehicleOthersId() {
		return vehicleOthersId;
	}

	public void setVehicleOthersId(int vehicleOthersId) {
		this.vehicleOthersId = vehicleOthersId;
	}

	public String getDriverName() {
		return driverName;
	}

	public void setDriverName(String driverName) {
		this.driverName = driverName;
	}

	public String getDriverIdentityType() {
		return driverIdentityType;
	}

	public void setDriverIdentityType(String driverIdentityType) {
		this.driverIdentityType = driverIdentityType;
	}

	public String getDriverIdentityNo() {
		return driverIdentityNo;
	}

	public void setDriverIdentityNo(String driverIdentityNo) {
		this.driverIdentityNo = driverIdentityNo;
	}

	public String getDriverPhoneNo() {
		return driverPhoneNo;
	}

	public void setDriverPhoneNo(String driverPhoneNo) {
		this.driverPhoneNo = driverPhoneNo;
	}

	public String getOptingDriverName() {
		return optingDriverName;
	}

	public void setOptingDriverName(String optingDriverName) {
		this.optingDriverName = optingDriverName;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	public int getVendorId() {
		return vendorId;
	}

	public void setVendorId(int vendorId) {
		this.vendorId = vendorId;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getRegistrationId() {
		return registrationId;
	}

	public void setRegistrationId(int registrationId) {
		this.registrationId = registrationId;
	}

	public String getRemarks() {
		return remarks;
	}

	public void setRemarks(String remarks) {
		this.remarks = remarks;
	}

	public String getOptingDriverIdentityNo() {
		return optingDriverIdentityNo;
	}

	public void setOptingDriverIdentityNo(String optingDriverIdentityNo) {
		this.optingDriverIdentityNo = optingDriverIdentityNo;
	}

	public String getVehicleFor() {
		return vehicleFor;
	}

	public void setVehicleFor(String vehicleFor) {
		this.vehicleFor = vehicleFor;
	}

	public String getOptingDriverIdentityType() {
		return optingDriverIdentityType;
	}

	public void setOptingDriverIdentityType(String optingDriverIdentityType) {
		this.optingDriverIdentityType = optingDriverIdentityType;
	}

	public String getOptingDriverPhoneNo() {
		return optingDriverPhoneNo;
	}

	public void setOptingDriverPhoneNo(String optingDriverPhoneNo) {
		this.optingDriverPhoneNo = optingDriverPhoneNo;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((driverIdentityNo == null) ? 0 : driverIdentityNo.hashCode());
		result = prime * result + ((driverIdentityType == null) ? 0 : driverIdentityType.hashCode());
		result = prime * result + ((driverName == null) ? 0 : driverName.hashCode());
		result = prime * result + ((driverPhoneNo == null) ? 0 : driverPhoneNo.hashCode());
		result = prime * result + ((optingDriverIdentityNo == null) ? 0 : optingDriverIdentityNo.hashCode());
		result = prime * result + ((optingDriverIdentityType == null) ? 0 : optingDriverIdentityType.hashCode());
		result = prime * result + ((optingDriverName == null) ? 0 : optingDriverName.hashCode());
		result = prime * result + ((optingDriverPhoneNo == null) ? 0 : optingDriverPhoneNo.hashCode());
		result = prime * result + registrationId;
		result = prime * result + ((remarks == null) ? 0 : remarks.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((vehicleFor == null) ? 0 : vehicleFor.hashCode());
		result = prime * result + vehicleOthersId;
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
		VehicleOthers other = (VehicleOthers) obj;
		if (driverIdentityNo == null) {
			if (other.driverIdentityNo != null)
				return false;
		} else if (!driverIdentityNo.equals(other.driverIdentityNo))
			return false;
		if (driverIdentityType == null) {
			if (other.driverIdentityType != null)
				return false;
		} else if (!driverIdentityType.equals(other.driverIdentityType))
			return false;
		if (driverName == null) {
			if (other.driverName != null)
				return false;
		} else if (!driverName.equals(other.driverName))
			return false;
		if (driverPhoneNo == null) {
			if (other.driverPhoneNo != null)
				return false;
		} else if (!driverPhoneNo.equals(other.driverPhoneNo))
			return false;
		if (optingDriverIdentityNo == null) {
			if (other.optingDriverIdentityNo != null)
				return false;
		} else if (!optingDriverIdentityNo.equals(other.optingDriverIdentityNo))
			return false;
		if (optingDriverIdentityType == null) {
			if (other.optingDriverIdentityType != null)
				return false;
		} else if (!optingDriverIdentityType.equals(other.optingDriverIdentityType))
			return false;
		if (optingDriverName == null) {
			if (other.optingDriverName != null)
				return false;
		} else if (!optingDriverName.equals(other.optingDriverName))
			return false;
		if (optingDriverPhoneNo == null) {
			if (other.optingDriverPhoneNo != null)
				return false;
		} else if (!optingDriverPhoneNo.equals(other.optingDriverPhoneNo))
			return false;
		if (registrationId != other.registrationId)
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
		if (vehicleFor == null) {
			if (other.vehicleFor != null)
				return false;
		} else if (!vehicleFor.equals(other.vehicleFor))
			return false;
		if (vehicleOthersId != other.vehicleOthersId)
			return false;
		if (vendorId != other.vendorId)
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleOthers [vehicleOthersId=" + vehicleOthersId + ", driverName=" + driverName
				+ ", driverIdentityType=" + driverIdentityType + ", driverIdentityNo=" + driverIdentityNo
				+ ", driverPhoneNo=" + driverPhoneNo + ", optingDriverName=" + optingDriverName + ", unitID=" + unitID
				+ ", vendorId=" + vendorId + ", status=" + status + ", registrationId=" + registrationId + ", remarks="
				+ remarks + ", optingDriverIdentityNo=" + optingDriverIdentityNo + ", vehicleFor=" + vehicleFor
				+ ", optingDriverIdentityType=" + optingDriverIdentityType + ", optingDriverPhoneNo="
				+ optingDriverPhoneNo + "]";
	}

				
}
