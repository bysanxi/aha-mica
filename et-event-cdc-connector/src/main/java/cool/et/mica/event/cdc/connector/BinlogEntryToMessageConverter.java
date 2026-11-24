package cool.et.mica.event.cdc.connector;


import cool.et.mica.event.cdc.local.common.BinlogEntry;
import cool.et.mica.event.cdc.local.common.BinlogEntryToEventConverter;
import cool.et.mica.event.common.id.IdGenerator;
import cool.et.mica.event.common.jdbc.EventuateJdbcOperationsUtils;
import cool.et.mica.event.common.json.mapper.JSonMapper;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class BinlogEntryToMessageConverter implements BinlogEntryToEventConverter<MessageWithDestination> {

    public IdGenerator idGenerator;

    public BinlogEntryToMessageConverter(IdGenerator idGenerator) {
        this.idGenerator = idGenerator;
    }

    @Override
    public Optional<MessageWithDestination> convert(BinlogEntry binlogEntry, Integer partitionOffset) {

        if (binlogEntry.getBooleanColumn("published")) {
            return Optional.empty();
        }

        Map<String, String> headers = JSonMapper.fromJson(binlogEntry.getJsonColumn("headers"), Map.class);

        if (!headers.containsKey("ID")) {
            headers = new HashMap<>(headers);

            String generatedId = idGenerator
                    .genId(binlogEntry.getLongColumn(EventuateJdbcOperationsUtils.MESSAGE_AUTO_GENERATED_ID_COLUMN), partitionOffset)
                    .asString();

            headers.put("ID", generatedId);
        }

        MessageWithDestination message = new MessageWithDestination(binlogEntry.getStringColumn("destination"),
                binlogEntry.getJsonColumn("payload"),
                headers,
                binlogEntry.getBinlogFileOffset());

        return Optional.of(message);
    }

    @Override
    public String getDestinationColumn() {
        return "destination";
    }
}

