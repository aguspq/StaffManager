package com.agus.springboot.controllers;

import com.agus.springboot.AbstractIntegrationTest;
import com.agus.springboot.dto.AuthLoginRequest;
import com.agus.springboot.dto.AuthResponse;
import com.agus.springboot.dto.DepartmentDTO;
import com.agus.springboot.model.dao.IDeptDAO;
import com.agus.springboot.model.dao.IEmployeeDAO;
import com.agus.springboot.model.dao.IRoleDAO;
import com.agus.springboot.model.dao.IUserDAO;
import com.agus.springboot.model.entities.DeptEntity;
import com.agus.springboot.model.entities.security.RoleEntity;
import com.agus.springboot.model.entities.security.RoleEnum;
import com.agus.springboot.model.entities.security.UserEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
class DepartmentIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IUserDAO userDAO;

    @Autowired
    private IDeptDAO deptDAO;

    @Autowired
    private IRoleDAO roleDAO;

    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private IEmployeeDAO employeeDAO;

    @BeforeEach
    void setUp() {
        employeeDAO.deleteAll();
        deptDAO.deleteAll();
        userDAO.deleteAll();

        RoleEntity roleEntity = roleDAO.findByRoleEnum(RoleEnum.ADMIN)
                .orElseGet(() -> {
                    RoleEntity newRole = new RoleEntity();
                    newRole.setRoleEnum(RoleEnum.ADMIN);
                    return roleDAO.save(newRole);
                });

        UserEntity user = new UserEntity();
        user.setUsername("admin_test");
        user.setPassword(passwordEncoder.encode("1234"));
        user.setEnabled(true);
        user.setAccountNoExpired(true);
        user.setAccountNoLocked(true);
        user.setCredentialNoExpired(true);
        user.setRoles(Set.of(roleEntity));

        userDAO.save(user);
    }

    @Test
    void shouldRejectRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api-rest/dept"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldLoginAndAccessProtectedEndpoint() throws Exception {
        AuthLoginRequest loginRequest = new AuthLoginRequest("admin_test", "1234");

        String loginResponseJson = mockMvc.perform(post("/auth/log-in")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AuthResponse authResponse = objectMapper.readValue(loginResponseJson, AuthResponse.class);

        mockMvc.perform(get("/api-rest/dept")
                .header("Authorization", "Bearer " + authResponse.jwt()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());


    }

    private AuthResponse obtainJtwToken() throws Exception{
        AuthLoginRequest loginRequest = new AuthLoginRequest("admin_test", "1234");

        String loginResponseJson = mockMvc.perform(post("/auth/log-in")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginRequest)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        AuthResponse authResponse = objectMapper.readValue(loginResponseJson, AuthResponse.class);

        return authResponse;
    }

    @Test
    void shouldCreateDepartment() throws Exception{
        AuthResponse authResponseToken = obtainJtwToken();

        DepartmentDTO departmentDTO = new DepartmentDTO();
        departmentDTO.setName("IT");
        departmentDTO.setLocation("Alicante");

        mockMvc.perform(post("/api-rest/dept")
                .header("Authorization", "Bearer " + authResponseToken.jwt())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(departmentDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("IT"))
                .andExpect(jsonPath("$.location").value("Alicante"));

    }

    @Test
    void shouldDeleteDepartment() throws Exception{
        AuthResponse authResponseToken = obtainJtwToken();

        DeptEntity deptEntity = new DeptEntity();
        deptDAO.save(deptEntity);

        mockMvc.perform(delete("/api-rest/dept/{id}", deptEntity.getDeptno())
                .header("Authorization", "Bearer " + authResponseToken.jwt())
                .contentType(MediaType.APPLICATION_JSON))
//                .content(objectMapper.writeValueAsString(idToDelete)))
                .andExpect(status().isNoContent());
    }

}
