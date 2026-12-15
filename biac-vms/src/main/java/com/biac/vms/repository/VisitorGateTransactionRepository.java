package com.biac.vms.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.biac.vms.entity.VisitorGateTransaction;

public interface VisitorGateTransactionRepository extends JpaRepository<VisitorGateTransaction, Integer> {

//	 @Modifying
//	 @Transactional
//	 @Query("update visitor v set v.status=:status where v.visitorId=:visitorId ")
//		void visitorStatusUpdate(@Param("status")String status,@Param("visitorId")int visitorId);
//	
}





