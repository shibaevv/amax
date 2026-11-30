package au.com.totemsoft.amax.dao;

import java.util.Date;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import au.com.totemsoft.amax.model.SeriesDataEvent;

@Repository
public interface SeriesDataRepository extends JpaRepository<SeriesDataEvent, Long> {

    boolean existsByDate(Date date);

    Optional<SeriesDataEvent> findByDateAndKeyId(Date date, long keyId);

}
