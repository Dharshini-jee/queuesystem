package com.queue.queuesystem.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "districts")
public class District {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 80)
    private String name;

    protected District() {}

    public Integer getId() { return id; }
    public String getName() { return name; }


}
