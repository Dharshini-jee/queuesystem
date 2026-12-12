package com.queue.queuesystem.entity;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.*;

@Entity
@Table(name = "services")
public class ServiceItem {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "branch_id")
    private Branch branch;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "avg_service_minutes", nullable = false)
    private Integer avgServiceMinutes;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "token_prefix", nullable = false, length = 1)
    private String tokenPrefix;

    protected ServiceItem() {}

    public Integer getId() { return id; }
    public Branch getBranch() { return branch; }
    public String getName() { return name; }
    public Integer getAvgServiceMinutes() { return avgServiceMinutes; }
    public String getTokenPrefix() { return tokenPrefix; }


}
