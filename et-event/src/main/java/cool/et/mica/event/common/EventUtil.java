package cool.et.mica.event.common;

import cool.et.mica.event.common.json.mapper.JSonMapper;
import cool.et.mica.event.messaging.common.Message;
import cool.et.mica.event.messaging.producer.MessageBuilder;

import java.util.Map;

public class EventUtil {

    public static Message makeMessageForDomainEvent(String aggregateType,
                                                    Object aggregateId,
                                                    Map<String, String> headers,
                                                    DomainEvent event,
                                                    String eventType) {
        String aggregateIdAsString = aggregateId.toString();
        return MessageBuilder
                .withPayload(JSonMapper.toJson(event))
                .withExtraHeaders("", headers)
                .withHeader(Message.PARTITION_ID, aggregateIdAsString)
                .withHeader(EventMessageHeaders.AGGREGATE_ID, aggregateIdAsString)
                .withHeader(EventMessageHeaders.AGGREGATE_TYPE, aggregateType)
                .withHeader(EventMessageHeaders.EVENT_TYPE, eventType)
                .build();
    }
}
