package au.com.totemsoft.amax.dao;

public interface AbstractDao<T> {

    T findById(Long id);

    default void persist(T entity) {
        // do nothing
    }

}
