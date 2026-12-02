package au.com.totemsoft.amax.model.translator;

import java.nio.CharBuffer;
import java.util.Optional;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

import au.com.totemsoft.amax.dao.RuleEventDao;
import au.com.totemsoft.amax.model.RuleEvent;
import au.com.totemsoft.amax.tool.BeanUtils;
import lombok.RequiredArgsConstructor;

/**
 *  Lambda-style API - getting ready for Java 8 Functional Interfaces
 */
@Component("ruleTranslator")
@RequiredArgsConstructor
public class RuleEventTranslator extends AbstractEventTranslator<RuleEvent> {

    private final ObjectMapper objectMapper;
    private final RuleEventDao ruleEventDao;

    @Override
    public void translateTo(RuleEvent event, long sequence, CharBuffer data) {
        debug(event, sequence, Optional.of(data));
        try {
            RuleEvent source = objectMapper.readValue(new String(data.array()), RuleEvent.class);
            trace(source, sequence, Optional.empty());
            BeanUtils.copyProperties(source, event);
            final Long ruleId = source.getId();
            if (ruleId > 0L) {
                source = ruleEventDao.findById(ruleId);
                BeanUtils.copyProperties(source, event, RuleEvent.IGNORE);
            }
            debug(event, sequence, Optional.empty());
        } catch (Exception e) {
            throw new IllegalArgumentException(e);
        }
    }

}
