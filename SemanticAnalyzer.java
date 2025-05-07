import java.util.*;

public class SemanticAnalyzer {
    private SymbolTable symbolTable;
    private Map<String, TableSchema> databaseSchema;
    private List<String> errors;

    public SemanticAnalyzer(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
        this.errors = new ArrayList<>();
        this.databaseSchema = new HashMap<>();
        initializeSampleSchema();
    }

    private void initializeSampleSchema() {
        TableSchema employees = new TableSchema("employees");
        employees.addColumn(new ColumnSchema("id", "INT", true, false));
        employees.addColumn(new ColumnSchema("name", "VARCHAR(50)", false, false));
        employees.addColumn(new ColumnSchema("department", "VARCHAR(50)", false, false));
        employees.addColumn(new ColumnSchema("salary", "DECIMAL(10,2)", false, false));
        databaseSchema.put("employees", employees);

        TableSchema students = new TableSchema("students");
        students.addColumn(new ColumnSchema("id", "INT", true, false));
        students.addColumn(new ColumnSchema("name", "VARCHAR(50)", false, false));
        students.addColumn(new ColumnSchema("age", "INT", false, false));
        students.addColumn(new ColumnSchema("gpa", "DECIMAL(3,2)", false, false));
        databaseSchema.put("students", students);
    }

    public Node analyze(Node parseTree) {
        Node annotatedTree = new Node("AnnotatedProgram", null);

        for (Node statement : parseTree.getChildren()) {
            try {
                Node annotatedStatement = analyzeStatement(statement);
                annotatedTree.addChild(annotatedStatement);
            } catch (SemanticException e) {
                errors.add(e.getMessage());
            }
        }

        if (!errors.isEmpty()) {
            System.err.println("Semantic errors found:");
            for (String error : errors) {
                System.err.println(" - " + error);
            }
            return null;
        }

        return annotatedTree;
    }

    private Node analyzeStatement(Node statement) throws SemanticException {
        switch (statement.getType()) {
            case "SelectStatement":
                return analyzeSelectStatement(statement);
            default:
                throw new SemanticException("Unknown statement type: " + statement.getType());
        }
    }

    private Node analyzeSelectStatement(Node selectNode) throws SemanticException {
        Node annotatedSelect = new Node("AnnotatedSelectStatement", null);

        Node selectList = findChildByType(selectNode, "SelectList");
        if (selectList != null) {
            Node annotatedSelectList = new Node("AnnotatedSelectList", null);
            for (Node selectItem : selectList.getChildren()) {
                if (selectItem.getType().equals("Identifier")) {
                    Node annotatedColumn = analyzeIdentifier(selectItem);
                    annotatedSelectList.addChild(annotatedColumn);
                }
            }
            annotatedSelect.addChild(annotatedSelectList);
        }

        Node fromClause = findChildByType(selectNode, "FromClause");
        if (fromClause != null) {
            for (Node fromItem : fromClause.getChildren()) {
                if (fromItem.getType().equals("Table")) {
                    TableSchema tableSchema = getTableSchema(fromItem.getValue());
                    if (tableSchema == null) {
                        throw new SemanticException("Unknown table: " + fromItem.getValue());
                    }
                }
            }
        }

        return annotatedSelect;
    }

    private Node analyzeIdentifier(Node identifierNode) throws SemanticException {
        String identifier = identifierNode.getValue();
        Node annotatedIdentifier = new Node("AnnotatedIdentifier", identifier);

        ColumnSchema columnSchema = findColumnInScope(identifier);
        if (columnSchema == null) {
            throw new SemanticException("Unknown column: " + identifier);
        }

        annotatedIdentifier.addChild(new Node("Type", columnSchema.getType()));
        annotatedIdentifier.addChild(new Node("Table", columnSchema.getTableName()));

        return annotatedIdentifier;
    }

    private ColumnSchema findColumnInScope(String columnName) {
        for (TableSchema table : databaseSchema.values()) {
            if (table.hasColumn(columnName)) {
                ColumnSchema column = table.getColumn(columnName);
                column.setTableName(table.getName());
                return column;
            }
        }
        return null;
    }

    private TableSchema getTableSchema(String name) {
        return databaseSchema.get(name);
    }

    private Node findChildByType(Node parent, String type) {
        for (Node child : parent.getChildren()) {
            if (child.getType().equals(type)) {
                return child;
            }
        }
        return null;
    }
}
