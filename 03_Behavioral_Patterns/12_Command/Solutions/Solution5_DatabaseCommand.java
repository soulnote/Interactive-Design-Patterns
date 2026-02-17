/**
 * Solution 5: Database Command
 */

interface Command { void execute(); void undo(); }

class Database {
    public void insert(String data) { System.out.println("Inserted: " + data); }
    public void delete(String data) { System.out.println("Deleted: " + data); }
}

class InsertCommand implements Command {
    private Database db; private String data;
    public InsertCommand(Database d, String data) { db = d; this.data = data; }
    public void execute() { db.insert(data); }
    public void undo() { db.delete(data); }
}

public class Solution5_DatabaseCommand {
    public static void main(String[] args) {
        Database db = new Database();
        Command cmd = new InsertCommand(db, "User1");
        cmd.execute();
        cmd.undo();
    }
}
