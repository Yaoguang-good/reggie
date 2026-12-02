package cn.gzist.demo.service;

import com.baomidou.mybatisplus.extension.service.IService;
import cn.gzist.demo.entity.Category;

import java.util.List;

public interface CategoryService extends IService<Category> {

    List<Category> listByType(Integer type);
}
