package com.biac.vehicle.fleet.repository;

import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.biac.vehicle.fleet.entity.VehicleInspectionParameter;

public interface VehicleInspectionParameterRepository extends JpaRepository<VehicleInspectionParameter, Integer> {

	
	@Query("select inmaster.inspectionMasterId,inmaster.inspectionParameterId,inmaster.effectiveDate,\r\n" + 
			"inmaster.isActive,inmaster.paramaterParentId,inmaster.remarks,inpramater.inspectionParameterName,inmaster.maxMarks\r\n" + 
			" from VehicleInspectionMaster  inmaster inner join\r\n" + 
			" VehicleInspectionParameter inpramater \r\n" + 
			"on inmaster.inspectionParameterId=inpramater.inspectionParameterId where \r\n" + 
			"inmaster.effectiveDate= :effectiveDate and inmaster.paramaterParentId= :paramaterParentId ")
	public List<Object[]> findByParameterParentIdAndEffectiveDate(int paramaterParentId,Date effectiveDate);
	
	
	
	public List<VehicleInspectionParameter> findByParamaterParentId(int paramaterParentId);
	
}
