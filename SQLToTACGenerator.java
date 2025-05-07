// Save as SQLToTACGenerator.java
import java.util.*;
import java.util.regex.*;
import java.io.*;

public class SQLToTACGenerator {
    private static int tempCounter = 1;
    private static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "SELECT", "FROM", "WHERE", "JOIN", "ON", "GROUP BY", "HAVING", "ORDER BY", 
        "INSERT", "UPDATE", "DELETE", "WITH", "UNION", "INTERSECT", "EXCEPT",
        "BETWEEN", "LIKE", "IN", "NOT IN", "EXISTS", "NOT EXISTS", "AVG", "COUNT",
        "SUM", "MIN", "MAX", "RANK", "OVER", "PARTITION BY", "LIMIT", "OFFSET"
    ));

    public static void main(String[] args) {
        try {
            // Read queries from file
            List<String> queries = readQueriesFromFile("queries.sql");
            
            // Process each query
            for (String query : queries) {
                if (!query.trim().isEmpty()) {
                    processQuery(query);
                    System.out.println("\n" + "=".repeat(80) + "\n");
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    private static List<String> readQueriesFromFile(String filename) throws IOException {
        List<String> queries = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        StringBuilder currentQuery = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;
            
            currentQuery.append(line);
            if (line.endsWith(";")) {
                queries.add(currentQuery.toString());
                currentQuery = new StringBuilder();
            } else {
                currentQuery.append(" ");
            }
        }
        
        reader.close();
        return queries;
    }

    public static void processQuery(String sqlQuery) {
        tempCounter = 1;
        
        System.out.println("=== SQL Query ===");
        System.out.println(sqlQuery);
        
        List<String> tac = generateTAC(sqlQuery);
        
        System.out.println("\n=== Three Address Code (TAC) ===");
        tac.forEach(System.out::println);
        
        List<Quadruple> quadruples = generateQuadruples(tac);
        
        System.out.println("\n=== Quadruples ===");
        System.out.printf("%-12s | %-20s | %-20s | %s%n", "Operator", "Arg1", "Arg2", "Result");
        System.out.println("-".repeat(80));
        quadruples.forEach(q -> System.out.printf("%-12s | %-20s | %-20s | %s%n", 
            q.operator, q.arg1, q.arg2, q.result));
        
        List<String> optimized = optimizeTAC(tac);
        
        System.out.println("\n=== Optimized Code ===");
        optimized.forEach(System.out::println);
    }

    private static List<String> generateTAC(String sql) {
        List<String> tac = new ArrayList<>();
        sql = sql.replace(";", "").trim();
        
        if (sql.toUpperCase().startsWith("SELECT")) {
            processSelectQuery(sql, tac);
        } else if (sql.toUpperCase().startsWith("INSERT")) {
            processInsertQuery(sql, tac);
        } else if (sql.toUpperCase().startsWith("UPDATE")) {
            tac.add("T" + tempCounter++ + " = \"UPDATE operation not fully implemented\"");
        } else if (sql.toUpperCase().startsWith("DELETE")) {
            tac.add("T" + tempCounter++ + " = \"DELETE operation not fully implemented\"");
        } else if (sql.toUpperCase().startsWith("WITH")) {
            tac.add("T" + tempCounter++ + " = \"WITH operation not fully implemented\"");
        }
        
        return tac;
    }

    private static void processSelectQuery(String sql, List<String> tac) {
        int selectEnd = sql.toUpperCase().indexOf("FROM");
        String columns = sql.substring(sql.toUpperCase().indexOf("SELECT") + 6, selectEnd).trim();
        tac.add("T" + tempCounter++ + " = \"" + columns + "\"");
        
        String fromPart = sql.substring(selectEnd + 4).trim();
        String table = fromPart.split(" ")[0];
        tac.add("T" + tempCounter++ + " = \"" + table + "\"");
        
        if (fromPart.toUpperCase().contains("WHERE")) {
            String whereClause = fromPart.split("(?i)WHERE")[1].trim();
            tac.add("T" + tempCounter++ + " = \"WHERE " + whereClause + "\"");
        }
        
        tac.add("T" + tempCounter + " = \"SELECT \" + T" + (tempCounter-3) + " + \" FROM \" + T" + (tempCounter-2));
        if (fromPart.toUpperCase().contains("WHERE")) {
            tac.set(tac.size()-1, tac.get(tac.size()-1) + " + \" \" + T" + (tempCounter-1));
        }
        tempCounter++;
    }

    private static void processInsertQuery(String sql, List<String> tac) {
        Pattern pattern = Pattern.compile("INSERT INTO (\\w+) \\(([^)]+)\\) VALUES \\(([^)]+)\\)");
        Matcher matcher = pattern.matcher(sql);
        if (matcher.find()) {
            String table = matcher.group(1);
            String columns = matcher.group(2);
            String values = matcher.group(3);
            
            tac.add("T" + tempCounter++ + " = \"" + table + "\"");
            tac.add("T" + tempCounter++ + " = \"" + columns + "\"");
            tac.add("T" + tempCounter++ + " = \"" + values + "\"");
            tac.add("T" + tempCounter + " = \"INSERT INTO \" + T" + (tempCounter-3) + 
                   " + \" (\" + T" + (tempCounter-2) + " + \") VALUES (\" + T" + (tempCounter-1) + " + \")\"");
            tempCounter++;
        }
    }

    private static List<Quadruple> generateQuadruples(List<String> tac) {
        List<Quadruple> quadruples = new ArrayList<>();
        
        for (String line : tac) {
            String[] parts = line.split(" = ");
            String result = parts[0];
            String rhs = parts[1];
            
            if (rhs.startsWith("\"")) {
                quadruples.add(new Quadruple("ASSIGN", rhs, "-", result));
            } else {
                String[] rhsParts = rhs.split(" \\+ ");
                if (rhsParts.length == 2) {
                    quadruples.add(new Quadruple("CONCAT", rhsParts[0], rhsParts[1], result));
                } else if (rhsParts.length > 2) {
                    String temp = rhsParts[0];
                    for (int i = 1; i < rhsParts.length; i++) {
                        String tempVar = "T" + (1000 + i);
                        quadruples.add(new Quadruple("CONCAT", temp, rhsParts[i], tempVar));
                        temp = tempVar;
                    }
                    quadruples.add(new Quadruple("ASSIGN", temp, "-", result));
                }
            }
        }
        
        return quadruples;
    }

   private static List<String> optimizeTAC(List<String> tac) {
    
    return tac;
}
private static int countStringLiterals(String line) {
    int count = 0;
    String[] parts = line.split(" \\+ ");
    for (String part : parts) {
        if (part.startsWith("\"")) count++;
    }
    return count;
}

    static class Quadruple {
        String operator;
        String arg1;
        String arg2;
        String result;

        Quadruple(String op, String a1, String a2, String res) {
            this.operator = op;
            this.arg1 = a1;
            this.arg2 = a2;
            this.result = res;
        }
    }
}