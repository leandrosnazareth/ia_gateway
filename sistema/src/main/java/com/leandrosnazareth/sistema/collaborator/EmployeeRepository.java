package com.leandrosnazareth.sistema.collaborator;

import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface EmployeeRepository extends JpaRepository<Employee, Long> {

	Optional<Employee> findByOidcSubject(String oidcSubject);

	Page<Employee> findByDisplayNameContainingIgnoreCaseOrDepartmentContainingIgnoreCase(
			String name, String department, Pageable pageable);

	@Query("select e from Employee e where "
		+ "exists (select p.id from EmployeePermission p where p.id.employeeId = e.id "
		+ "and p.id.destinationKey = :destination and p.allowed = true)")
	Page<Employee> findWithLlamaAccess(@Param("destination") String destination, Pageable pageable);

	@Query("select e from Employee e where "
		+ "not exists (select p.id from EmployeePermission p where p.id.employeeId = e.id "
		+ "and p.id.destinationKey = :destination and p.allowed = true)")
	Page<Employee> findWithoutLlamaAccess(@Param("destination") String destination, Pageable pageable);

	@Query("select e from Employee e where "
		+ "(lower(e.displayName) like lower(concat('%', :query, '%')) "
		+ "or lower(coalesce(e.department, '')) like lower(concat('%', :query, '%'))) "
		+ "and exists (select p.id from EmployeePermission p where p.id.employeeId = e.id "
		+ "and p.id.destinationKey = :destination and p.allowed = true)")
	Page<Employee> searchWithLlamaAccess(@Param("query") String query,
			@Param("destination") String destination, Pageable pageable);

	@Query("select e from Employee e where "
		+ "(lower(e.displayName) like lower(concat('%', :query, '%')) "
		+ "or lower(coalesce(e.department, '')) like lower(concat('%', :query, '%'))) "
		+ "and not exists (select p.id from EmployeePermission p where p.id.employeeId = e.id "
		+ "and p.id.destinationKey = :destination and p.allowed = true)")
	Page<Employee> searchWithoutLlamaAccess(@Param("query") String query,
			@Param("destination") String destination, Pageable pageable);
}
