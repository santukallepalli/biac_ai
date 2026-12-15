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
@Table(name="REVISED_ROUTES_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "revisedID")
public class RouteRevised implements Serializable{

	
private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "REVISED_ID")
	private Long revisedID;
		
	@Column(name = "ROUTE_ID")
	private Long routeID;
	
	@Column(name = "UNIT_ID")
	private Long unitID; 
	
	@Column(name = "SHIFT_ID")
	private String shiftID; 
	
	@Column(name = "REVISED_DATE")
	private String RevisedDate;
	
	 public Long getRevisedID() {
			return revisedID;
		}

		public void setRevisedID(Long revisedID) {
			this.revisedID = revisedID;
		}

		public Long getRouteID() {
			return routeID;
		}

		public void setRouteID(Long routeID) {
			this.routeID = routeID;
		}

		public Long getUnitID() {
			return unitID;
		}

		public void setUnitID(Long unitID) {
			this.unitID = unitID;
		}

		public String getShiftID() {
			return shiftID;
		}

		public void setShiftID(String shiftID) {
			this.shiftID = shiftID;
		}

		public String getRevisedDate() {
			return RevisedDate;
		}

		public void setRevisedDate(String revisedDate) {
			RevisedDate = revisedDate;
		}
		
		@Override
		public int hashCode() {
			final int prime = 31;
			int result = 1;
			result = prime * result + ((RevisedDate == null) ? 0 : RevisedDate.hashCode());
			result = prime * result + ((revisedID == null) ? 0 : revisedID.hashCode());
			result = prime * result + ((routeID == null) ? 0 : routeID.hashCode());
			result = prime * result + ((shiftID == null) ? 0 : shiftID.hashCode());
			result = prime * result + ((unitID == null) ? 0 : unitID.hashCode());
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
			RouteRevised other = (RouteRevised) obj;
			if (RevisedDate == null) {
				if (other.RevisedDate != null)
					return false;
			} else if (!RevisedDate.equals(other.RevisedDate))
				return false;
			if (revisedID == null) {
				if (other.revisedID != null)
					return false;
			} else if (!revisedID.equals(other.revisedID))
				return false;
			if (routeID == null) {
				if (other.routeID != null)
					return false;
			} else if (!routeID.equals(other.routeID))
				return false;
			if (shiftID == null) {
				if (other.shiftID != null)
					return false;
			} else if (!shiftID.equals(other.shiftID))
				return false;
			if (unitID == null) {
				if (other.unitID != null)
					return false;
			} else if (!unitID.equals(other.unitID))
				return false;
			return true;
		}
		
		@Override
		public String toString() {
			return "RouteRevised [revisedID=" + revisedID + ", routeID=" + routeID + ", unitID=" + unitID + ", shiftID="
					+ shiftID + ", RevisedDate=" + RevisedDate + "]";
		}

	

}

