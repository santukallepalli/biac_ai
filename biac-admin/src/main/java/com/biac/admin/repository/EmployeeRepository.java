package com.biac.admin.repository;

import java.util.List;

import javax.transaction.Transactional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.biac.admin.entity.Employee;

@Repository
public interface EmployeeRepository extends JpaRepository<Employee,Long> {

	@Query("from Employee e where e.unitId=?1 and e.isActive='True'")
	List<Employee> findEmployeesByUnit(Integer unitId);
	
//	@Query("from Employee e where e.email=?1 and e.password=?2")
//	Employee login(String email,String password);

	@Query("from Employee e where e.userName=?1 and e.password=?2")
	Employee login(String userName,String password);

	
	
	@Modifying
	 @Transactional
	@Query("update Employee emp set emp.isActive=:isActive where emp.employeeId=:employeeId")
	void statusEmployeeUpdationById(@Param("employeeId") Long employeeId,@Param("isActive") String isActive);

	@Query("from Employee e where e.email=?1")
	Employee findEmployeesByEmail(String email);
	
}
