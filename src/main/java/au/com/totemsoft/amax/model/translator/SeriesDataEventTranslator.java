package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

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

    private final ObjectMapper objectMapper;
    private final SeriesDataEventDao seriesDataEventDao;
    private final ExposureKeyEventDao exposureKeyEventDao;

    @Override
    public void translateTo(SeriesDataEvent event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        try {
            SeriesDataEvent source = objectMapper.readValue(new String(data.array()), SeriesDataEvent.class);
            event = BeanUtils.copyProperties(source, event);
            long keyId = source.getKeyId();
            if (keyId > 0L) {
                source = seriesDataEventDao.findByNaturalId(keyId, event.getDate());
                event = BeanUtils.copyProperties(source, event, SeriesDataEvent.IGNORE);
                if (event.getId() == null) {
                    final ExposureKeyEvent ek = exposureKeyEventDao.findById(keyId);
                    event.setCurrency(ek.getCurrency());
                }
            }
            debug(event, sequence, Optional.empty());
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

}
