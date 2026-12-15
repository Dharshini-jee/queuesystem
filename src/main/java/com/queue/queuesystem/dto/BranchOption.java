package com.queue.queuesystem.dto;

public class BranchOption {

    private Integer id;
    private String name;
    private String categoryName;

    public BranchOption(Integer id, String name, String categoryName) {
        this.id = id;
        this.name = name;
        this.categoryName = categoryName;
    }

    public Integer getId() { return id; }
    public String getName() { return name; }
    public String getCategoryName() { return categoryName; }
}