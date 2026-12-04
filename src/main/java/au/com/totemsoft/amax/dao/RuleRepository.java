package au.com.totemsoft.amax.dao;

import java.util.Optional;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import au.com.totemsoft.amax.dao.cache.NamedCache;
import au.com.totemsoft.amax.dao.cache.NamedCache.RuleEventCache;
import au.com.totemsoft.amax.model.RuleEvent;

@Repository
public interface RuleRepository extends JpaRepository<RuleEvent, Long> {

    @Cacheable(value = RuleEventCache.findById, unless = NamedCache.resultIsNull)
    @Override
    Optional<RuleEvent> findById(Long id);

}
