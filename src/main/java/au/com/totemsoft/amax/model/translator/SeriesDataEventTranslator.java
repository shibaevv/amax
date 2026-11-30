package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.Optional;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.dao.ExposureKeyEventDao;
import au.com.totemsoft.amax.dao.SeriesDataEventDao;
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.tool.BeanUtils;
import lombok.RequiredArgsConstructor;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component("seriesDataTranslator")
@RequiredArgsConstructor
public class SeriesDataEventTranslator extends AbstractEventTranslator<SeriesDataEvent> {

    private final SeriesDataEventDao seriesDataEventDao;
    private final ExposureKeyEventDao exposureKeyEventDao;

    @Override
    public void translateTo(SeriesDataEvent event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        try {
            SeriesDataEvent source = SeriesDataEvent.fromString(new String(data.array()));
            event = BeanUtils.copyProperties(source, event);
            long exposureKeyId = source.getExposureKeyId();
            if (exposureKeyId > 0L) {
                source = seriesDataEventDao.findByNaturalId(exposureKeyId, event.getDate());
                event = BeanUtils.copyProperties(source, event, SeriesDataEvent.IGNORE);
                if (event.getId() == null) {
                    final ExposureKeyEvent ek = exposureKeyEventDao.findById(exposureKeyId);
                    event.setCurrency(ek.getCurrency());
                }
            }
            debug(event, sequence, Optional.empty());
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

}
