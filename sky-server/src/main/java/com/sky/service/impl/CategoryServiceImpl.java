package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.context.BaseContext;
import com.sky.dto.CategoryDTO;
import com.sky.entity.Category;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.CategoryMapper;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.CategoryService;
import org.apache.ibatis.annotations.Delete;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {
    @Autowired
    CategoryMapper categoryMapper;
    @Autowired
    DishMapper dishMapper;
    @Autowired
    SetmealMapper setmealMapper;

    /**
     * 修改分类
     * @param categoryDTO
     */
    @Override
    public void update(CategoryDTO categoryDTO) {
        // 构建分类对象
        final Category build = Category.builder()
                .id(categoryDTO.getId())
                .sort(categoryDTO.getSort())
                .name(categoryDTO.getName())
                .type(categoryDTO.getType())
                .updateTime(LocalDateTime.now())
                .updateUser(BaseContext.getCurrentId())
                .build();
        // 更新数据
        categoryMapper.update(build);
    }

    /**
     * 分类分页查询
     * @param name
     * @param page
     * @param pageSize
     * @param type
     * @return
     */

    @Override
    public PageResult pageQuery(String name, Integer page, Integer pageSize, Integer type) {
        // 开启分页
        PageHelper.startPage(page,pageSize);
        // 查询数据
        Page<Category> data=categoryMapper.pageQuery(name,type);
        // 返回结果
        PageResult pageResult=new PageResult(data.getTotal(),data.getResult());
        return pageResult;
    }

    /**
     * 启用、禁用分类
     * @param status
     * @param id
     */

    @Override
    public void startOrStop(Integer status, Integer id) {
        // 启用、禁用
        categoryMapper.startOrStop(status,id);
    }

    /**
     * 新增分类
     * @param categoryDTO
     */

    @Override
    public void addCategory(CategoryDTO categoryDTO) {
        // 构建分类对象
        final Category build = Category.builder()
                .name(categoryDTO.getName())
                .sort(categoryDTO.getSort())
                .type(categoryDTO.getType())
                .createTime(LocalDateTime.now())
                .createUser(BaseContext.getCurrentId())
                .status(StatusConstant.ENABLE)
                .updateUser(BaseContext.getCurrentId())
                .updateTime(LocalDateTime.now())
                .build();
        // 插入数据
        categoryMapper.addCategory(build);
    }

    /**
     * 根据id删除分类
     * @param id
     */
    @Override
    public void deleteCategory(Long id) {
        //查询当前分类是否关联了菜品，如果关联了就抛出业务异常
        Integer count = dishMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_DISH);
        }
        //查询当前分类是否关联了套餐，如果关联了就抛出业务异常
        count = setmealMapper.countByCategoryId(id);
        if(count > 0){
            //当前分类下有菜品，不能删除
            throw new DeletionNotAllowedException(MessageConstant.CATEGORY_BE_RELATED_BY_SETMEAL);
        }
        // 删除分类
        categoryMapper.deleteCategory(id);
    }

    /**
     * 根据类型查询分类
     */

    @Override
    public List<Category> selectByType(Integer type) {
        // 查询分类列表，根据类型
        List<Category> category=categoryMapper.selectByType(type);
        return category;
    }

}
