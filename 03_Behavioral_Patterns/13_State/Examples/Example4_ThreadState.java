/**
 * Example 4: Thread State
 */

interface ThreadState { void handle(ThreadContext ctx); }

class NewState implements ThreadState {
    public void handle(ThreadContext ctx) { System.out.println("Starting thread"); ctx.setState(new RunnableState()); }
}

class RunnableState implements ThreadState {
    public void handle(ThreadContext ctx) { System.out.println("Running thread"); ctx.setState(new BlockedState()); }
}

class BlockedState implements ThreadState {
    public void handle(ThreadContext ctx) { System.out.println("Thread blocked"); ctx.setState(new TerminatedState()); }
}

class TerminatedState implements ThreadState {
    public void handle(ThreadContext ctx) { System.out.println("Thread terminated"); }
}

class ThreadContext {
    private ThreadState state = new NewState();
    public void setState(ThreadState s) { state = s; }
    public void run() { state.handle(this); }
}

public class Example4_ThreadState {
    public static void main(String[] args) {
        ThreadContext ctx = new ThreadContext();
        ctx.run();
        ctx.run();
    }
}
