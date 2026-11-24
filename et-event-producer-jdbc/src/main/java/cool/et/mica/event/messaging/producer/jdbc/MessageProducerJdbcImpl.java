package cool.et.mica.event.messaging.producer.jdbc;

import cool.et.mica.event.common.id.IdGenerator;
import cool.et.mica.event.common.jdbc.EventuateCommonJdbcOperations;
import cool.et.mica.event.common.jdbc.EventuateSchema;
import cool.et.mica.event.messaging.common.Message;
import cool.et.mica.event.messaging.producer.common.MessageProducerImplementation;

public class MessageProducerJdbcImpl implements MessageProducerImplementation {

    private final EventuateCommonJdbcOperations eventuateCommonJdbcOperations;
    private final IdGenerator idGenerator;

    private final EventuateSchema eventuateSchema;


    public MessageProducerJdbcImpl(EventuateCommonJdbcOperations eventuateCommonJdbcOperations,
                                   IdGenerator idGenerator,
                                   EventuateSchema eventuateSchema) {

        this.eventuateCommonJdbcOperations = eventuateCommonJdbcOperations;
        this.idGenerator = idGenerator;
        this.eventuateSchema = eventuateSchema;
    }

    @Override
    public void send(Message message) {
        String id =  eventuateCommonJdbcOperations.insertIntoMessageTable(idGenerator,
                message.getPayload(),
                message.getRequiredHeader(Message.DESTINATION),
                message.getHeaders(),
                eventuateSchema);

        message.setHeader(Message.ID, id);
    }
}
