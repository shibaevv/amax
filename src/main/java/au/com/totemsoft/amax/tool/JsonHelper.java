package au.com.totemsoft.amax.tool;

import java.nio.CharBuffer;

import org.springframework.stereotype.Component;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import au.com.totemsoft.amax.model.AbstractEvent;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class JsonHelper {

    private final ObjectMapper objectMapper;

    public <T> T fromCharBuffer(CharBuffer data, Class<T> clazz) throws JsonProcessingException {
        return objectMapper.readValue(new String(data.array()), clazz);
    }

    public CharBuffer toCharBuffer(AbstractEvent<Long> event) throws JsonProcessingException {
        final String s = objectMapper.writeValueAsString(event);
        return CharBuffer.allocate(s.length()).put(s);
    }

}
