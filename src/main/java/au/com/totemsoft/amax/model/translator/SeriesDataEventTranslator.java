package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.Optional;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.dao.EntityNotFoundException;
import au.com.totemsoft.amax.dao.ExposureKeyRepository;
import au.com.totemsoft.amax.dao.SeriesDataRepository;
import au.com.totemsoft.amax.model.ExposureKeyEvent;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.tool.BeanUtils;
import au.com.totemsoft.amax.tool.JsonHelper;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component("seriesDataTranslator")
public class SeriesDataEventTranslator extends AbstractEventTranslator<SeriesDataEvent> {

    private final JsonHelper jsonHelper;
    private final SeriesDataRepository seriesDataRepository;
    private final ExposureKeyRepository exposureKeyRepository;

    public SeriesDataEventTranslator(
            JsonHelper jsonHelper,
            SeriesDataRepository seriesDataRepository,
            ExposureKeyRepository exposureKeyRepository) {
        super();
        this.jsonHelper = jsonHelper;
        this.seriesDataRepository = seriesDataRepository;
        this.exposureKeyRepository = exposureKeyRepository;
    }

    @Override
    public void translateTo(SeriesDataEvent event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        try {
            SeriesDataEvent source = jsonHelper.fromCharBuffer(data, SeriesDataEvent.class);
            event = BeanUtils.copyProperties(source, event);
            long keyId = source.getKeyId();
            if (keyId > 0L) {
                source = seriesDataRepository.findByKeyIdAndDate(keyId, event.getDate())
                    .orElse(null);
                event = BeanUtils.copyProperties(source, event, SeriesDataEvent.IGNORE);
                if (event.getId() == null) {
                    final ExposureKeyEvent ek = exposureKeyRepository.findById(keyId)
                        .orElseThrow(() -> new EntityNotFoundException(keyId, ExposureKeyEvent.class));
                    event.setCurrency(ek.getCurrency());
                }
            }
            debug(event, sequence, Optional.empty());
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

}
