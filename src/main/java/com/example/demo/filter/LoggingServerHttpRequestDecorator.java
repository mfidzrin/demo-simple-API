package com.example.demo.filter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpRequestDecorator;
import reactor.core.publisher.Flux;

import java.io.ByteArrayOutputStream;
import java.nio.channels.Channels;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class LoggingServerHttpRequestDecorator extends ServerHttpRequestDecorator {

    private final AtomicReference<String> cachedBody = new AtomicReference<>();

    public LoggingServerHttpRequestDecorator(ServerHttpRequest delegate) {
        super(delegate);
    }

    @Override
    public Flux<DataBuffer> getBody() {
        if (cachedBody.get() == null) {
            return super.getBody()
                    .collectList()
                    .map(dataBuffers -> {
                        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                        dataBuffers.forEach(dataBuffer -> {
                            try {
                                Channels.newChannel(outputStream).write(dataBuffer.asByteBuffer().asReadOnlyBuffer());
                            } catch (Exception e) {
                                log.error("Error while logging request body", e);
                            }
                        });
                        cachedBody.set(outputStream.toString(java.nio.charset.StandardCharsets.UTF_8));
                        return dataBuffers;
                    })
                    .flatMapMany(Flux::fromIterable);
        }
        return super.getBody();
    }

    public String getCachedBody() {
        return cachedBody.get();
    }
}