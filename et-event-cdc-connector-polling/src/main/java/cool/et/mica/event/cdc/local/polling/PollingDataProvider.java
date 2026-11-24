package cool.et.mica.event.cdc.local.polling;

public interface PollingDataProvider {
  String publishedField();
  String idField();
}
