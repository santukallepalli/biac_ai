package com.biac.vehicle.fleet.entity;

import java.io.Serializable;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;

@Entity
@Table(name="tblDepartment")
public class VehicleDepartment implements Serializable {
	
	/**
	 * 
	 */
	private static final long serialVersionUID = 1L;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "IdDepartment")
	private int IdDepartment;
	
	@Column(name = "tDescDepartment")
	private String tDescDepartment;

	public int getIdDepartment() {
		return IdDepartment;
	}

	public void setIdDepartment(int idDepartment) {
		IdDepartment = idDepartment;
	}

	public String gettDescDepartment() {
		return tDescDepartment;
	}

	public void settDescDepartment(String tDescDepartment) {
		this.tDescDepartment = tDescDepartment;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + IdDepartment;
		result = prime * result + ((tDescDepartment == null) ? 0 : tDescDepartment.hashCode());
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
		VehicleDepartment other = (VehicleDepartment) obj;
		if (IdDepartment != other.IdDepartment)
			return false;
		if (tDescDepartment == null) {
			if (other.tDescDepartment != null)
				return false;
		} else if (!tDescDepartment.equals(other.tDescDepartment))
			return false;
		return true;
	}

	@Override
	public String toString() {
		return "VehicleDepartment [IdDepartment=" + IdDepartment + ", tDescDepartment=" + tDescDepartment + "]";
	}

	
	
}
