package rwh.dao;

import java.util.List;

/** Generic data-access contract implemented by every DAO. */
public interface DAO<T> {
    /** Saves the item and returns the generated id. */
    int insert(T item);
    List<T> findAll();
    void delete(int id);
}
