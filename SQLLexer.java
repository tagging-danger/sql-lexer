import java.io.*;
import java.util.*;

// Token class to represent a lexical token
class Token {
    private String value;
    private String type;
    private int line;

    public Token(String value, String type, int line) {
        this.value = value;
        this.type = type;
        this.line = line;
    }

    public String getValue() { return value; }
    public String getType() { return type; }
    public int getLine() { return line; }

    @Override
    public String toString() {
        return String.format("Token(%s, %s, line %d)", value, type, line);
    }
}

// Node class for building parse tree
class Node {
    private String type;
    private String value;
    private List<Node> children;
    private int line;

    public Node(String type, String value, int line) {
        this.type = type;
        this.value = value;
        this.children = new ArrayList<>();
        this.line = line;
    }

    public void addChild(Node child) {
        children.add(child);
    }

    public String getType() { return type; }
    public String getValue() { return value; }
    public List<Node> getChildren() { return children; }
    public int getLine() { return line; }

    public void print(int indent) {
        System.out.println(" ".repeat(indent) + type + (value != null ? ": " + value : ""));
        for (Node child : children) {
            child.print(indent + 2);
        }
    }
}

// Custom exception for parsing errors
class ParseException extends Exception {
    private int line;
    private String expected;
    private String found;

    public ParseException(String message, int line) {
        super("Syntax error at line " + line + ": " + message);
        this.line = line;
    }

    public ParseException(String expected, String found, int line) {
        super("Syntax error at line " + line + ": Expected " + expected +
              ", found '" + found + "'");
        this.line = line;
        this.expected = expected;
        this.found = found;
    }

    public int getLine() {
        return line;
    }

    @Override
    public String toString() {
        return getMessage();
    }
}

// Symbol Table Entry
class SymbolTableEntry {
    private int no;
    private String symbol;
    private int line;
    private String type;
    private String scope;

    public SymbolTableEntry(int no, String symbol, int line, String type, String scope) {
        this.no = no;
        this.symbol = symbol;
        this.line = line;
        this.type = type;
        this.scope = scope;
    }

    public int getNo() { return no; }
    public String getSymbol() { return symbol; }
    public int getLine() { return line; }
    public String getType() { return type; }
    public String getScope() { return scope; }
}

// SymbolTable class with overloaded addSymbol methods and getEntries
class SymbolTable {
    private List<SymbolTableEntry> entries;
    private int counter;

    public SymbolTable() {
        this.entries = new ArrayList<>();
        this.counter = 1;
    }

    public void addSymbol(String symbol, int line) {
        addSymbol(symbol, line, "-", "-");
    }

    public void addSymbol(String symbol, int line, String type, String scope) {
        entries.add(new SymbolTableEntry(counter++, symbol, line, type, scope));
    }

    public List<SymbolTableEntry> getEntries() {
        return entries;
    }

    public void print() {
        System.out.println("\nSymbol Table:");
        System.out.println("No.\tSymbol\t\tLine\tType\t\tScope");
        System.out.println("---------------------------------------------------");
        for (SymbolTableEntry entry : entries) {
            System.out.printf("%d\t%s\t\t%d\t%s\t\t%s\n",
                    entry.getNo(), entry.getSymbol(), entry.getLine(), entry.getType(), entry.getScope());
        }
    }
}

// TableSchema class
class TableSchema {
    private String name;
    private Map<String, ColumnSchema> columns;
    private String primaryKey;

    public TableSchema(String name) {
        this.name = name;
        this.columns = new HashMap<>();
        this.primaryKey = null;
    }

    public void addColumn(ColumnSchema column) {
        column.setTableName(this.name);
        columns.put(column.getName(), column);
        if (column.isPrimaryKey()) {
            primaryKey = column.getName();
        }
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

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Table: ").append(name).append("\nColumns:\n");
        for (ColumnSchema column : columns.values()) {
            sb.append("  ").append(column).append("\n");
        }
        return sb.toString();
    }
}

// ColumnSchema class
class ColumnSchema {
    private String tableName;
    private String name;
    private String type;
    private boolean isPrimaryKey;
    private boolean isNullable;

    public ColumnSchema(String name, String type, boolean isPrimaryKey, boolean isNullable) {
        this.name = name;
        this.type = type;
        this.isPrimaryKey = isPrimaryKey;
        this.isNullable = isNullable;
    }

    public String getTableName() { return tableName; }
    public String getName() { return name; }
    public String getType() { return type; }
    public boolean isPrimaryKey() { return isPrimaryKey; }
    public boolean isNullable() { return isNullable; }

    public void setTableName(String tableName) {
        this.tableName = tableName;
    }

    @Override
    public String toString() {
        return name + " " + type +
               (isPrimaryKey ? " PRIMARY KEY" : "") +
               (isNullable ? "" : " NOT NULL");
    }
}

// Semantic Exception
class SemanticException extends Exception {
    public SemanticException(String message) {
        super(message);
    }
}

// Semantic Analyzer
class SemanticAnalyzer {
    private SymbolTable symbolTable;
    private Map<String, TableSchema> databaseSchema;
    private List<String> errors;
    private Map<String, TableSchema> currentScope;

    public SemanticAnalyzer(SymbolTable symbolTable) {
        this.symbolTable = symbolTable;
        this.errors = new ArrayList<>();
        this.databaseSchema = new HashMap<>();
        this.currentScope = new HashMap<>();
        initializeSampleSchema();
    }

    private void initializeSampleSchema() {
        // Sample tables for demonstration
        TableSchema students = new TableSchema("students");
        students.addColumn(new ColumnSchema("id", "INT", true, false));
        students.addColumn(new ColumnSchema("name", "VARCHAR(50)", false, false));
        students.addColumn(new ColumnSchema("age", "INT", false, false));
        students.addColumn(new ColumnSchema("gpa", "DECIMAL(3,2)", false, false));
        students.addColumn(new ColumnSchema("course", "VARCHAR(50)", false, true));
        students.addColumn(new ColumnSchema("course_id", "INT", false, true));
        databaseSchema.put("students", students);

        // Employees table (for advanced queries)
        TableSchema employees = new TableSchema("employees");
        employees.addColumn(new ColumnSchema("id", "INT", true, false));
        employees.addColumn(new ColumnSchema("name", "VARCHAR(50)", false, false));
        employees.addColumn(new ColumnSchema("department", "VARCHAR(50)", false, false));
        employees.addColumn(new ColumnSchema("salary", "DECIMAL(10,2)", false, false));
        employees.addColumn(new ColumnSchema("department_id", "INT", false, true));
        employees.addColumn(new ColumnSchema("manager_id", "INT", false, true));
        databaseSchema.put("employees", employees);

        // Courses table
        TableSchema courses = new TableSchema("courses");
        courses.addColumn(new ColumnSchema("id", "INT", true, false));
        courses.addColumn(new ColumnSchema("course_name", "VARCHAR(100)", false, false));
        courses.addColumn(new ColumnSchema("credits", "INT", false, false));
        databaseSchema.put("courses", courses);

        // Departments table
        TableSchema departments = new TableSchema("departments");
        departments.addColumn(new ColumnSchema("id", "INT", true, false));
        departments.addColumn(new ColumnSchema("department_name", "VARCHAR(50)", false, false));
        departments.addColumn(new ColumnSchema("location", "VARCHAR(50)", false, false));
        databaseSchema.put("departments", departments);

        // Salaries table
        TableSchema salaries = new TableSchema("salaries");
        salaries.addColumn(new ColumnSchema("id", "INT", true, false));
        salaries.addColumn(new ColumnSchema("employee_id", "INT", false, false));
        salaries.addColumn(new ColumnSchema("salary", "DECIMAL(10,2)", false, false));
        salaries.addColumn(new ColumnSchema("effective_date", "DATE", false, false));
        databaseSchema.put("salaries", salaries);

        // Teachers table
        TableSchema teachers = new TableSchema("teachers");
        teachers.addColumn(new ColumnSchema("id", "INT", true, false));
        teachers.addColumn(new ColumnSchema("name", "VARCHAR(50)", false, false));
        teachers.addColumn(new ColumnSchema("subject", "VARCHAR(50)", false, false));
        databaseSchema.put("teachers", teachers);

        // Enrollments table
        TableSchema enrollments = new TableSchema("enrollments");
        enrollments.addColumn(new ColumnSchema("student_id", "INT", false, false));
        enrollments.addColumn(new ColumnSchema("course_id", "INT", false, false));
        enrollments.addColumn(new ColumnSchema("grade", "VARCHAR(2)", false, true));
        databaseSchema.put("enrollments", enrollments);

        // Additional tables for complex queries
        TableSchema alumni = new TableSchema("alumni");
        alumni.addColumn(new ColumnSchema("id", "INT", true, false));
        alumni.addColumn(new ColumnSchema("name", "VARCHAR(50)", false, false));
        databaseSchema.put("alumni", alumni);

        TableSchema expelled_students = new TableSchema("expelled_students");
        expelled_students.addColumn(new ColumnSchema("id", "INT", true, false));
        expelled_students.addColumn(new ColumnSchema("name", "VARCHAR(50)", false, false));
        databaseSchema.put("expelled_students", expelled_students);

        TableSchema accounts = new TableSchema("accounts");
        accounts.addColumn(new ColumnSchema("id", "INT", true, false));
        accounts.addColumn(new ColumnSchema("balance", "DECIMAL(15,2)", false, false));
        databaseSchema.put("accounts", accounts);
    }

    public Node analyze(Node parseTree) {
        Node annotatedTree = new Node("AnnotatedProgram", null, 0);

        for (Node statement : parseTree.getChildren()) {
            try {
                Node annotatedStatement = analyzeStatement(statement);
                annotatedTree.addChild(annotatedStatement);
            } catch (SemanticException e) {
                errors.add(e.getMessage());
            }
        }

        if (!errors.isEmpty()) {
            System.err.println("\nSemantic errors found:");
            for (String error : errors) {
                System.err.println(" - " + error);
            }
            return null;
        }

        return annotatedTree;
    }

    private Node analyzeStatement(Node statement) throws SemanticException {
        switch (statement.getType()) {
            case "SelectStatement": return analyzeSelectStatement(statement);
            case "CreateStatement": return analyzeCreateStatement(statement);
            case "InsertStatement": return analyzeInsertStatement(statement);
            case "UpdateStatement": return analyzeUpdateStatement(statement);
            case "DeleteStatement": return analyzeDeleteStatement(statement);
            case "DropStatement": return analyzeDropStatement(statement);
            default: throw new SemanticException("Unknown statement type: " + statement.getType());
        }
    }

    private Node analyzeSelectStatement(Node selectNode) throws SemanticException {
        Node annotatedSelect = new Node("AnnotatedSelectStatement", null, selectNode.getLine());

        // Analyze SELECT clause
        Node selectList = findChildByType(selectNode, "SelectList");
        if (selectList != null) {
            Node annotatedSelectList = new Node("AnnotatedSelectList", null, selectList.getLine());

            for (Node selectItem : selectList.getChildren()) {
                if (selectItem.getType().equals("AllColumns")) {
                    Node annotatedStar = new Node("AnnotatedAllColumns", "*", selectItem.getLine());
                    annotatedStar.addChild(new Node("Type", "ALL_COLUMNS", selectItem.getLine()));
                    annotatedSelectList.addChild(annotatedStar);
                }
                else if (selectItem.getType().equals("AggregateFunction")) {
                    Node annotatedAggregate = analyzeAggregateFunction(selectItem);
                    annotatedSelectList.addChild(annotatedAggregate);
                }
                else if (selectItem.getType().equals("ColumnWithAlias")) {
                    Node column = selectItem.getChildren().get(0);
                    Node alias = selectItem.getChildren().get(1);

                    Node annotatedColumn = analyzeExpression(column);
                    Node annotatedAlias = new Node("AnnotatedAlias", alias.getValue(), alias.getLine());

                    Node annotatedColumnWithAlias = new Node("AnnotatedColumnWithAlias", null, selectItem.getLine());
                    annotatedColumnWithAlias.addChild(annotatedColumn);
                    annotatedColumnWithAlias.addChild(annotatedAlias);
                    annotatedSelectList.addChild(annotatedColumnWithAlias);

                    // Add alias to symbol table
                    symbolTable.addSymbol(alias.getValue(), alias.getLine(),
                                        getChildValue(annotatedColumn, "Type"), "SELECT");
                }
                else {
                    Node annotatedExpr = analyzeExpression(selectItem);
                    annotatedSelectList.addChild(annotatedExpr);
                }
            }
            annotatedSelect.addChild(annotatedSelectList);
        }

        // Analyze FROM clause
        Node fromClause = findChildByType(selectNode, "FromClause");
        if (fromClause != null) {
            Node annotatedFrom = new Node("AnnotatedFromClause", null, fromClause.getLine());
            currentScope.clear();

            for (Node fromItem : fromClause.getChildren()) {
                if (fromItem.getType().equals("TableWithAlias")) {
                    Node table = fromItem.getChildren().get(0);
                    Node alias = fromItem.getChildren().get(1);

                    TableSchema tableSchema = getTableSchema(table.getValue());
                    if (tableSchema == null) {
                        throw new SemanticException("Unknown table: " + table.getValue());
                    }

                    Node annotatedTable = new Node("AnnotatedTable", table.getValue(), table.getLine());
                    annotatedTable.addChild(new Node("TableSchema", tableSchema.toString(), table.getLine()));

                    Node annotatedAlias = new Node("AnnotatedAlias", alias.getValue(), alias.getLine());

                    Node annotatedTableWithAlias = new Node("AnnotatedTableWithAlias", null, fromItem.getLine());
                    annotatedTableWithAlias.addChild(annotatedTable);
                    annotatedTableWithAlias.addChild(annotatedAlias);
                    annotatedFrom.addChild(annotatedTableWithAlias);

                    // Register the alias
                    currentScope.put(alias.getValue(), tableSchema);
                    symbolTable.addSymbol(alias.getValue(), alias.getLine(), "TABLE", "FROM");
                }
                else if (fromItem.getType().equals("Table")) {
                    TableSchema tableSchema = getTableSchema(fromItem.getValue());
                    if (tableSchema == null) {
                        throw new SemanticException("Unknown table: " + fromItem.getValue());
                    }

                    Node annotatedTable = new Node("AnnotatedTable", fromItem.getValue(), fromItem.getLine());
                    annotatedTable.addChild(new Node("TableSchema", tableSchema.toString(), fromItem.getLine()));
                    annotatedFrom.addChild(annotatedTable);

                    // Register the table in current scope
                    currentScope.put(fromItem.getValue(), tableSchema);
                    symbolTable.addSymbol(fromItem.getValue(), fromItem.getLine(), "TABLE", "FROM");
                }
                else if (fromItem.getType().equals("Join")) {
                    Node annotatedJoin = analyzeJoin(fromItem);
                    annotatedFrom.addChild(annotatedJoin);
                }
            }
            annotatedSelect.addChild(annotatedFrom);
        }

        // Analyze WHERE clause
        Node whereClause = findChildByType(selectNode, "WhereClause");
        if (whereClause != null && whereClause.getChildren().size() > 0) {
            Node condition = whereClause.getChildren().get(0);
            Node annotatedCondition = analyzeExpression(condition);

            Node annotatedWhere = new Node("AnnotatedWhereClause", null, whereClause.getLine());
            annotatedWhere.addChild(annotatedCondition);
            annotatedSelect.addChild(annotatedWhere);
        }

        return annotatedSelect;
    }

    private Node analyzeAggregateFunction(Node aggregateNode) throws SemanticException {
        String functionName = aggregateNode.getValue();
        Node argument = aggregateNode.getChildren().get(0);

        Node annotatedFunction = new Node("AnnotatedAggregateFunction", functionName, aggregateNode.getLine());

        if (argument.getType().equals("AllColumns")) {
            // COUNT(*) case
            Node annotatedArg = new Node("AnnotatedAllColumns", "*", argument.getLine());
            annotatedArg.addChild(new Node("Type", "ALL_COLUMNS", argument.getLine()));
            annotatedFunction.addChild(annotatedArg);

            // Set return type based on function
            String returnType = functionName.equals("COUNT") ? "INT" : "UNKNOWN";
            annotatedFunction.addChild(new Node("ReturnType", returnType, argument.getLine()));
        } else {
            // Other cases
            Node annotatedArg = analyzeExpression(argument);
            annotatedFunction.addChild(annotatedArg);

            // Determine return type based on argument type and function
            String argType = getChildValue(annotatedArg, "Type");
            String returnType = determineAggregateReturnType(functionName, argType);
            annotatedFunction.addChild(new Node("ReturnType", returnType, argument.getLine()));
        }

        return annotatedFunction;
    }

    private String determineAggregateReturnType(String function, String argType) {
        switch (function) {
            case "COUNT": return "INT";
            case "SUM":
                if (argType.startsWith("INT")) return "BIGINT";
                if (argType.startsWith("DECIMAL")) return argType;
                if (argType.startsWith("FLOAT") || argType.startsWith("DOUBLE")) return "DOUBLE";
                return "UNKNOWN";
            case "AVG": return "DOUBLE";
            case "MIN":
            case "MAX": return argType;
            default: return "UNKNOWN";
        }
    }

    private Node analyzeJoin(Node joinNode) throws SemanticException {
        String joinType = joinNode.getValue();
        Node annotatedJoin = new Node("AnnotatedJoin", joinType, joinNode.getLine());

        // Analyze joined table
        Node joinedTable = joinNode.getChildren().get(0);
        if (joinedTable.getType().equals("TableWithAlias")) {
            Node table = joinedTable.getChildren().get(0);
            Node alias = joinedTable.getChildren().get(1);

            TableSchema tableSchema = getTableSchema(table.getValue());
            if (tableSchema == null) {
                throw new SemanticException("Unknown table in JOIN: " + table.getValue());
            }

            Node annotatedTable = new Node("AnnotatedTable", table.getValue(), table.getLine());
            annotatedTable.addChild(new Node("TableSchema", tableSchema.toString(), table.getLine()));

            Node annotatedAlias = new Node("AnnotatedAlias", alias.getValue(), alias.getLine());

            Node annotatedTableWithAlias = new Node("AnnotatedTableWithAlias", null, joinedTable.getLine());
            annotatedTableWithAlias.addChild(annotatedTable);
            annotatedTableWithAlias.addChild(annotatedAlias);
            annotatedJoin.addChild(annotatedTableWithAlias);

            // Register the alias
            currentScope.put(alias.getValue(), tableSchema);
            symbolTable.addSymbol(alias.getValue(), alias.getLine(), "TABLE", "JOIN");
        }
        else if (joinedTable.getType().equals("Table")) {
            TableSchema tableSchema = getTableSchema(joinedTable.getValue());
            if (tableSchema == null) {
                throw new SemanticException("Unknown table in JOIN: " + joinedTable.getValue());
            }

            Node annotatedTable = new Node("AnnotatedTable", joinedTable.getValue(), joinedTable.getLine());
            annotatedTable.addChild(new Node("TableSchema", tableSchema.toString(), joinedTable.getLine()));
            annotatedJoin.addChild(annotatedTable);

            // Register the table in current scope
            currentScope.put(joinedTable.getValue(), tableSchema);
            symbolTable.addSymbol(joinedTable.getValue(), joinedTable.getLine(), "TABLE", "JOIN");
        }

        // Analyze JOIN condition (ON or USING)
        if (joinNode.getChildren().size() > 1 &&
            joinNode.getChildren().get(1).getType().equals("JoinCondition")) {
            Node conditionNode = joinNode.getChildren().get(1);
            String conditionType = conditionNode.getValue();

            Node annotatedCondition = new Node("AnnotatedJoinCondition", conditionType, conditionNode.getLine());

            if (conditionType.equals("ON")) {
                Node expr = joinNode.getChildren().get(2);
                Node annotatedExpr = analyzeExpression(expr);
                annotatedCondition.addChild(annotatedExpr);
            }
            else if (conditionType.equals("USING")) {
                for (int i = 2; i < joinNode.getChildren().size(); i++) {
                    Node column = joinNode.getChildren().get(i);
                    Node annotatedColumn = analyzeExpression(column);
                    annotatedCondition.addChild(annotatedColumn);
                }
            }

            annotatedJoin.addChild(annotatedCondition);
        }

        return annotatedJoin;
    }

    private Node analyzeExpression(Node exprNode) throws SemanticException {
        switch (exprNode.getType()) {
            case "BinaryExpression": return analyzeBinaryExpression(exprNode);
            case "BetweenExpression": return analyzeBetweenExpression(exprNode);
            case "LikeExpression": return analyzeLikeExpression(exprNode);
            case "InExpression": return analyzeInExpression(exprNode);
            case "Identifier": return analyzeIdentifier(exprNode);
            case "Number": return analyzeNumber(exprNode);
            case "String": return analyzeString(exprNode);
            case "Null": return analyzeNull(exprNode);
            default: throw new SemanticException("Unknown expression type: " + exprNode.getType());
        }
    }

    private Node analyzeBinaryExpression(Node binaryNode) throws SemanticException {
        String operator = binaryNode.getValue();
        Node left = binaryNode.getChildren().get(0);
        Node right = binaryNode.getChildren().get(1);

        Node annotatedLeft = analyzeExpression(left);
        Node annotatedRight = analyzeExpression(right);

        Node annotatedBinary = new Node("AnnotatedBinaryExpression", operator, binaryNode.getLine());
        annotatedBinary.addChild(annotatedLeft);
        annotatedBinary.addChild(annotatedRight);

        // Add type information
        String leftType = getChildValue(annotatedLeft, "Type");
        String rightType = getChildValue(annotatedRight, "Type");

        // Check for type compatibility
        if (!areTypesCompatible(operator, leftType, rightType)) {
            throw new SemanticException("Type mismatch in expression: " +
                                     leftType + " " + operator + " " + rightType);
        }

        // Determine result type
        String resultType = determineBinaryResultType(operator, leftType, rightType);
        annotatedBinary.addChild(new Node("Type", resultType, binaryNode.getLine()));

        return annotatedBinary;
    }

    private Node analyzeBetweenExpression(Node betweenNode) throws SemanticException {
        Node value = betweenNode.getChildren().get(0);
        Node lower = betweenNode.getChildren().get(1);
        Node upper = betweenNode.getChildren().get(2);

        Node annotatedValue = analyzeExpression(value);
        Node annotatedLower = analyzeExpression(lower);
        Node annotatedUpper = analyzeExpression(upper);

        Node annotatedBetween = new Node("AnnotatedBetweenExpression", "BETWEEN", betweenNode.getLine());
        annotatedBetween.addChild(annotatedValue);
        annotatedBetween.addChild(annotatedLower);
        annotatedBetween.addChild(annotatedUpper);

        // Check for type compatibility
        String valueType = getChildValue(annotatedValue, "Type");
        String lowerType = getChildValue(annotatedLower, "Type");
        String upperType = getChildValue(annotatedUpper, "Type");

        if (!valueType.equals(lowerType) || !valueType.equals(upperType)) {
            throw new SemanticException("Type mismatch in BETWEEN expression");
        }

        // Determine result type
        annotatedBetween.addChild(new Node("Type", "BOOLEAN", betweenNode.getLine()));

        return annotatedBetween;
    }

    private Node analyzeLikeExpression(Node likeNode) throws SemanticException {
        Node value = likeNode.getChildren().get(0);
        Node pattern = likeNode.getChildren().get(1);

        Node annotatedValue = analyzeExpression(value);
        Node annotatedPattern = analyzeExpression(pattern);

        Node annotatedLike = new Node("AnnotatedLikeExpression", "LIKE", likeNode.getLine());
        annotatedLike.addChild(annotatedValue);
        annotatedLike.addChild(annotatedPattern);

        // Check for type compatibility
        String valueType = getChildValue(annotatedValue, "Type");
        String patternType = getChildValue(annotatedPattern, "Type");

        if (!valueType.equals("STRING") || !patternType.equals("STRING")) {
            throw new SemanticException("Type mismatch in LIKE expression");
        }

        // Determine result type
        annotatedLike.addChild(new Node("Type", "BOOLEAN", likeNode.getLine()));

        return annotatedLike;
    }

    private Node analyzeInExpression(Node inNode) throws SemanticException {
        Node value = inNode.getChildren().get(0);
        Node annotatedValue = analyzeExpression(value);

        Node annotatedIn = new Node("AnnotatedInExpression", "IN", inNode.getLine());
        annotatedIn.addChild(annotatedValue);

        // Check for type compatibility
        String valueType = getChildValue(annotatedValue, "Type");

        for (int i = 1; i < inNode.getChildren().size(); i++) {
            Node item = inNode.getChildren().get(i);
            Node annotatedItem = analyzeExpression(item);
            annotatedIn.addChild(annotatedItem);

            String itemType = getChildValue(annotatedItem, "Type");
            if (!valueType.equals(itemType)) {
                throw new SemanticException("Type mismatch in IN expression");
            }
        }

        // Determine result type
        annotatedIn.addChild(new Node("Type", "BOOLEAN", inNode.getLine()));

        return annotatedIn;
    }

    private Node analyzeNumber(Node numberNode) {
        Node annotated = new Node("AnnotatedNumber", numberNode.getValue(), numberNode.getLine());
        annotated.addChild(new Node("Type", "NUMBER", numberNode.getLine()));
        return annotated;
    }

    private Node analyzeString(Node stringNode) {
        Node annotated = new Node("AnnotatedString", stringNode.getValue(), stringNode.getLine());
        annotated.addChild(new Node("Type", "STRING", stringNode.getLine()));
        return annotated;
    }

    private Node analyzeNull(Node nullNode) {
        Node annotated = new Node("AnnotatedNull", "NULL", nullNode.getLine());
        annotated.addChild(new Node("Type", "NULL", nullNode.getLine()));
        return annotated;
    }

    private Node analyzeIdentifier(Node identifierNode) throws SemanticException {
        String identifier = identifierNode.getValue();
        Node annotatedIdentifier = new Node("AnnotatedIdentifier", identifier, identifierNode.getLine());

        // Check if this is a column reference (could be qualified with table name)
        String[] parts = identifier.split("\\.");
        ColumnSchema columnSchema = null;

        if (parts.length == 1) {
            // Unqualified column name - search current scope
            columnSchema = findColumnInScope(parts[0]);
            if (columnSchema == null) {
                throw new SemanticException("Unknown column: " + parts[0]);
            }
        }
        else if (parts.length == 2) {
            // Qualified column name (table.column)
            String tableName = parts[0];
            String columnName = parts[1];

            TableSchema tableSchema = currentScope.get(tableName);
            if (tableSchema == null) {
                tableSchema = databaseSchema.get(tableName);
                if (tableSchema == null) {
                    throw new SemanticException("Unknown table: " + tableName);
                }
            }

            columnSchema = tableSchema.getColumn(columnName);
            if (columnSchema == null) {
                throw new SemanticException("Unknown column " + columnName + " in table " + tableName);
            }
        }
        else {
            throw new SemanticException("Invalid identifier format: " + identifier);
        }

        annotatedIdentifier.addChild(new Node("Type", columnSchema.getType(), identifierNode.getLine()));
        annotatedIdentifier.addChild(new Node("Table", columnSchema.getTableName(), identifierNode.getLine()));

        // Add to symbol table if not already there
        if (!symbolExists(identifier)) {
            symbolTable.addSymbol(identifier, identifierNode.getLine(),
                                columnSchema.getType(), "COLUMN");
        }

        return annotatedIdentifier;
    }

    private boolean symbolExists(String symbol) {
        for (SymbolTableEntry entry : symbolTable.getEntries()) {
            if (entry.getSymbol().equals(symbol)) {
                return true;
            }
        }
        return false;
    }

    private ColumnSchema findColumnInScope(String columnName) {
        for (TableSchema table : currentScope.values()) {
            ColumnSchema column = table.getColumn(columnName);
            if (column != null) {
                return column;
            }
        }
        return null;
    }

    private TableSchema getTableSchema(String tableName) {
        return databaseSchema.get(tableName);
    }

    private Node findChildByType(Node parent, String type) {
        for (Node child : parent.getChildren()) {
            if (child.getType().equals(type)) {
                return child;
            }
        }
        return null;
    }

    private String getChildValue(Node parent, String childType) {
        for (Node child : parent.getChildren()) {
            if (child.getType().equals(childType)) {
                return child.getValue();
            }
        }
        return null;
    }

    private boolean areTypesCompatible(String operator, String type1, String type2) {
        if (operator.equals("=") || operator.equals("!=") || operator.equals("<>") ||
            operator.equals("<") || operator.equals("<=") || operator.equals(">") || operator.equals(">=")) {
            // Comparison operators need compatible types
            return type1.equals(type2) ||
                   (isNumericType(type1) && isNumericType(type2));
        }
        else if (operator.equals("AND") || operator.equals("OR")) {
            // Logical operators need boolean operands
            return type1.equals("BOOLEAN") && type2.equals("BOOLEAN");
        }
        else if (operator.equals("+") || operator.equals("-") ||
                 operator.equals("*") || operator.equals("/") || operator.equals("%")) {
            // Arithmetic operators need numeric operands
            return isNumericType(type1) && isNumericType(type2);
        }
        return true;
    }

    private boolean isNumericType(String type) {
        return type != null &&
               (type.startsWith("INT") || type.startsWith("DECIMAL") ||
                type.startsWith("FLOAT") || type.startsWith("DOUBLE") ||
                type.equals("NUMBER"));
    }

    private String determineBinaryResultType(String operator, String type1, String type2) {
        if (operator.equals("=") || operator.equals("!=") || operator.equals("<>") ||
            operator.equals("<") || operator.equals("<=") || operator.equals(">") || operator.equals(">=") ||
            operator.equals("AND") || operator.equals("OR")) {
            return "BOOLEAN";
        }
        else if (operator.equals("+") || operator.equals("-") ||
                 operator.equals("*") || operator.equals("/") || operator.equals("%")) {
            // For arithmetic, return the "wider" type
            if (type1.startsWith("DOUBLE") || type2.startsWith("DOUBLE")) return "DOUBLE";
            if (type1.startsWith("FLOAT") || type2.startsWith("FLOAT")) return "FLOAT";
            if (type1.startsWith("DECIMAL") || type2.startsWith("DECIMAL")) return "DECIMAL";
            return "INT";
        }
        return "UNKNOWN";
    }

    private Node analyzeCreateStatement(Node statement) throws SemanticException {
        Node createNode = new Node("AnnotatedCreateStatement", null, statement.getLine());
        
        // Add basic validation
        Node tableNameNode = findChildByType(statement, "TableName");
        if (tableNameNode == null) {
            throw new SemanticException("Missing table name in CREATE statement");
        }
        
        String tableName = tableNameNode.getValue();
        if (databaseSchema.containsKey(tableName)) {
            throw new SemanticException("Table already exists: " + tableName);
        }
        
        // Create a new table schema
        TableSchema tableSchema = new TableSchema(tableName);
        
        // Analyze columns
        Node columnsNode = findChildByType(statement, "Columns");
        if (columnsNode == null) {
            throw new SemanticException("Missing columns in CREATE statement");
        }
        
        for (Node columnNode : columnsNode.getChildren()) {
            Node columnNameNode = findChildByType(columnNode, "ColumnName");
            Node dataTypeNode = findChildByType(columnNode, "DataType");
            
            if (columnNameNode == null || dataTypeNode == null) {
                throw new SemanticException("Invalid column definition in CREATE statement");
            }
            
            String columnName = columnNameNode.getValue();
            String dataType = dataTypeNode.getValue();
            
            // Check for constraints
            boolean isPrimaryKey = false;
            boolean isNullable = true;
            
            for (Node constraintNode : columnNode.getChildren()) {
                if (constraintNode.getType().equals("Constraint")) {
                    String constraint = constraintNode.getValue().toUpperCase();
                    if (constraint.equals("PRIMARY KEY")) {
                        isPrimaryKey = true;
                        isNullable = false;
                    } else if (constraint.equals("NOT NULL")) {
                        isNullable = false;
                    }
                }
            }
            
            // Add column to schema
            tableSchema.addColumn(new ColumnSchema(columnName, dataType, isPrimaryKey, isNullable));
        }
        
        // Add the new table to the database schema
        databaseSchema.put(tableName, tableSchema);
        
        createNode.addChild(new Node("TableSchema", tableSchema.toString(), statement.getLine()));
        return createNode;
    }

    private Node analyzeInsertStatement(Node statement) throws SemanticException {
        Node insertNode = new Node("AnnotatedInsertStatement", null, statement.getLine());
        
        Node tableNameNode = findChildByType(statement, "TableName");
        if (tableNameNode == null) {
            throw new SemanticException("Missing table name in INSERT statement");
        }
        
        String tableName = tableNameNode.getValue();
        TableSchema tableSchema = databaseSchema.get(tableName);
        if (tableSchema == null) {
            throw new SemanticException("Unknown table: " + tableName);
        }
        
        insertNode.addChild(new Node("Table", tableName, statement.getLine()));
        insertNode.addChild(new Node("TableSchema", tableSchema.toString(), statement.getLine()));
        
        // Analyze columns if specified
        Node columnsNode = findChildByType(statement, "Columns");
        if (columnsNode != null) {
            for (Node columnNode : columnsNode.getChildren()) {
                String columnName = columnNode.getValue();
                if (!tableSchema.hasColumn(columnName)) {
                    throw new SemanticException("Unknown column: " + columnName);
                }
            }
        }
        
        // Analyze values
        Node valuesListNode = findChildByType(statement, "ValuesList");
        if (valuesListNode == null) {
            throw new SemanticException("Missing VALUES clause in INSERT statement");
        }
        
        for (Node valuesTupleNode : valuesListNode.getChildren()) {
            for (Node valueNode : valuesTupleNode.getChildren()) {
                analyzeExpression(valueNode); // Just validate the expression
            }
        }
        
        return insertNode;
    }

    private Node analyzeUpdateStatement(Node statement) throws SemanticException {
        Node updateNode = new Node("AnnotatedUpdateStatement", null, statement.getLine());
        
        Node tableNameNode = findChildByType(statement, "TableName");
        if (tableNameNode == null) {
            throw new SemanticException("Missing table name in UPDATE statement");
        }
        
        String tableName = tableNameNode.getValue();
        TableSchema tableSchema = databaseSchema.get(tableName);
        if (tableSchema == null) {
            throw new SemanticException("Unknown table: " + tableName);
        }
        
        updateNode.addChild(new Node("Table", tableName, statement.getLine()));
        updateNode.addChild(new Node("TableSchema", tableSchema.toString(), statement.getLine()));
        
        // Analyze assignments
        Node assignmentsNode = findChildByType(statement, "Assignments");
        if (assignmentsNode == null) {
            throw new SemanticException("Missing SET clause in UPDATE statement");
        }
        
        for (Node assignmentNode : assignmentsNode.getChildren()) {
            Node columnNameNode = findChildByType(assignmentNode, "ColumnName");
            if (columnNameNode == null) {
                throw new SemanticException("Invalid assignment in UPDATE statement");
            }
            
            String columnName = columnNameNode.getValue();
            if (!tableSchema.hasColumn(columnName)) {
                throw new SemanticException("Unknown column: " + columnName);
            }
            
            Node exprNode = assignmentNode.getChildren().get(1);
            analyzeExpression(exprNode);
        }
        
        // Analyze WHERE clause if present
        Node whereClause = findChildByType(statement, "WhereClause");
        if (whereClause != null && whereClause.getChildren().size() > 0) {
            analyzeExpression(whereClause.getChildren().get(0));
        }
        
        return updateNode;
    }

    private Node analyzeDeleteStatement(Node statement) throws SemanticException {
        Node deleteNode = new Node("AnnotatedDeleteStatement", null, statement.getLine());
        
        Node tableNameNode = findChildByType(statement, "TableName");
        if (tableNameNode == null) {
            throw new SemanticException("Missing table name in DELETE statement");
        }
        
        String tableName = tableNameNode.getValue();
        TableSchema tableSchema = databaseSchema.get(tableName);
        if (tableSchema == null) {
            throw new SemanticException("Unknown table: " + tableName);
        }
        
        deleteNode.addChild(new Node("Table", tableName, statement.getLine()));
        deleteNode.addChild(new Node("TableSchema", tableSchema.toString(), statement.getLine()));
        
        // Analyze WHERE clause if present
        Node whereClause = findChildByType(statement, "WhereClause");
        if (whereClause != null && whereClause.getChildren().size() > 0) {
            analyzeExpression(whereClause.getChildren().get(0));
        }
        
        return deleteNode;
    }

    private Node analyzeDropStatement(Node statement) throws SemanticException {
        Node dropNode = new Node("AnnotatedDropStatement", null, statement.getLine());
        
        Node tableNameNode = findChildByType(statement, "TableName");
        Node databaseNameNode = findChildByType(statement, "DatabaseName");
        
        if (tableNameNode != null) {
            String tableName = tableNameNode.getValue();
            if (!databaseSchema.containsKey(tableName)) {
                throw new SemanticException("Table does not exist: " + tableName);
            }
            dropNode.addChild(new Node("DroppedTable", tableName, statement.getLine()));
        } else if (databaseNameNode != null) {
            String databaseName = databaseNameNode.getValue();
            dropNode.addChild(new Node("DroppedDatabase", databaseName, statement.getLine()));
        } else {
            throw new SemanticException("Missing table or database name in DROP statement");
        }
        
        return dropNode;
    }
}

// SQL Parser class
class SQLParser {
    private List<Token> tokens;
    private int position;
    private Token currentToken;
    private SymbolTable symbolTable;

    public SQLParser(List<Token> tokens, SymbolTable symbolTable) {
        this.tokens = tokens;
        this.position = 0;
        this.symbolTable = symbolTable;
        if (!tokens.isEmpty()) {
            this.currentToken = tokens.get(0);
        }
    }

    private void advance() {
        position++;
        if (position < tokens.size()) {
            currentToken = tokens.get(position);
        } else {
            currentToken = null;
        }
    }

    private boolean match(String type) {
        return currentToken != null && currentToken.getType().equals(type);
    }

    private boolean matchValue(String value) {
        return currentToken != null && currentToken.getValue().equalsIgnoreCase(value);
    }

    private boolean matchAnyValue(String... values) {
        if (currentToken == null) return false;
        for (String value : values) {
            if (currentToken.getValue().equalsIgnoreCase(value)) {
                return true;
            }
        }
        return false;
    }

    private Token consume(String type) throws ParseException {
        if (match(type)) {
            Token token = currentToken;
            advance();
            return token;
        }
        throw new ParseException(type,
                currentToken != null ? currentToken.getValue() : "end of input",
                currentToken != null ? currentToken.getLine() : -1);
    }

    private Token consumeValue(String value) throws ParseException {
        if (matchValue(value)) {
            Token token = currentToken;
            advance();
            return token;
        }
        throw new ParseException("'" + value + "'",
                currentToken != null ? "'" + currentToken.getValue() + "'" : "end of input",
                currentToken != null ? currentToken.getLine() : -1);
    }

    private Token consumeAnyValue(String... values) throws ParseException {
        if (currentToken != null) {
            for (String value : values) {
                if (currentToken.getValue().equalsIgnoreCase(value)) {
                    Token token = currentToken;
                    advance();
                    return token;
                }
            }
        }
        throw new ParseException("one of " + Arrays.toString(values),
                currentToken != null ? "'" + currentToken.getValue() + "'" : "end of input",
                currentToken != null ? currentToken.getLine() : -1);
    }

    public Node parse() throws ParseException {
        Node root = new Node("Program", null, 0);

        while (currentToken != null) {
            Node statement = parseStatement();
            root.addChild(statement);

            // Handle semicolon (optional)
            if (currentToken != null && currentToken.getValue().equals(";")) {
                advance(); // Consume the semicolon
            } else if (currentToken != null) {
                // If there's no semicolon but more tokens, it's a syntax error
                throw new ParseException("Expected semicolon or end of input, got " + currentToken.getValue(),
                        currentToken.getLine());
            }
        }

        return root;
    }

    private Node parseStatement() throws ParseException {
        if (matchValue("SELECT")) {
            return parseSelectStatement();
        } else if (matchValue("CREATE")) {
            return parseCreateStatement();
        } else if (matchValue("INSERT")) {
            return parseInsertStatement();
        } else if (matchValue("UPDATE")) {
            return parseUpdateStatement();
        } else if (matchValue("DELETE")) {
            return parseDeleteStatement();
        } else if (matchValue("DROP")) {
            return parseDropStatement();
        } else {
            throw new ParseException("Expected SQL statement, got " +
                    (currentToken != null ? currentToken.getValue() : "end of input"),
                    currentToken != null ? currentToken.getLine() : -1);
        }
    }

    private Node parseSelectStatement() throws ParseException {
        Node selectNode = parseSimpleSelectStatement();

        while (matchAnyValue("UNION", "INTERSECT", "EXCEPT")) {
            Token setOpToken = consumeAnyValue("UNION", "INTERSECT", "EXCEPT");
            Node setOpNode = new Node("SetOperation", setOpToken.getValue(), setOpToken.getLine());

            // Check for ALL or DISTINCT (optional)
            if (matchValue("ALL") || matchValue("DISTINCT")) {
                Token modifierToken = consumeAnyValue("ALL", "DISTINCT");
                setOpNode.addChild(new Node("SetOperationModifier", modifierToken.getValue(), modifierToken.getLine()));
            }

            setOpNode.addChild(selectNode);
            setOpNode.addChild(parseSimpleSelectStatement());
            selectNode = setOpNode;
        }

        return selectNode;
    }

    private Node parseSimpleSelectStatement() throws ParseException {
        Node selectNode = new Node("SelectStatement", null, currentToken.getLine());

        // Parse SELECT
        consumeValue("SELECT");

        // Check for DISTINCT
        if (matchValue("DISTINCT")) {
            Token distinctToken = consumeValue("DISTINCT");
            selectNode.addChild(new Node("Distinct", distinctToken.getValue(), distinctToken.getLine()));
        }

        // Parse SELECT list
        Node selectListNode = new Node("SelectList", null, currentToken.getLine());
        selectNode.addChild(selectListNode);

        do {
            if (matchValue("*")) {
                selectListNode.addChild(new Node("AllColumns", consumeValue("*").getValue(), currentToken.getLine()));
            } else if (matchAnyValue("COUNT", "AVG", "SUM", "MIN", "MAX")) {
                // Handle aggregate functions
                Token functionToken = consumeAnyValue("COUNT", "AVG", "SUM", "MIN", "MAX");
                consume("Symbol"); // Consume opening parenthesis

                Node argumentNode;
                if (matchValue("*")) {
                    argumentNode = new Node("AllColumns", consumeValue("*").getValue(), currentToken.getLine());
                } else {
                    argumentNode = parseExpression();
                }

                consume("Symbol"); // Consume closing parenthesis

                Node functionNode = new Node("AggregateFunction", functionToken.getValue(), functionToken.getLine());
                functionNode.addChild(argumentNode);
                selectListNode.addChild(functionNode);
            } else if (match("Symbol") && currentToken.getValue().equals("(")) {
                // Handle subqueries in the SELECT list
                Node subqueryNode = parseSubquery();
                selectListNode.addChild(subqueryNode);
            } else {
                Node columnNode = parseExpression();

                // Check for column alias
                if (matchValue("AS")) {
                    advance();
                    Token aliasToken = consume("Identifier");
                    Node aliasNode = new Node("Alias", aliasToken.getValue(), aliasToken.getLine());
                    Node columnWithAliasNode = new Node("ColumnWithAlias", null, currentToken.getLine());
                    columnWithAliasNode.addChild(columnNode);
                    columnWithAliasNode.addChild(aliasNode);
                    selectListNode.addChild(columnWithAliasNode);
                } else {
                    selectListNode.addChild(columnNode);
                }
            }

            if (currentToken != null && currentToken.getValue().equals(",")) {
                advance();
            } else {
                break;
            }
        } while (true);

        // Parse FROM clause
        if (matchValue("FROM")) {
            consumeValue("FROM");
            Node fromNode = new Node("FromClause", null, currentToken.getLine());
            selectNode.addChild(fromNode);

            do {
                Node tableNode = new Node("Table", consume("Identifier").getValue(), currentToken.getLine());

                // Add table name to symbol table
                symbolTable.addSymbol(tableNode.getValue(), currentToken.getLine());

                // Check for table alias
                if (matchValue("AS") || match("Identifier")) {
                    if (matchValue("AS")) advance();
                    Token aliasToken = consume("Identifier");
                    Node aliasNode = new Node("Alias", aliasToken.getValue(), aliasToken.getLine());
                    Node tableWithAliasNode = new Node("TableWithAlias", null, currentToken.getLine());
                    tableWithAliasNode.addChild(tableNode);
                    tableWithAliasNode.addChild(aliasNode);
                    fromNode.addChild(tableWithAliasNode);

                    // Add alias to symbol table
                    symbolTable.addSymbol(aliasToken.getValue(), currentToken.getLine());
                } else {
                    fromNode.addChild(tableNode);
                }

                // Check for joins
                while (matchValue("JOIN") || matchValue("INNER") ||
                        matchValue("LEFT") || matchValue("RIGHT") ||
                        matchValue("FULL")) {
                    parseJoin(fromNode);
                }

                if (currentToken != null && currentToken.getValue().equals(",")) {
                    advance();
                } else {
                    break;
                }
            } while (true);
        }

        // Parse WHERE clause
        if (matchValue("WHERE")) {
            consumeValue("WHERE");
            Node whereNode = new Node("WhereClause", null, currentToken.getLine());
            selectNode.addChild(whereNode);
            whereNode.addChild(parseExpression());
        }

        // Parse GROUP BY clause
        if (matchValue("GROUP")) {
            consumeValue("GROUP");
            consumeValue("BY");
            Node groupByNode = new Node("GroupByClause", null, currentToken.getLine());
            selectNode.addChild(groupByNode);

            do {
                groupByNode.addChild(parseExpression());

                if (currentToken != null && currentToken.getValue().equals(",")) {
                    advance();
                } else {
                    break;
                }
            } while (true);

            // Parse HAVING clause
            if (matchValue("HAVING")) {
                consumeValue("HAVING");
                Node havingNode = new Node("HavingClause", null, currentToken.getLine());
                selectNode.addChild(havingNode);
                havingNode.addChild(parseExpression());
            }
        }

        // Parse ORDER BY clause
        if (matchValue("ORDER")) {
            consumeValue("ORDER");
            consumeValue("BY");
            Node orderByNode = new Node("OrderByClause", null, currentToken.getLine());
            selectNode.addChild(orderByNode);

            do {
                Node columnNode = parseExpression();

                // Check for ASC/DESC
                if (matchValue("ASC") || matchValue("DESC")) {
                    String direction = currentToken.getValue();
                    advance();
                    Node directionNode = new Node("SortDirection", direction, currentToken.getLine());
                    Node columnWithDirectionNode = new Node("ColumnWithDirection", null, currentToken.getLine());
                    columnWithDirectionNode.addChild(columnNode);
                    columnWithDirectionNode.addChild(directionNode);
                    orderByNode.addChild(columnWithDirectionNode);
                } else {
                    orderByNode.addChild(columnNode);
                }

                if (currentToken != null && currentToken.getValue().equals(",")) {
                    advance();
                } else {
                    break;
                }
            } while (true);
        }

        // Parse LIMIT clause
        if (matchValue("LIMIT")) {
            consumeValue("LIMIT");
            Node limitNode = new Node("LimitClause", null, currentToken.getLine());
            selectNode.addChild(limitNode);
            limitNode.addChild(new Node("Limit", consume("Number").getValue(), currentToken.getLine()));

            // Parse OFFSET clause
            if (matchValue("OFFSET")) {
                consumeValue("OFFSET");
                Node offsetNode = new Node("OffsetClause", null, currentToken.getLine());
                selectNode.addChild(offsetNode);
                offsetNode.addChild(new Node("Offset", consume("Number").getValue(), currentToken.getLine()));
            }
        }

        return selectNode;
    }

    private void parseJoin(Node fromNode) throws ParseException {
        if (currentToken == null) return;

        String joinType = currentToken.getValue();
        advance();

        // Handle complex join types (INNER JOIN, LEFT OUTER JOIN, etc.)
        if ((joinType.equals("INNER") || joinType.equals("LEFT") ||
                joinType.equals("RIGHT") || joinType.equals("FULL"))) {
            if (matchValue("OUTER")) {
                joinType += " OUTER";
                advance();
            }

            if (matchValue("JOIN")) {
                advance();
            } else {
                throw new ParseException("Expected JOIN keyword after " + joinType,
                        currentToken != null ? currentToken.getLine() : -1);
            }
        } else if (joinType.equals("NATURAL")) {
            // NATURAL can be combined with other join types
            if (matchAnyValue("INNER", "LEFT", "RIGHT", "FULL")) {
                joinType += " " + currentToken.getValue().toUpperCase();
                advance();

                if (matchValue("OUTER")) {
                    joinType += " OUTER";
                    advance();
                }
            }

            if (matchValue("JOIN")) {
                advance();
            } else {
                throw new ParseException("Expected JOIN keyword after " + joinType,
                        currentToken != null ? currentToken.getLine() : -1);
            }
        }

        Node joinNode = new Node("Join", joinType, currentToken.getLine());
        fromNode.addChild(joinNode);

        // Parse the joined table
        if (currentToken != null && currentToken.getValue().equals("(")) {
            // Subquery
            Node subqueryNode = parseSubquery();

            // Check for alias (required for subqueries)
            if (matchValue("AS")) {
                advance();
            }

            if (match("Identifier")) {
                Token aliasToken = consume("Identifier");
                Node aliasNode = new Node("Alias", aliasToken.getValue(), aliasToken.getLine());
                Node subqueryWithAliasNode = new Node("SubqueryWithAlias", null, currentToken.getLine());
                subqueryWithAliasNode.addChild(subqueryNode);
                subqueryWithAliasNode.addChild(aliasNode);
                joinNode.addChild(subqueryWithAliasNode);

                // Add alias to symbol table
                symbolTable.addSymbol(aliasToken.getValue(), currentToken.getLine());
            } else {
                throw new ParseException("Subquery in JOIN must have an alias",
                        currentToken != null ? currentToken.getLine() : -1);
            }
        } else {
            // Regular table
            if (!match("Identifier")) {
                throw new ParseException("Expected table name",
                        currentToken != null ? currentToken.getLine() : -1);
            }

            Token tableToken = consume("Identifier");
            Node tableNode = new Node("Table", tableToken.getValue(), tableToken.getLine());

            // Add table name to symbol table
            symbolTable.addSymbol(tableToken.getValue(), currentToken.getLine());

            // Check for table alias
            if (matchValue("AS") || match("Identifier")) {
                if (matchValue("AS")) advance();
                Token aliasToken = consume("Identifier");
                Node aliasNode = new Node("Alias", aliasToken.getValue(), aliasToken.getLine());
                Node tableWithAliasNode = new Node("TableWithAlias", null, currentToken.getLine());
                tableWithAliasNode.addChild(tableNode);
                tableWithAliasNode.addChild(aliasNode);
                joinNode.addChild(tableWithAliasNode);

                // Add alias to symbol table
                symbolTable.addSymbol(aliasToken.getValue(), currentToken.getLine());
            } else {
                joinNode.addChild(tableNode);
            }
        }

        // Parse JOIN condition (ON or USING)
        if (matchValue("ON")) {
            advance();
            Node conditionNode = parseExpression();
            if (conditionNode != null) {
                joinNode.addChild(new Node("JoinCondition", "ON", currentToken.getLine()));
                joinNode.addChild(conditionNode);
            }
        } else if (matchValue("USING")) {
            advance();
            consume("(");
            Node usingNode = new Node("JoinCondition", "USING", currentToken.getLine());
            joinNode.addChild(usingNode);

            do {
                if (match("Identifier")) {
                    Token columnToken = consume("Identifier");
                    if (columnToken != null) {
                        usingNode.addChild(new Node("Column", columnToken.getValue(), columnToken.getLine()));
                    }
                }

                if (currentToken != null && currentToken.getValue().equals(",")) {
                    advance();
                } else {
                    break;
                }
            } while (true);

            consume(")");
        }
    }

    private Node parseSubquery() throws ParseException {
        consume("Symbol"); // Consume opening parenthesis
        Node subqueryNode = parseSelectStatement();
        consume("Symbol"); // Consume closing parenthesis
        return subqueryNode;
    }

    private Node parseExpression() throws ParseException {
        if (match("Symbol") && currentToken.getValue().equals("(")) {
            advance(); // Consume opening parenthesis
            Node subqueryNode = parseSubquery();
            consume("Symbol"); // Consume closing parenthesis
            return subqueryNode;
        }
        return parseOrExpression();
    }

    private Node parseOrExpression() throws ParseException {
        Node left = parseAndExpression();

        while (matchValue("OR")) {
            Token operator = consumeValue("OR");
            Node right = parseAndExpression();

            Node orNode = new Node("BinaryExpression", "OR", operator.getLine());
            orNode.addChild(left);
            orNode.addChild(right);
            left = orNode;
        }

        return left;
    }

    private Node parseAndExpression() throws ParseException {
        Node left = parseComparisonExpression();

        while (matchValue("AND")) {
            Token operator = consumeValue("AND");
            Node right = parseComparisonExpression();

            Node andNode = new Node("BinaryExpression", "AND", operator.getLine());
            andNode.addChild(left);
            andNode.addChild(right);
            left = andNode;
        }

        return left;
    }

    private Node parseComparisonExpression() throws ParseException {
        Node left = parseAdditiveExpression();

        if (match("Operator")) {
            String operator = currentToken.getValue();
            advance();
            Node right = parseAdditiveExpression();

            Node comparisonNode = new Node("BinaryExpression", operator, currentToken.getLine());
            comparisonNode.addChild(left);
            comparisonNode.addChild(right);
            return comparisonNode;
        } else if (matchValue("BETWEEN")) {
            consumeValue("BETWEEN");
            Node lower = parseAdditiveExpression();
            consumeValue("AND");
            Node upper = parseAdditiveExpression();

            Node betweenNode = new Node("BetweenExpression", "BETWEEN", currentToken.getLine());
            betweenNode.addChild(left);
            betweenNode.addChild(lower);
            betweenNode.addChild(upper);
            return betweenNode;
        } else if (matchValue("LIKE")) {
            consumeValue("LIKE");
            Node pattern = parseAdditiveExpression();

            Node likeNode = new Node("LikeExpression", "LIKE", currentToken.getLine());
            likeNode.addChild(left);
            likeNode.addChild(pattern);
            return likeNode;
        } else if (matchValue("IN")) {
            consumeValue("IN");
            Node inNode = new Node("InExpression", "IN", currentToken.getLine());
            inNode.addChild(left);

            if (match("Symbol") && currentToken.getValue().equals("(")) {
                advance();
                do {
                    inNode.addChild(parseExpression());
                    if (match("Symbol") && currentToken.getValue().equals(",")) {
                        advance();
                    } else {
                        break;
                    }
                } while (true);
                consume("Symbol"); // Consume closing parenthesis
            } else {
                throw new ParseException("Expected '(' after IN", currentToken.getLine());
            }
            return inNode;
        } else if (matchValue("EXISTS") || matchValue("NOT")) {
            boolean notExists = matchValue("NOT");
            if (notExists) {
                consumeValue("NOT");
            }
            consumeValue("EXISTS");

            Node existsNode = new Node("ExistsExpression", notExists ? "NOT EXISTS" : "EXISTS", currentToken.getLine());

            if (match("Symbol") && currentToken.getValue().equals("(")) {
                advance();
                existsNode.addChild(parseSubquery());
                consume("Symbol"); // Consume closing parenthesis
            } else {
                throw new ParseException("Syntax error: EXISTS requires a subquery", currentToken.getLine());
            }
            return existsNode;
        }

        return left;
    }

    private Node parseAdditiveExpression() throws ParseException {
        Node left = parseMultiplicativeExpression();

        while (currentToken != null && (currentToken.getValue().equals("+") ||
                currentToken.getValue().equals("-"))) {
            String operator = currentToken.getValue();
            advance();
            Node right = parseMultiplicativeExpression();

            Node additiveNode = new Node("BinaryExpression", operator, currentToken.getLine());
            additiveNode.addChild(left);
            additiveNode.addChild(right);
            left = additiveNode;
        }

        return left;
    }

    private Node parseMultiplicativeExpression() throws ParseException {
        Node left = parsePrimaryExpression();

        while (currentToken != null && (currentToken.getValue().equals("*") ||
                currentToken.getValue().equals("/") ||
                currentToken.getValue().equals("%"))) {
            String operator = currentToken.getValue();
            advance();
            Node right = parsePrimaryExpression();

            Node multiplicativeNode = new Node("BinaryExpression", operator, currentToken.getLine());
            multiplicativeNode.addChild(left);
            multiplicativeNode.addChild(right);
            left = multiplicativeNode;
        }

        return left;
    }

    private Node parsePrimaryExpression() throws ParseException {
        if (match("Identifier")) {
            // Add identifier to symbol table
            symbolTable.addSymbol(currentToken.getValue(), currentToken.getLine());
            return new Node("Identifier", consume("Identifier").getValue(), currentToken.getLine());
        } else if (match("Number")) {
            return new Node("Number", consume("Number").getValue(), currentToken.getLine());
        } else if (match("String")) {
            return new Node("String", consume("String").getValue(), currentToken.getLine());
        } else if (matchValue("NULL")) {
            consumeValue("NULL");
            return new Node("Null", "NULL", currentToken.getLine());
        } else if (currentToken != null && currentToken.getValue().equals("(")) {
            advance();
            Node expr = parseExpression();
            consume("Symbol"); // Consume closing parenthesis
            return expr;
        } else if (matchValue("NOT")) {
            consumeValue("NOT");
            Node expr = parsePrimaryExpression();
            Node notNode = new Node("UnaryExpression", "NOT", currentToken.getLine());
            notNode.addChild(expr);
            return notNode;
        } else {
            throw new ParseException("Unexpected token: " +
                    (currentToken != null ? currentToken.getValue() : "end of input"),
                    currentToken != null ? currentToken.getLine() : -1);
        }
    }

    private Node parseCreateStatement() throws ParseException {
        Node createNode = new Node("CreateStatement", null, currentToken.getLine());

        consumeValue("CREATE");

        if (matchValue("TABLE")) {
            consumeValue("TABLE");

            Token tableNameToken = consume("Identifier");
            Node tableNameNode = new Node("TableName", tableNameToken.getValue(), tableNameToken.getLine());
            createNode.addChild(tableNameNode);

            // Add table name to symbol table
            symbolTable.addSymbol(tableNameToken.getValue(), currentToken.getLine());

            consume("Symbol"); // Consume opening parenthesis

            Node columnsNode = new Node("Columns", null, currentToken.getLine());
            createNode.addChild(columnsNode);

            do {
                Node columnNode = new Node("Column", null, currentToken.getLine());

                Token columnNameToken = consume("Identifier");
                Node columnNameNode = new Node("ColumnName", columnNameToken.getValue(), columnNameToken.getLine());
                columnNode.addChild(columnNameNode);

                // Add column name to symbol table
                symbolTable.addSymbol(columnNameToken.getValue(), currentToken.getLine());

                Token dataTypeToken = consume("Keyword");
                Node dataTypeNode = new Node("DataType", dataTypeToken.getValue(), dataTypeToken.getLine());
                columnNode.addChild(dataTypeNode);

                // Check for potential size specification in parentheses
                if (currentToken != null && currentToken.getValue().equals("(")) {
                    advance(); // Consume opening parenthesis

                    StringBuilder sizeSpec = new StringBuilder();
                    while (currentToken != null && !currentToken.getValue().equals(")")) {
                        sizeSpec.append(currentToken.getValue());
                        advance();
                    }

                    if (currentToken != null && currentToken.getValue().equals(")")) {
                        advance(); // Consume closing parenthesis
                    }

                    if (sizeSpec.length() > 0) {
                        Node sizeNode = new Node("Size", sizeSpec.toString(), currentToken.getLine());
                        dataTypeNode.addChild(sizeNode);
                    }
                }

                // Parse column constraints
                while (currentToken != null && !currentToken.getValue().equals(",") &&
                        !currentToken.getValue().equals(")")) {
                    String constraintValue = currentToken.getValue().toUpperCase();
                    advance();

                    Node constraintNode = new Node("Constraint", constraintValue, currentToken.getLine());
                    columnNode.addChild(constraintNode);
                }
                columnsNode.addChild(columnNode);

                if (currentToken != null && currentToken.getValue().equals(",")) {
                    advance();
                } else {
                    break;
                }
            } while (true);

            consume("Symbol"); // Consume closing parenthesis
        } else if (matchValue("DATABASE")) {
            consumeValue("DATABASE");
            Token databaseNameToken = consume("Identifier");
            Node databaseNameNode = new Node("DatabaseName", databaseNameToken.getValue(), databaseNameToken.getLine());
            createNode.addChild(databaseNameNode);

            // Add database name to symbol table
            symbolTable.addSymbol(databaseNameToken.getValue(), currentToken.getLine());
        } else {
            throw new ParseException("Expected 'TABLE' or 'DATABASE' after 'CREATE'",
                    currentToken != null ? currentToken.getLine() : -1);
        }

        return createNode;
    }

    private Node parseDropStatement() throws ParseException {
        Node dropNode = new Node("DropStatement", null, currentToken.getLine());

        consumeValue("DROP");

        if (matchValue("DATABASE")) {
            consumeValue("DATABASE");
            Token databaseNameToken = consume("Identifier");
            Node databaseNameNode = new Node("DatabaseName", databaseNameToken.getValue(), databaseNameToken.getLine());
            dropNode.addChild(databaseNameNode);

            // Add database name to symbol table
            symbolTable.addSymbol(databaseNameToken.getValue(), currentToken.getLine());
        } else if (matchValue("TABLE")) {
            consumeValue("TABLE");
            Token tableNameToken = consume("Identifier");
            Node tableNameNode = new Node("TableName", tableNameToken.getValue(), tableNameToken.getLine());
            dropNode.addChild(tableNameNode);

            // Add table name to symbol table
            symbolTable.addSymbol(tableNameToken.getValue(), currentToken.getLine());
        } else {
            throw new ParseException("Expected 'DATABASE' or 'TABLE' after 'DROP'",
                    currentToken != null ? currentToken.getLine() : -1);
        }

        return dropNode;
    }

    private Node parseInsertStatement() throws ParseException {
        Node insertNode = new Node("InsertStatement", null, currentToken.getLine());

        consumeValue("INSERT");
        consumeValue("INTO");

        Token tableNameToken = consume("Identifier");
        Node tableNameNode = new Node("TableName", tableNameToken.getValue(), tableNameToken.getLine());
        insertNode.addChild(tableNameNode);

        // Add table name to symbol table
        symbolTable.addSymbol(tableNameToken.getValue(), currentToken.getLine());

        // Parse column list (optional)
        if (currentToken != null && currentToken.getValue().equals("(")) {
            advance();

            Node columnsNode = new Node("Columns", null, currentToken.getLine());
            insertNode.addChild(columnsNode);

            do {
                Token columnNameToken = consume("Identifier");
                Node columnNameNode = new Node("ColumnName", columnNameToken.getValue(), columnNameToken.getLine());
                columnsNode.addChild(columnNameNode);

                // Add column name to symbol table
                symbolTable.addSymbol(columnNameToken.getValue(), currentToken.getLine());

                if (currentToken != null && currentToken.getValue().equals(",")) {
                    advance();
                } else {
                    break;
                }
            } while (true);

            consume("Symbol"); // Consume closing parenthesis
        }

        consumeValue("VALUES");

        Node valuesListNode = new Node("ValuesList", null, currentToken.getLine());
        insertNode.addChild(valuesListNode);

        do {
            // Parse a value tuple
            consume("Symbol"); // Consume opening parenthesis

            Node valuesTupleNode = new Node("ValuesTuple", null, currentToken.getLine());
            valuesListNode.addChild(valuesTupleNode);

            do {
                valuesTupleNode.addChild(parseExpression());

                if (currentToken != null && currentToken.getValue().equals(",")) {
                    advance();
                } else {
                    break;
                }
            } while (true);

            consume("Symbol"); // Consume closing parenthesis

            if (currentToken != null && currentToken.getValue().equals(",")) {
                advance();
            } else {
                break;
            }
        } while (true);

        return insertNode;
    }

    private Node parseUpdateStatement() throws ParseException {
        Node updateNode = new Node("UpdateStatement", null, currentToken.getLine());

        consumeValue("UPDATE");

        Token tableNameToken = consume("Identifier");
        Node tableNameNode = new Node("TableName", tableNameToken.getValue(), tableNameToken.getLine());
        updateNode.addChild(tableNameNode);

        // Add table name to symbol table
        symbolTable.addSymbol(tableNameToken.getValue(), currentToken.getLine());

        consumeValue("SET");

        // Parse set assignments
        Node assignmentsNode = new Node("Assignments", null, currentToken.getLine());
        updateNode.addChild(assignmentsNode);

        do {
            Node assignmentNode = new Node("Assignment", null, currentToken.getLine());

            Token columnNameToken = consume("Identifier");
            Node columnNameNode = new Node("ColumnName", columnNameToken.getValue(), columnNameToken.getLine());
            assignmentNode.addChild(columnNameNode);

            // Add column name to symbol table
            symbolTable.addSymbol(columnNameToken.getValue(), currentToken.getLine());

            consume("Operator"); // Consume equals sign

            assignmentNode.addChild(parseExpression());

            assignmentsNode.addChild(assignmentNode);

            if (currentToken != null && currentToken.getValue().equals(",")) {
                advance();
            } else {
                break;
            }
        } while (true);

        // Parse WHERE clause
        if (matchValue("WHERE")) {
            consumeValue("WHERE");
            Node whereNode = new Node("WhereClause", null, currentToken.getLine());
            updateNode.addChild(whereNode);
            whereNode.addChild(parseExpression());
        }

        return updateNode;
    }

    private Node parseDeleteStatement() throws ParseException {
        Node deleteNode = new Node("DeleteStatement", null, currentToken.getLine());

        consumeValue("DELETE");
        consumeValue("FROM");

        Token tableNameToken = consume("Identifier");
        Node tableNameNode = new Node("TableName", tableNameToken.getValue(), tableNameToken.getLine());
        deleteNode.addChild(tableNameNode);

        // Add table name to symbol table
        symbolTable.addSymbol(tableNameToken.getValue(), currentToken.getLine());

        // Parse WHERE clause
        if (matchValue("WHERE")) {
            consumeValue("WHERE");
            Node whereNode = new Node("WhereClause", null, currentToken.getLine());
            deleteNode.addChild(whereNode);
            whereNode.addChild(parseExpression());
        }

        return deleteNode;
    }
}

public class SQLLexer {
    private static final List<String> keywordList = Arrays.asList(
        "INT", "INTEGER", "SMALLINT", "BIGINT", "TINYINT", "DECIMAL", "NUMERIC", "FLOAT", "DOUBLE",
        "REAL", "CHAR", "VARCHAR", "TEXT", "BLOB", "BOOLEAN", "DATE", "DATETIME", "TIME", "TIMESTAMP",
        "SELECT", "FROM", "WHERE", "JOIN", "ON", "ORDER", "BY", "GROUP", "HAVING", "INSERT",
        "UPDATE", "DELETE", "CREATE", "TABLE", "INTO", "VALUES", "SET", "AS", "INNER", "OUTER",
        "LEFT", "RIGHT", "FULL", "DISTINCT", "AND", "OR", "NOT", "IN", "IS", "NULL", "LIKE",
        "BETWEEN", "EXISTS", "ALL", "ANY", "WITH", "CASE", "WHEN", "THEN", "ELSE", "END",
        "LIMIT", "OFFSET", "UNION", "INTERSECT", "EXCEPT", "ASC", "DESC", "RANK", "OVER",
        "PARTITION", "COUNT", "SUM", "AVG", "MIN", "MAX", "PRIMARY", "KEY", "FOREIGN", "REFERENCES",
        "CONSTRAINT", "DEFAULT", "UNIQUE", "CHECK", "INDEX", "CASCADE", "RESTRICT", "SET"
    );

    private static final Set<String> keywords = new HashSet<>(keywordList);

    private static final Set<String> operators = new HashSet<>(Arrays.asList(
        "=", ">", "<", ">=", "<=", "!=", "<>", "+", "-", "*", "/", "%", "||", "&&", "!"
    ));

    private static final Set<Character> symbols = new HashSet<>(Arrays.asList('(', ')', ',', ';'));

    private static boolean isKeyword(String token) {
        return keywords.contains(token.toUpperCase());
    }

    private static boolean isOperator(String token) {
        return operators.contains(token);
    }

    private static boolean isValidNumber(String token) {
        int dotCount = 0;
        for (char ch : token.toCharArray()) {
            if (ch == '.') {
                dotCount++;
                if (dotCount > 1) return false;
            } else if (!Character.isDigit(ch)) {
                return false;
            }
        }
        return true;
    }

    private static List<Token> tokenizeSQL(String query) {
        List<Token> tokens = new ArrayList<>();
        int i = 0, len = query.length(), line = 1;
        StringBuilder token = new StringBuilder();
        List<String> errorMessages = new ArrayList<>(); // To collect error messages

        System.out.println("Line     Lexeme         Type        Token Value");
        System.out.println("-----------------------------------------------");

        while (i < len) {
            char ch = query.charAt(i);

            if (ch == '\n') {
                line++;
                i++;
                continue;
            }

            if (Character.isWhitespace(ch)) {
                i++;
                continue;
            }

            token.setLength(0);

            // Identifiers and Keywords
            if (Character.isLetter(ch) || ch == '_') {
                while (i < len && (Character.isLetterOrDigit(query.charAt(i)) || query.charAt(i) == '_' || query.charAt(i) == '.')) {
                    token.append(query.charAt(i++));
                }
                String tokenStr = token.toString();
                if (isKeyword(tokenStr)) {
                    System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "Keyword", "-");
                    tokens.add(new Token(tokenStr, "Keyword", line));
                } else {
                    System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "Identifier", "-");
                    tokens.add(new Token(tokenStr, "Identifier", line));
                }
                continue;
            }

            // Numbers
            if (Character.isDigit(ch)) {
                while (i < len && (Character.isDigit(query.charAt(i)) || query.charAt(i) == '.')) {
                    token.append(query.charAt(i++));
                }
                String tokenStr = token.toString();
                if (isValidNumber(tokenStr)) {
                    System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "Number", "-");
                    tokens.add(new Token(tokenStr, "Number", line));
                } else {
                    System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "Error: Invalid Number", "-");
                    errorMessages.add(String.format("Lexical error at line %d: '%s' is not a valid number", line, tokenStr));
                }
                continue;
            }

            // Strings (single or double-quoted)
            if (ch == '\'' || ch == '"') {
                char quoteType = ch;
                token.append(ch);
                i++;

                while (i < len) {
                    if (query.charAt(i) == '\\' && i + 1 < len) {
                        token.append(query.charAt(i++));
                        token.append(query.charAt(i++));
                    } else if (query.charAt(i) == quoteType) {
                        token.append(query.charAt(i++));
                        break;
                    } else {
                        token.append(query.charAt(i++));
                    }
                }

                String tokenStr = token.toString();
                String tokenValue = "-";

                // Extract the string content without quotes for Token Value
                if (tokenStr.length() > 1 && tokenStr.charAt(0) == quoteType &&
                    tokenStr.charAt(tokenStr.length()-1) == quoteType) {
                    tokenValue = tokenStr.substring(1, tokenStr.length()-1);
                }

                if (token.charAt(token.length() - 1) != quoteType) {
                    System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "Error: Unclosed String", "-");
                    errorMessages.add(String.format("Lexical error at line %d: Unclosed string literal '%s'", line, tokenStr));
                    continue;
                }

                System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "String", tokenValue);
                tokens.add(new Token(tokenStr, "String", line));
                continue;
            }

            // Single-line and Multi-line Comments
            if (ch == '-' && i + 1 < len && query.charAt(i + 1) == '-') {
                while (i < len && query.charAt(i) != '\n') i++;
                continue;
            }
            if (ch == '/' && i + 1 < len && query.charAt(i + 1) == '*') {
                i += 2;
                while (i + 1 < len && !(query.charAt(i) == '*' && query.charAt(i + 1) == '/')) {
                    if (query.charAt(i) == '\n') line++;
                    i++;
                }
                if (i + 1 < len) i += 2;
                continue;
            }

            // Handle Operators and Symbols
            token.append(ch);
            i++;

            if (i < len) {
                String possibleOp = token.toString() + query.charAt(i);
                if (isOperator(possibleOp)) {
                    token.append(query.charAt(i++));
                }
            }

            String tokenStr = token.toString();

            if (isOperator(tokenStr)) {
                System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "Operator", "-");
                tokens.add(new Token(tokenStr, "Operator", line));
            }
            else if (symbols.contains(tokenStr.charAt(0))) {
                System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "Symbol", "-");
                tokens.add(new Token(tokenStr, "Symbol", line));
            }
            else if (tokenStr.equals(".")) {
                System.out.printf("%-8d %-12s %-15s %-15s\n", line, ".", "Qualifier", "-");
                tokens.add(new Token(".", "Qualifier", line));
            }
            else {
                System.out.printf("%-8d %-12s %-15s %-15s\n", line, tokenStr, "Error: Unrecognized Token", "-");
                errorMessages.add(String.format("Lexical error at line %d: '%s' is an unrecognized symbol", line, tokenStr));
            }
        }

        if (!errorMessages.isEmpty()) {
            System.err.println("\nLexical errors encountered:");
            for (String error : errorMessages) {
                System.err.println(error);
            }
            return null;
        }

        return tokens;
    }

    public static void main(String[] args) {
        // Try to read from file first
        StringBuilder query = new StringBuilder();
        boolean fileRead = false;

        File file = new File("queries.sql");
        if (file.exists()) {
            try (BufferedReader br = new BufferedReader(new FileReader(file))) {
                String line;
                while ((line = br.readLine()) != null) {
                    query.append(line).append("\n");
                }
                fileRead = true;
                System.out.println("Successfully read SQL from queries.sql file.");
            } catch (IOException e) {
                System.out.println("Error reading queries.sql file: " + e.getMessage());
            }
        }

        // If file couldn't be read, use a default SQL query for testing
        if (!fileRead) {
            System.out.println("No queries.sql file found. Using default test SQL.");
            query.append("SELECT name, age FROM students WHERE age > 18;\n");
            query.append("SELECT s.name, s.age FROM students s WHERE s.age > 18;\n");
        }

        // Tokenize the SQL query
        List<Token> tokens = tokenizeSQL(query.toString());

        // If there are lexical errors, stop processing
        if (tokens == null) {
            return;
        }

        // Create a symbol table
        SymbolTable symbolTable = new SymbolTable();

        // Parse the SQL query
        try {
            SQLParser parser = new SQLParser(tokens, symbolTable);
            Node parseTree = parser.parse();
            System.out.println("\nParse Tree:");
            parseTree.print(0);

            // Semantic analysis
            SemanticAnalyzer semanticAnalyzer = new SemanticAnalyzer(symbolTable);
            Node annotatedTree = semanticAnalyzer.analyze(parseTree);

            if (annotatedTree != null) {
                System.out.println("\nAnnotated Parse Tree:");
                annotatedTree.print(0);
            }

            // Print the symbol table
            symbolTable.print();
        } catch (ParseException e) {
            System.err.println(e);
        }
    }
}
