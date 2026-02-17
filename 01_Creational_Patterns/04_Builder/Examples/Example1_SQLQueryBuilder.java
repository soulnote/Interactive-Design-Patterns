/**
 * Example 1: SQL Query Builder
 * Demonstrates Builder pattern for constructing complex SQL queries
 */

import java.util.*;
import java.util.stream.Collectors;

public class SQLQueryBuilder {
    private final String selectClause;
    private final String fromClause;
    private final List<String> joinClauses;
    private final List<String> whereClauses;
    private final List<String> groupByClauses;
    private final List<String> havingClauses;
    private final List<String> orderByClauses;
    private final Integer limit;
    private final Integer offset;
    
    private SQLQueryBuilder(Builder builder) {
        this.selectClause = builder.selectClause;
        this.fromClause = builder.fromClause;
        this.joinClauses = new ArrayList<>(builder.joinClauses);
        this.whereClauses = new ArrayList<>(builder.whereClauses);
        this.groupByClauses = new ArrayList<>(builder.groupByClauses);
        this.havingClauses = new ArrayList<>(builder.havingClauses);
        this.orderByClauses = new ArrayList<>(builder.orderByClauses);
        this.limit = builder.limit;
        this.offset = builder.offset;
    }
    
    public static Builder select(String... columns) {
        return new Builder().select(columns);
    }
    
    public String toSQL() {
        StringBuilder sql = new StringBuilder();
        
        sql.append("SELECT ").append(selectClause);
        sql.append(" FROM ").append(fromClause);
        
        joinClauses.forEach(join -> sql.append(" ").append(join));
        
        if (!whereClauses.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", whereClauses));
        }
        
        if (!groupByClauses.isEmpty()) {
            sql.append(" GROUP BY ").append(String.join(", ", groupByClauses));
        }
        
        if (!havingClauses.isEmpty()) {
            sql.append(" HAVING ").append(String.join(" AND ", havingClauses));
        }
        
        if (!orderByClauses.isEmpty()) {
            sql.append(" ORDER BY ").append(String.join(", ", orderByClauses));
        }
        
        if (limit != null) {
            sql.append(" LIMIT ").append(limit);
        }
        
        if (offset != null) {
            sql.append(" OFFSET ").append(offset);
        }
        
        return sql.toString();
    }
    
    public static class Builder {
        private String selectClause = "*";
        private String fromClause;
        private List<String> joinClauses = new ArrayList<>();
        private List<String> whereClauses = new ArrayList<>();
        private List<String> groupByClauses = new ArrayList<>();
        private List<String> havingClauses = new ArrayList<>();
        private List<String> orderByClauses = new ArrayList<>();
        private Integer limit;
        private Integer offset;
        
        public Builder select(String... columns) {
            this.selectClause = columns.length == 0 ? "*" : String.join(", ", columns);
            return this;
        }
        
        public Builder from(String table) {
            this.fromClause = table;
            return this;
        }
        
        public Builder innerJoin(String table, String condition) {
            this.joinClauses.add("INNER JOIN " + table + " ON " + condition);
            return this;
        }
        
        public Builder leftJoin(String table, String condition) {
            this.joinClauses.add("LEFT JOIN " + table + " ON " + condition);
            return this;
        }
        
        public Builder where(String condition) {
            this.whereClauses.add(condition);
            return this;
        }
        
        public Builder groupBy(String... columns) {
            this.groupByClauses.addAll(Arrays.asList(columns));
            return this;
        }
        
        public Builder having(String condition) {
            this.havingClauses.add(condition);
            return this;
        }
        
        public Builder orderBy(String column) {
            this.orderByClauses.add(column);
            return this;
        }
        
        public Builder orderBy(String column, String direction) {
            this.orderByClauses.add(column + " " + direction);
            return this;
        }
        
        public Builder limit(int limit) {
            this.limit = limit;
            return this;
        }
        
        public Builder offset(int offset) {
            this.offset = offset;
            return this;
        }
        
        public SQLQueryBuilder build() {
            if (fromClause == null) {
                throw new IllegalStateException("FROM clause is required");
            }
            return new SQLQueryBuilder(this);
        }
    }
    
    public static void main(String[] args) {
        // Simple query
        SQLQueryBuilder query1 = SQLQueryBuilder
            .select("name", "email")
            .from("users")
            .where("active = 1")
            .orderBy("name")
            .limit(10)
            .build();
        
        System.out.println("Simple Query:");
        System.out.println(query1.toSQL());
        System.out.println();
        
        // Complex query with joins
        SQLQueryBuilder query2 = SQLQueryBuilder
            .select("u.name", "u.email", "p.title", "c.name as category")
            .from("users u")
            .innerJoin("posts p", "p.user_id = u.id")
            .leftJoin("categories c", "c.id = p.category_id")
            .where("u.active = 1")
            .where("p.published = 1")
            .groupBy("u.id", "p.id")
            .having("COUNT(p.id) > 0")
            .orderBy("u.name", "ASC")
            .orderBy("p.created_at", "DESC")
            .limit(20)
            .offset(10)
            .build();
        
        System.out.println("Complex Query:");
        System.out.println(query2.toSQL());
    }
}