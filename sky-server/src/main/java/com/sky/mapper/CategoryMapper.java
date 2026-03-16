package com.sky.mapper;

import com.github.pagehelper.Page;
import com.sky.entity.Category;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface CategoryMapper {

    /**
     * 修改分类
     * @param category
     */
    void update(Category category);


    /**
     *分类分页查询
     * @param name
     * @param type
     * @return
     */
    Page<Category> pageQuery(String name, Integer type);

    /**
     * 启用、禁用分类
     * @param status
     * @param id
     */
    @Update("update `category` set status=#{status} where id=#{id}")
    void startOrStop(Integer status, Integer id);

    /**
     * 新增分类
     * @param build
     */
    void addCategory(Category build);

    /**
     * 根据id删除分类
     * @param id
     */
    @Delete("delete from `category` where id =#{id}")
    void deleteCategory(Long id);

    @Select("select * from `category` where type =#{type}")
    List <Category> selectByType(Integer type);
}
