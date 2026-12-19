package com.civicpulse.reporting.entity;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
@Entity @Table(name="department_stats")
public class DepartmentStat {
    @Id private String department;
    private long resolvedCount;
    private long withinSlaCount;
    private long totalHours;
    protected DepartmentStat() {}
    public DepartmentStat(String department){this.department=department;}
    public void addResolution(boolean withinSla,long hours){resolvedCount++;if(withinSla)withinSlaCount++;totalHours+=Math.max(0,hours);}
    public String getDepartment(){return department;} public long getResolvedCount(){return resolvedCount;}
    public long getWithinSlaCount(){return withinSlaCount;} public long getTotalHours(){return totalHours;}
}
