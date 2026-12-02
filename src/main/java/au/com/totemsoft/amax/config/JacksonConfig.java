package au.com.totemsoft.amax.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.converter.json.Jackson2ObjectMapperFactoryBean;

import com.fasterxml.jackson.annotation.JsonInclude.Include;
import com.fasterxml.jackson.databind.ObjectMapper;

@Configuration
public class JacksonConfig {

    @Bean
    //@Scope(scopeName = ConfigurableBeanFactory.SCOPE_PROTOTYPE)
    public Jackson2ObjectMapperFactoryBean objectMapperFactoryBean() {
        Jackson2ObjectMapperFactoryBean factory = new Jackson2ObjectMapperFactoryBean();
        factory.setSerializationInclusion(Include.NON_NULL);
        factory.setIndentOutput(true);
        //factory.setSimpleDateFormat("yyyy-MM-dd");
        return factory;
    }

    @Bean
    public ObjectMapper objectMapper(Jackson2ObjectMapperFactoryBean factory) {
        final ObjectMapper mapper = factory.getObject();
        /*
        mapper.configure(JsonParser.Feature.ALLOW_NUMERIC_LEADING_ZEROS, true);
        mapper.disable(MapperFeature.AUTO_DETECT_FIELDS);
        mapper.disable(MapperFeature.AUTO_DETECT_IS_GETTERS);
        mapper.disable(MapperFeature.AUTO_DETECT_GETTERS);
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);
        mapper.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.enable (DeserializationFeature.ACCEPT_EMPTY_STRING_AS_NULL_OBJECT);
        mapper.disable(MapperFeature.AUTO_DETECT_CREATORS);
        mapper.disable(MapperFeature.AUTO_DETECT_FIELDS);
        mapper.disable(MapperFeature.AUTO_DETECT_SETTERS);
        //
        //mapper.configure(DeserializationFeature.ADJUST_DATES_TO_CONTEXT_TIME_ZONE, false); // @since 2.2
        //mapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        //mapper.setDateFormat(new java.text.SimpleDateFormat("yyyy-MM-dd"));
        //mapper.setTimeZone(TimeZone.getTimeZone("GMT")); // -Duser.timezone=GMT
        //mapper.setTimeZone(TimeZone.getTimeZone("Australia/Sydney")); // default
        */
        return mapper;
    }

}
