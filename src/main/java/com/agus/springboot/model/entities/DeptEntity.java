package com.agus.springboot.model.entities;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "dept")
public class DeptEntity {
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    @Column(name = "deptno")
    private Integer deptno;
    @Column(name = "dname")
    private String name;
    @Column(name = "loc")
    private String loc;
    @Column(name = "isactive")
    private Boolean isActive = true;
    //    @OneToMany(mappedBy = "dept", cascade = CascadeType.ALL)
    @OneToMany(mappedBy = "dept", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<EmployeeEntity> employees = new HashSet<>(); // Inicialize ALLWAYS!!!

    public DeptEntity() {

    }

    public DeptEntity(String name, String loc, Boolean isActive) {
        this.name = name;
        this.loc = loc;
        this.isActive = isActive;
        this.employees = new HashSet<>();
    }


    public Integer getDeptno() {
        return deptno;
    }

    public void setDeptno(Integer deptno) {
        this.deptno = deptno;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLoc() {
        return loc;
    }

    public void setLoc(String loc) {
        this.loc = loc;
    }

    public Set<EmployeeEntity> getEmployees() {
        return employees;
    }

    public void setEmployees(Set<EmployeeEntity> employees) {
        this.employees = employees;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DeptEntity that)) return false;
        return Objects.equals(getDeptno(), that.getDeptno()) && Objects.equals(getName(), that.getName()) && Objects.equals(getLoc(), that.getLoc());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getDeptno(), getName(), getLoc());
    }
}
