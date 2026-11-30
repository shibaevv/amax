package au.com.totemsoft.amax.tool;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.model.ExposureKeyEvent;

@Component
public class ExposureKeyDisruptor extends AbstractDisruptor<ExposureKeyEvent> {

    public ExposureKeyDisruptor() {
        super(ExposureKeyEvent::new);
    }

}
