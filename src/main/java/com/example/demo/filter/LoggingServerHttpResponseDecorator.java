package com.example.demo.filter;

import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.http.server.reactive.ServerHttpResponseDecorator;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.ByteArrayOutputStream;
import java.nio.channels.Channels;
import java.util.concurrent.atomic.AtomicReference;

@Slf4j
public class LoggingServerHttpResponseDecorator extends ServerHttpResponseDecorator {

    private final AtomicReference<String> cachedBody = new AtomicReference<>();

    public LoggingServerHttpResponseDecorator(ServerHttpResponse delegate) {
        super(delegate);
    }

    @Override
    public Mono<Void> writeWith(Publisher<? extends DataBuffer> body) {
        return super.writeWith(
                Flux.from(body)
                        .collectList()
                        .map(dataBuffers -> {
                            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                            dataBuffers.forEach(dataBuffer -> {
                                try {
                                    Channels.newChannel(outputStream).write(dataBuffer.asByteBuffer().asReadOnlyBuffer());
                                } catch (Exception e) {
                                    log.error("Error while logging response body", e);
                                }
                            });
                            cachedBody.set(outputStream.toString(java.nio.charset.StandardCharsets.UTF_8));
                            return dataBuffers;
                        })
                        .flatMapMany(Flux::fromIterable)
        );
    }

    @Override
    public Mono<Void> writeAndFlushWith(Publisher<? extends Publisher<? extends DataBuffer>> body) {
        return writeWith(Flux.from(body).flatMapSequential(p -> p));
    }

    public String getCachedBody() {
        return cachedBody.get();
    }
}