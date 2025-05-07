import java.util.*;

public class TableSchema {
    private String name;
    private Map<String, ColumnSchema> columns;

    public TableSchema(String name) {
        this.name = name;
        this.columns = new HashMap<>();
    }

    public void addColumn(ColumnSchema column) {
        columns.put(column.getName(), column);
        column.setTableName(this.name);
    }

    public ColumnSchema getColumn(String name) {
        return columns.get(name);
    }

    public boolean hasColumn(String name) {
        return columns.containsKey(name);
    }

    public String getName() {
        return name;
    }

    public String toString() {
        return "Table(" + name + "): " + columns.keySet();
    }
}
