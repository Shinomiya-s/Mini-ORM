package mapper;

import java.util.List;

public interface BaseMapper<T> {
    T selectById(int id);
    void deleteById(int id);
    void insert(T entity);
    List<T> selectList();
    void updateById(T entity);
}
