/**
 * Example 4: Middleware Chain
 */

interface Middleware {
    void setNext(Middleware m);
    void process(String request);
}

abstract class MiddlewareChain implements Middleware {
    protected Middleware next;
    public void setNext(Middleware m) { next = m; }
    public void process(String req) {
        if (next != null) next.process(req);
    }
}

class AuthMiddleware extends MiddlewareChain {
    public void process(String req) {
        System.out.println("Auth: " + req);
        super.process(req);
    }
}

class LogMiddleware extends MiddlewareChain {
    public void process(String req) {
        System.out.println("Log: " + req);
        super.process(req);
    }
}

public class Example4_Middleware {
    public static void main(String[] args) {
        Middleware m = new AuthMiddleware();
        m.setNext(new LogMiddleware());
        m.process("request");
    }
}
