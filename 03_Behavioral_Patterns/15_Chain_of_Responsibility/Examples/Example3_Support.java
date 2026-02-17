/**
 * Example 3: Support Chain
 */

interface Support {
    void setNext(Support s);
    void handle(int issueLevel);
}

abstract class SupportChain implements Support {
    protected Support next;
    public void setNext(Support s) { next = s; }
    public void handle(int level) {
        if (next != null) next.handle(level);
    }
}

class Level1Support extends SupportChain {
    public void handle(int level) {
        if (level <= 1) System.out.println("Level 1 handles");
        else super.handle(level);
    }
}

class Level2Support extends SupportChain {
    public void handle(int level) {
        if (level <= 2) System.out.println("Level 2 handles");
        else super.handle(level);
    }
}

public class Example3_Support {
    public static void main(String[] args) {
        Support s = new Level1Support();
        s.setNext(new Level2Support());
        s.handle(2);
    }
}
