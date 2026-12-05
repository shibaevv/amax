package au.com.totemsoft.amax.dao;

import java.io.Serializable;

import au.com.totemsoft.amax.model.AbstractEvent;

public class EntityNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public <T extends Serializable> EntityNotFoundException(
            T entityId, Class<? extends AbstractEvent<Long>> entityClass) {
        super("Could not find " + entityClass.getSimpleName() + " for #" + entityId);
    }

    public <T> EntityNotFoundException(
            T entity, Class<? extends AbstractEvent<Long>> entityClass) {
        super("Could not find " + entityClass.getSimpleName() + " for #" + entity);
    }

}
