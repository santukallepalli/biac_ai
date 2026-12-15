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
@Table(name="ROUTE_MASTER_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "routeID")
public class RouteMaster implements Serializable{

	
private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ROUTE_ID")
	private Long routeID;
	
	
	

	

	@Column(name = "UNID_ID")
	private Long unitID;
	
	@Column(name = "ROUTE_NAME")
	private String route_name; 
	
	@Column(name = "ROUTE_CODE")
	private String routecode; 
	
	@Column(name = "IS_ACTIVE")
	private Boolean isactive;
	
	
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

	public String getRoute_name() {
		return route_name;
	}

	public void setRoute_name(String route_name) {
		this.route_name = route_name;
	}

	public String getRoutecode() {
		return routecode;
	}

	public void setRoutecode(String routecode) {
		this.routecode = routecode;
	}

	public Boolean getIsactive() {
		return isactive;
	}

	public void setIsactive(Boolean isactive) {
		this.isactive = isactive;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((isactive == null) ? 0 : isactive.hashCode());
		result = prime * result + ((routeID == null) ? 0 : routeID.hashCode());
		result = prime * result + ((route_name == null) ? 0 : route_name.hashCode());
		result = prime * result + ((routecode == null) ? 0 : routecode.hashCode());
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
		RouteMaster other = (RouteMaster) obj;
		if (isactive == null) {
			if (other.isactive != null)
				return false;
		} else if (!isactive.equals(other.isactive))
			return false;
		if (routeID == null) {
			if (other.routeID != null)
				return false;
		} else if (!routeID.equals(other.routeID))
			return false;
		if (route_name == null) {
			if (other.route_name != null)
				return false;
		} else if (!route_name.equals(other.route_name))
			return false;
		if (routecode == null) {
			if (other.routecode != null)
				return false;
		} else if (!routecode.equals(other.routecode))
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
		return "RouteMaster [routeID=" + routeID + ", unitID=" + unitID + ", route_name=" + route_name + ", routecode="
				+ routecode + ", isactive=" + isactive + "]";
	}

}
