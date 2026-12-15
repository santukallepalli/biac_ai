package com.biac.vms.repository;

import java.math.BigInteger;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.biac.vms.entity.VisitingDetails;

public interface VisitingDetailsRepository extends JpaRepository<VisitingDetails, BigInteger> {

	@Query("from VisitingDetails v where v.visitorDetailsId=?1")
	VisitingDetails findById(Long visitorDetailsId);
	
	@Query("from VisitingDetails v inner join Visitor vt on vt.visitorId=v.visitor.visitorId  where v.visitor.visitorId=?1")
	VisitingDetails findByIdVisitorID(Long visitorDetailsId);
	//VisitingDetails saveVisitingDetails(VisitingDetails visitingdetails);
	
    @Query(value = "SELECT vd.visitingCompanyId, vd.visitinDe from parents p inner join children c on c.id=p.childId where TIMESTAMPDIFF(SECOND, p.ts, CURRENT_TIMESTAMP) < :visitorId", nativeQuery = true)
    public Object[][] findVisitingDetailsByVisitorId(Long visitorId);

}
