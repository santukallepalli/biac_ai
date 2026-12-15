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

import com.biac.vehicle.fleet.model.MRouteListDetails;
import com.biac.vehicle.fleet.model.MUnitMaster;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIdentityInfo;
import com.fasterxml.jackson.annotation.ObjectIdGenerators;

@Entity
@SqlResultSetMappings({
	   
	 @SqlResultSetMapping(
	            name = "UnitNameMapping",
	            classes = @ConstructorResult(
	                    targetClass = MUnitMaster.class,
	                    columns = {
	                       
	                        @ColumnResult(name = "Unit_ID",type = Long.class),
	                        @ColumnResult(name = "Unit_Name",type = String.class),
	                      
	                       
	                        })),
	 
	 @SqlResultSetMapping(
	            name = "RouteNameMapping",
	            classes = @ConstructorResult(
	                    targetClass = MRouteListDetails.class,
	                    columns = {
	                       
	                        @ColumnResult(name = "Route_ID",type = Long.class),
	                        @ColumnResult(name = "Route_Name",type = String.class),
	                        @ColumnResult(name = "IsIn",type = Integer.class),
	                        @ColumnResult(name = "Disb",type = Integer.class),
	                        @ColumnResult(name = "RevisedID",type = String.class),
	                       
	                        }))
	 
	 
	 
	 
	
	 
	 
})
@Table(name="ROUTE_TRANS_TBL")
@JsonIdentityInfo(generator = ObjectIdGenerators.PropertyGenerator.class, property = "routetransID")
public class RouteTrans implements Serializable{

	
private static final long serialVersionUID = 1L;
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "ROUTE_TRANS_ID")
	private Long routetransID;
	
	
	@Column(name = "ROUTE_ID")
	private Long routeID;
	
	
	@Column(name = "ID_READER")
	private Long idreader;
	
	
	@Column(name = "TRANS_DATETIME")
	private String transDateTime;
	
	public Long getRoutetransID() {
		return routetransID;
	}


	public void setRoutetransID(Long routetransID) {
		this.routetransID = routetransID;
	}


	public Long getRouteID() {
		return routeID;
	}


	public void setRouteID(Long routeID) {
		this.routeID = routeID;
	}


	public Long getIdreader() {
		return idreader;
	}


	public void setIdreader(Long idreader) {
		this.idreader = idreader;
	}


	public String getTransDateTime() {
		return transDateTime;
	}


	public void setTransDateTime(String transDateTime) {
		this.transDateTime = transDateTime;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((idreader == null) ? 0 : idreader.hashCode());
		result = prime * result + ((routeID == null) ? 0 : routeID.hashCode());
		result = prime * result + ((routetransID == null) ? 0 : routetransID.hashCode());
		result = prime * result + ((transDateTime == null) ? 0 : transDateTime.hashCode());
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
		RouteTrans other = (RouteTrans) obj;
		if (idreader == null) {
			if (other.idreader != null)
				return false;
		} else if (!idreader.equals(other.idreader))
			return false;
		if (routeID == null) {
			if (other.routeID != null)
				return false;
		} else if (!routeID.equals(other.routeID))
			return false;
		if (routetransID == null) {
			if (other.routetransID != null)
				return false;
		} else if (!routetransID.equals(other.routetransID))
			return false;
		if (transDateTime == null) {
			if (other.transDateTime != null)
				return false;
		} else if (!transDateTime.equals(other.transDateTime))
			return false;
		return true;
	}
	
	@Override
	public String toString() {
		return "RouteTrans [routetransID=" + routetransID + ", routeID=" + routeID + ", idreader=" + idreader
				+ ", transDateTime=" + transDateTime + "]";
	}
}
