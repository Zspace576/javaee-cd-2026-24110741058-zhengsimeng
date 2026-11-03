package com.example.entity;

/**
 * 饮品分类实体，对应表 t_category
 */
public class Category {
    private Integer id;
    private String name;    // 分类名称
    private Integer sort;   // 排序（越小越靠前）

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Integer getSort() { return sort; }
    public void setSort(Integer sort) { this.sort = sort; }
}
