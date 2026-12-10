package au.com.totemsoft.amax.dao;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import au.com.totemsoft.amax.dao.cache.NamedCache.KeyCache;
import au.com.totemsoft.amax.model.Key;

@Repository
public interface KeyRepository extends JpaRepository<Key, Long> {

    @Cacheable(value = KeyCache.findByRuleId, key = "#ruleId")
    @Query("SELECT ek FROM Key ek, RuleInputEvent ri WHERE ri.ruleId = :ruleId AND ek.id = ri.keyId")
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    List<Key> findByRuleId(@Param("ruleId") long ruleId);

    @Cacheable(value = KeyCache.findByWildcard, key = "#wildcard")
    @Query("FROM Key WHERE LOWER(alias) LIKE LOWER(:wildcard) AND type IN ('R', 'A')")
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    List<Key> findByWildcard(@Param("wildcard") String wildcard);

}
