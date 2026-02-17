/**
 * Example 5: Document State
 */

interface DocState { void publish(Document doc); }

class Draft implements DocState {
    public void publish(Document doc) { System.out.println("Reviewing..."); doc.setState(new Review()); }
}

class Review implements DocState {
    public void publish(Document doc) { System.out.println("Publishing..."); doc.setState(new Published()); }
}

class Published implements DocState {
    public void publish(Document doc) { System.out.println("Already published"); }
}

class Document {
    private DocState state = new Draft();
    public void setState(DocState s) { state = s; }
    public void publish() { state.publish(this); }
}

public class Example5_DocumentState {
    public static void main(String[] args) {
        Document doc = new Document();
        doc.publish();
        doc.publish();
    }
}
