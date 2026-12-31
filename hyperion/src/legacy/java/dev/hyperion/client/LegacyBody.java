package dev.hyperion.client;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.nio.ByteBuffer;
import java.util.List;
import java.util.concurrent.*;

/** Java 21 has no BodyHandlers.limiting. Refuse oversized responses before buffering them. */
final class LegacyBody implements HttpResponse.BodySubscriber<byte[]> {
    private final HttpResponse.BodySubscriber<byte[]> sink=HttpResponse.BodySubscribers.ofByteArray();
    private Flow.Subscription subscription;
    private long remaining=2L<<20;
    static HttpResponse.BodyHandler<byte[]> handler(){return ignored->new LegacyBody();}
    public CompletionStage<byte[]> getBody(){return sink.getBody();}
    public void onSubscribe(Flow.Subscription value){subscription=value;sink.onSubscribe(value);}
    public void onNext(List<ByteBuffer> data){
        for(var buf:data)if((remaining-=buf.remaining())<0){
            subscription.cancel();
            sink.onError(new IOException("Response too large"));
            return;
        }
        sink.onNext(data);
    }
    public void onComplete(){sink.onComplete();}
    public void onError(Throwable failure){sink.onError(failure);}
}
