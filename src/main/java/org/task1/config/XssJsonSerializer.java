package org.task1.config;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.JsonSerializer;
import com.fasterxml.jackson.databind.SerializerProvider;
import org.springframework.boot.jackson.JsonComponent;

@JsonComponent
public class XssJsonSerializer extends JsonSerializer<String> {
    @Override
    public void serialize(String value, JsonGenerator gen, SerializerProvider serializers) throws java.io.IOException {
        if (value == null) {
            gen.writeNull();
            return;
        }

        String escaped = org.springframework.web.util.HtmlUtils.htmlEscape(value);
        gen.writeString(escaped);
    }
}
