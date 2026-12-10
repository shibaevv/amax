package au.com.totemsoft.amax.converter;

import org.springframework.core.convert.converter.Converter;

import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.SeriesDataEvent;

public class KeyToSerieDataEventConverter implements Converter<Key, SeriesDataEvent> {

    @Override
    public SeriesDataEvent convert(Key source) {
        return source.getSeriesData();
    }

}
