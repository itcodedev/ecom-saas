package com.itcodetech.ecom.api.mail;

import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TemplateRenderer {

    private final ResourceLoader loader;
    private final ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();

    public TemplateRenderer(ResourceLoader loader) {
        this.loader = loader;
    }

    public String render(String classpathLocation, Map<String, ?> vars) {
        String template = cache.computeIfAbsent(classpathLocation, this::read);
        String html = template;
        for (var e : vars.entrySet()) {
            String token = "{{" + e.getKey() + "}}";
            html = html.replace(token, Objects.toString(e.getValue(), ""));
        }
        return html;
    }

    private String read(String classpathLocation) {
        try {
            var res = loader.getResource("classpath:" + classpathLocation);
            try (var is = res.getInputStream()) {
                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
