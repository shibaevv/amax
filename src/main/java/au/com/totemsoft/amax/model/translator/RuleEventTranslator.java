package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.Optional;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.dao.EntityNotFoundException;
import au.com.totemsoft.amax.dao.RuleRepository;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.tool.BeanUtils;
import au.com.totemsoft.amax.tool.JsonHelper;
import lombok.RequiredArgsConstructor;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component("ruleTranslator")
@RequiredArgsConstructor
public class RuleEventTranslator extends AbstractEventTranslator<RuleEvent> {

    private final JsonHelper jsonHelper;
    private final RuleRepository ruleRepository;

    @Override
    public void translateTo(RuleEvent event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        try {
            RuleEvent source = jsonHelper.fromCharBuffer(data, RuleEvent.class);
            trace(source, sequence, Optional.empty());
            BeanUtils.copyProperties(source, event);
            final Long ruleId = source.getId();
            if (ruleId > 0L) {
                source = ruleRepository.findById(ruleId)
                    .orElseThrow(() -> new EntityNotFoundException(ruleId, RuleEvent.class));
                BeanUtils.copyProperties(source, event, RuleEvent.IGNORE);
            }
            debug(event, sequence, Optional.empty());
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

}
