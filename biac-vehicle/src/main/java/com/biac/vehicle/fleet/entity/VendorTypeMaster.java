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
@Table(name="VENDOR_TYPE_MASTER_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "vendorTypeMasterId")
public class VendorTypeMaster implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "VENDOR_TYPEMASTER_ID")
	private Long vendorTypeMasterId;
	
	@Column(name="VENDOR_TYPE")
	private String vendorType;
	
	@Column(name="DESCRIPTION")
	private String description;
	
	@Column(name="STATUS")
	private String status;
	
	@Column(name="UNIT_ID")
	private int unitID;

	public Long getVendorTypeMasterId() {
		return vendorTypeMasterId;
	}

	public void setVendorTypeMasterId(Long vendorTypeMasterId) {
		this.vendorTypeMasterId = vendorTypeMasterId;
	}

	public String getVendorType() {
		return vendorType;
	}

	public void setVendorType(String vendorType) {
		this.vendorType = vendorType;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public int getUnitID() {
		return unitID;
	}

	public void setUnitID(int unitID) {
		this.unitID = unitID;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((description == null) ? 0 : description.hashCode());
		result = prime * result + ((status == null) ? 0 : status.hashCode());
		result = prime * result + unitID;
		result = prime * result + ((vendorType == null) ? 0 : vendorType.hashCode());
		result = prime * result + ((vendorTypeMasterId == null) ? 0 : vendorTypeMasterId.hashCode());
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
		VendorTypeMaster other = (VendorTypeMaster) obj;
		if (description == null) {
			if (other.description != null)
				return false;
		} else if (!description.equals(other.description))
			return false;
		if (status == null) {
			if (other.status != null)
				return false;
		} else if (!status.equals(other.status))
			return false;
		if (unitID != other.unitID)
			return false;
		if (vendorType == null) {
			if (other.vendorType != null)
				return false;
		} else if (!vendorType.equals(other.vendorType))
			return false;
		if (vendorTypeMasterId == null) {
			if (other.vendorTypeMasterId != null)
				return false;
		} else if (!vendorTypeMasterId.equals(other.vendorTypeMasterId))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VendorTypeMaster [vendorTypeMasterId=" + vendorTypeMasterId + ", vendorType=" + vendorType
				+ ", description=" + description + ", status=" + status + ", unitID=" + unitID + "]";
	}

	
	
	
}
