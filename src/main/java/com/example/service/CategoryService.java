package com.example.service;

import com.example.dao.CategoryDao;
import com.example.entity.Category;
import com.example.entity.Member;

import java.util.List;

/**
 * 饮品分类服务
 * 规则：分类名不可重复；排序号取当前分类数 + 1
 */
public class CategoryService {

    private final CategoryDao categoryDao;
    private final AdminLogService adminLogService;

    public CategoryService() {
        this(new CategoryDao(), new AdminLogService());
    }

    public CategoryService(CategoryDao categoryDao, AdminLogService adminLogService) {
        this.categoryDao = categoryDao;
        this.adminLogService = adminLogService;
    }

    /** 查询全部分类（按 sort 排序） */
    public List<Category> list() {
        return categoryDao.findAll();
    }

    /**
     * 新增分类；名称为空或已存在时不做任何操作
     *
     * @return 是否真的新增
     */
    public boolean add(String name, Member operator, String ip) {
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        String trimmed = name.trim();
        if (categoryDao.findByName(trimmed) != null) {
            return false;
        }
        Category c = new Category();
        c.setName(trimmed);
        c.setSort(categoryDao.findAll().size() + 1);
        categoryDao.insert(c);
        adminLogService.record(operator, ip, "分类", "新增", trimmed, "新增分类");
        return true;
    }
}
