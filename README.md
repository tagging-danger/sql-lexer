# SQL Lexer & Compiler Front-End

A Java-based SQL compiler front-end implementing lexical analysis, parsing, semantic validation, and Three-Address Code (TAC) intermediate representation generation.

## Components

- `SQLLexer.java` — Tokenizes SQL input statements
- `SQLParser.java` — Parses token streams and validates SQL syntax
- `SemanticAnalyzer.java` — Performs semantic checks against table and column schemas
- `SQLToTACGenerator.java` — Generates Three-Address Code (TAC) quadruples
- `TableSchema.java` / `ColumnSchema.java` — Schema definitions used during semantic analysis
- `sample.sql` / `queries.sql` — Sample SQL inputs for testing

## Usage

1. **Compile the Java sources**

   ```bash
   javac *.java
   ```

2. **Run the lexer / compiler**

   ```bash
   java SQLLexer
   ```
