package com.agus.springboot.model.dao;

import com.agus.springboot.model.entities.security.RoleEntity;
import com.agus.springboot.model.entities.security.RoleEnum;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface IRoleDAO extends JpaRepository<RoleEntity, Long> {
    Optional<RoleEntity> findByRoleEnum(RoleEnum roleEnum);
}
