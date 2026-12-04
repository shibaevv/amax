package au.com.totemsoft.amax.dao;

import java.util.List;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import au.com.totemsoft.amax.dao.cache.NamedCache.ExposureKeyEventCache;
import au.com.totemsoft.amax.model.ExposureKeyEvent;

@Repository
public interface ExposureKeyRepository extends JpaRepository<ExposureKeyEvent, Long> {

    @Cacheable(value = ExposureKeyEventCache.findByRuleId, key = "#ruleId")
    @Query("SELECT ek FROM ExposureKeyEvent ek, RuleInputEvent ri WHERE ri.ruleId = :ruleId AND ek.id = ri.keyId")
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    List<ExposureKeyEvent> findByRuleId(@Param("ruleId") long ruleId);

    @Cacheable(value = ExposureKeyEventCache.findByWildcard, key = "#wildcard")
    @Query("FROM ExposureKeyEvent WHERE LOWER(name) LIKE :wildcard AND type IN ('R', 'A')")
    @Transactional(propagation = Propagation.REQUIRED, readOnly = true)
    List<ExposureKeyEvent> findByWildcard(@Param("wildcard") String wildcard);

}
