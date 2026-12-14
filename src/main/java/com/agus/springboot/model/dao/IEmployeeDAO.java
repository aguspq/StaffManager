package com.agus.springboot.model.dao;

import com.agus.springboot.model.entities.EmployeeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface IEmployeeDAO extends JpaRepository<EmployeeEntity, Integer> {
    Page<EmployeeEntity> findByProjectsIsEmptyAndActiveTrue(Pageable pageable);

    @EntityGraph(attributePaths = {"dept", "projects"})
    Optional<EmployeeEntity> findWithDeptAndProjectsByEmpno(Integer empno);

    @EntityGraph(attributePaths = {"dept"})
    Page<EmployeeEntity> findByActiveTrue(Pageable pageable);
}