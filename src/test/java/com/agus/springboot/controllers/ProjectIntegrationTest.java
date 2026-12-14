package com.agus.springboot.controllers;

import com.agus.springboot.AbstractIntegrationTest;
import com.agus.springboot.dto.AuthLoginRequest;
import com.agus.springboot.dto.AuthResponse;
import com.agus.springboot.model.dao.*;
import com.agus.springboot.model.entities.DeptEntity;
import com.agus.springboot.model.entities.EmployeeEntity;
import com.agus.springboot.model.entities.ProjectEntity;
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
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.ResultMatcher;

import java.util.Set;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@AutoConfigureMockMvc
public class ProjectIntegrationTest extends AbstractIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private IProjectDAO projectDAO;

    @Autowired
    private IUserDAO userDAO;

    @Autowired
    private IEmployeeDAO employeeDAO;

    @Autowired
    private IRoleDAO roleDAO;

    @Autowired
    private IDeptDAO deptDAO;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private ObjectMapper objectMapper;

    EmployeeEntity employee;
    EmployeeEntity inactiveEmployee;

    ProjectEntity project1;
    ProjectEntity project2;
    ProjectEntity project3;
    ProjectEntity project4;
    ProjectEntity inactiveProject;

    @BeforeEach
    void setUp(){
        employeeDAO.deleteAll();
        projectDAO.deleteAll();
        deptDAO.deleteAll();
        userDAO.deleteAll();

        DeptEntity dept1 = new DeptEntity("IT", "Alicante", true);
        deptDAO.save(dept1);

        employee = employeeDAO.save(new EmployeeEntity("Agustin", "Dev", dept1));

        inactiveEmployee = new EmployeeEntity("Jose", "Dev", dept1);
        inactiveEmployee.setActive(false);
        employeeDAO.save(inactiveEmployee);

        project1 = projectDAO.save(new ProjectEntity());
        project2 = projectDAO.save(new ProjectEntity());
        project3 = projectDAO.save(new ProjectEntity());
        project4 = projectDAO.save(new ProjectEntity());

        inactiveProject = new ProjectEntity();
        inactiveProject.setIsActive(false);
        projectDAO.save(inactiveProject);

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
        System.out.println("user Password: " + user.getPassword());
        userDAO.save(user);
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
    void shouldRejectRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api-rest/projects"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldAssignProjectToEmployee() throws Exception{
        AuthResponse authResponseToken = obtainJtwToken();
        int idEmployee = employee.getEmpno();
        int idProject = project1.getId();

//        mockMvc
        assignProject(idProject, idEmployee, authResponseToken, status().isNoContent());

        getEmployee(idEmployee, authResponseToken)
                .andExpect(jsonPath("$.projectDTOSet.length()").value(1))
                .andExpect(jsonPath("$.projectDTOSet[0].id").value(idProject));

    }

    private void assignProject(int idProject, int idEmployee, AuthResponse authResponseToken, ResultMatcher expectedStatus) throws Exception{
        mockMvc.perform(patch("/api-rest/projects/{projectId}/employees/{employeeId}", idProject, idEmployee)
                        .header("Authorization", "Bearer " + authResponseToken.jwt())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(expectedStatus);
    }

    private ResultActions getEmployee(int idEmployee, AuthResponse authResponseToken) throws Exception {
        return mockMvc.perform(get("/api-rest/employees/{id}", idEmployee)
                        .header("Authorization", "Bearer " + authResponseToken.jwt())
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void shouldAssign3ProjectsToEmployee() throws Exception{
        AuthResponse authResponseToken = obtainJtwToken();
        int idEmployee = employee.getEmpno();

        assignProject(project1.getId(), idEmployee, authResponseToken, status().isNoContent());
        assignProject(project2.getId(), idEmployee, authResponseToken, status().isNoContent());
        assignProject(project3.getId(), idEmployee, authResponseToken, status().isNoContent());


        getEmployee(idEmployee, authResponseToken)
                .andExpect(jsonPath("$.projectDTOSet.length()").value(3))
                .andExpect(jsonPath("$.projectDTOSet[*].id",
                        containsInAnyOrder(
                                project1.getId(),
                                project2.getId(),
                                project3.getId()
                        )));
    }


    @Test
    void shouldFailWhenAssign4ProjectsToEmployee() throws Exception{
        AuthResponse authResponseToken = obtainJtwToken();
        int idEmployee = employee.getEmpno();

        assignProject(project1.getId(), idEmployee, authResponseToken, status().isNoContent());
        assignProject(project2.getId(), idEmployee, authResponseToken, status().isNoContent());
        assignProject(project3.getId(), idEmployee, authResponseToken, status().isNoContent());
        assignProject(project4.getId(), idEmployee, authResponseToken, status().isBadRequest());

        getEmployee(idEmployee, authResponseToken)
                .andExpect(jsonPath("$.projectDTOSet.length()").value(3));

    }

    @Test
    void shouldFailWhenAssignInactiveProject() throws Exception{
        AuthResponse authResponseToken = obtainJtwToken();
        int idEmployee = employee.getEmpno();

        assignProject(project1.getId(), idEmployee, authResponseToken, status().isNoContent());
        assignProject(inactiveProject.getId(), idEmployee, authResponseToken, status().isBadRequest());

        getEmployee(idEmployee, authResponseToken)
                .andExpect(jsonPath("$.projectDTOSet.length()").value(1));

    }

    @Test
    void shouldFailWhenAssignToInactiveEmployee() throws Exception{
        AuthResponse authResponseToken = obtainJtwToken();
        int idEmployee = inactiveEmployee.getEmpno();

        assignProject(project1.getId(), idEmployee, authResponseToken, status().isBadRequest());

    }


}
