package com.queue.queuesystem.entity;
import java.math.BigDecimal;
import java.time.LocalTime;

import jakarta.persistence.*;

@Entity
@Table(name = "branches")

public class Branch {
	 @Id
	    @GeneratedValue(strategy = GenerationType.IDENTITY)
	    private Integer id;

	    @ManyToOne(optional = false)
	    @JoinColumn(name = "category_id")
	    private Category category;

	    @ManyToOne(optional = false)
	    @JoinColumn(name = "taluk_id")
	    private Taluk taluk;

	    @Column(nullable = false, length = 120)
	    private String name;

	    @Column(length = 255)
	    private String address;

	    @Column(precision = 9, scale = 6)
	    private BigDecimal latitude;

	    @Column(precision = 9, scale = 6)
	    private BigDecimal longitude;

	    @Column(name = "open_time")
	    private LocalTime openTime;

	    @Column(name = "close_time")
	    private LocalTime closeTime;

	    private boolean active = true;

	    protected Branch() {}

	    public Integer getId() { return id; }
	    public Category getCategory() { return category; }
	    public Taluk getTaluk() { return taluk; }
	    public String getName() { return name; }
	    public String getAddress() { return address; }
	    public BigDecimal getLatitude() { return latitude; }
	    public BigDecimal getLongitude() { return longitude; }
	    public LocalTime getOpenTime() { return openTime; }
	    public LocalTime getCloseTime() { return closeTime; }
	    public boolean isActive() { return active; }


}
