/**
 * Solution 5: Workflow State
 */

interface WorkflowState { void next(Workflow w); }

class Pending implements WorkflowState {
    public void next(Workflow w) { System.out.println("Processing..."); w.setState(new Processing()); }
}

class Processing implements WorkflowState {
    public void next(Workflow w) { System.out.println("Completed!"); w.setState(new Completed()); }
}

class Completed implements WorkflowState {
    public void next(Workflow w) { }
}

class Workflow {
    private WorkflowState state = new Pending();
    public void setState(WorkflowState s) { state = s; }
    public void next() { state.next(this); }
}

public class Solution5_WorkflowState {
    public static void main(String[] args) {
        Workflow wf = new Workflow();
        wf.next();
    }
}
