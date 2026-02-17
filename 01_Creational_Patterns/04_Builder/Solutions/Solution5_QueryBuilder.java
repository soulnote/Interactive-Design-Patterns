/**
 * Solution 5: Query Builder
 */

class QueryBuilder {
    private String table;
    private StringBuilder select = new StringBuilder("SELECT *");
    private StringBuilder where = new StringBuilder();
    private StringBuilder orderBy = new StringBuilder();
    private int limit = -1;
    
    public QueryBuilder from(String table) {
        this.table = table;
        return this;
    }
    
    public QueryBuilder select(String... columns) {
        select = new StringBuilder("SELECT " + String.join(", ", columns));
        return this;
    }
    
    public QueryBuilder where(String condition) {
        if (where.length() == 0) where.append(" WHERE ");
        else where.append(" AND ");
        where.append(condition);
        return this;
    }
    
    public QueryBuilder orderBy(String column) {
        if (orderBy.length() == 0) orderBy.append(" ORDER BY ");
        else orderBy.append(", ");
        orderBy.append(column);
        return this;
    }
    
    public QueryBuilder limit(int n) {
        this.limit = n;
        return this;
    }
    
    public String build() {
        StringBuilder sql = new StringBuilder();
        sql.append(select).append(" FROM ").append(table);
        if (where.length() > 0) sql.append(where);
        if (orderBy.length() > 0) sql.append(orderBy);
        if (limit > 0) sql.append(" LIMIT ").append(limit);
        return sql.toString();
    }
}

public class Solution5_QueryBuilder {
    public static void main(String[] args) {
        String sql = new QueryBuilder()
            .from("users")
            .select("id", "name", "email")
            .where("age > 18")
            .where("status = 'active'")
            .orderBy("name")
            .limit(10)
            .build();
        
        System.out.println(sql);
    }
}
