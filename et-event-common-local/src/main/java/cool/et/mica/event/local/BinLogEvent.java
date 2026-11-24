package cool.et.mica.event.local;

import java.util.Optional;

public interface BinLogEvent {
    Optional<BinlogFileOffset> getBinlogFileOffset();
}
