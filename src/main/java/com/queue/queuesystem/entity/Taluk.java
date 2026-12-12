package com.queue.queuesystem.entity;
import jakarta.persistence.*;

@Entity
@Table(name = "taluks")

public class Taluk {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "district_id")
    private District district;

    @Column(nullable = false, length = 80)
    private String name;

    protected Taluk() {}

    public Integer getId() { return id; }
    public District getDistrict() { return district; }
    public String getName() { return name; }


}
