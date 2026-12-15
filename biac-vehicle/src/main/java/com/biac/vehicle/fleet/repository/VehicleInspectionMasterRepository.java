package com.biac.vehicle.fleet.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.biac.vehicle.fleet.entity.VehicleInspectionMaster;

@Repository
public interface VehicleInspectionMasterRepository extends JpaRepository<VehicleInspectionMaster,Integer> {

	public List<VehicleInspectionMaster> findByParamaterParentId(int paramaterParentId);
	
	// List<VehicleInspectionMaster> findByParamaterParentIdAndCreateDate(Date createDate,int paramaterParentId);

//	@Query(value = "from VehicleInspectionMaster m where effectiveDate BETWEEN :effectiveDate AND :effectiveToDate")
	
	
	
//	@Query("select inmaster.inspectionMasterId,inmaster.inspectionParameterId,inmaster.isActive,inmaster.paramaterParentId,"
//			+ "inmaster.remarks,inpramater.inspectionParameterName,inmaster.maxMarks from VehicleInspectionMaster "
//			+ " inmaster inner join VehicleInspectionParameter inpramater \r\n" + 
//			"on inmaster.inspectionParameterId=inpramater.inspectionParameterId \r\n" + 
//			"where inmaster.paramaterParentId=:paramaterParentId and curdate() between inmaster.effectiveDate and inmaster.effectiveToDate")

	
	
	@Query("select inmaster.inspectionMasterId,inmaster.inspectionParameterId,inmaster.isActive,inmaster.paramaterParentId,	"
			+ "inmaster.remarks,inpramater.inspectionParameterName,inmaster.maxMarks,inmaster.effectiveDate,inmaster.effectiveToDate from VehicleInspectionMaster inmaster"
			+ " inner join VehicleInspectionParameter inpramater on inmaster.inspectionParameterId=inpramater.inspectionParameterId	"
			+ "where inmaster.paramaterParentId=:paramaterParentId ORDER BY inmaster.effectiveDate Desc")
	List<Object[]> findByEffectivedateAndEffectiveTodate(@Param("paramaterParentId")int paramaterParentId);

	
	
	
	@Query("select inmaster.inspectionMasterId,inmaster.inspectionParameterId,inmaster.isActive,inmaster.paramaterParentId,	"
			+ "inmaster.remarks,inpramater.inspectionParameterName,inmaster.maxMarks from VehicleInspectionMaster inmaster" 
			+ " inner join VehicleInspectionParameter inpramater on inmaster.inspectionParameterId=inpramater.inspectionParameterId	"
			+ "where inmaster.paramaterParentId=:paramaterParentId and inmaster.effectiveDate = :effectiveDate")
	List<Object[]> findByCurrentDateBetweenEffectivedateAndEffectiveTodate(@Param("paramaterParentId")int paramaterParentId);
	
	
	
	@Query(value="select * from  vehicle_inspection_master_tbl   where parameter_parent_id= :paramaterParentId order by effective_to_date desc limit 1",nativeQuery = true)
	VehicleInspectionMaster  findByEffectiveToDateByParameterParentId(@Param("paramaterParentId")int paramaterParentId);
	
}
