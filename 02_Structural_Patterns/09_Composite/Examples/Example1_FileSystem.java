/**
 * Example 1: File System Composite
 * 
 * Demonstrates file and folder hierarchy.
 */

interface FileSystemComponent {
    void show(String indent);
}

class File implements FileSystemComponent {
    private String name;
    
    public File(String name) { this.name = name; }
    
    @Override
    public void show(String indent) {
        System.out.println(indent + "- " + name);
    }
}

class Folder implements FileSystemComponent {
    private String name;
    private java.util.List<FileSystemComponent> children = new java.util.ArrayList<>();
    
    public Folder(String name) { this.name = name; }
    
    public void add(FileSystemComponent component) {
        children.add(component);
    }
    
    @Override
    public void show(String indent) {
        System.out.println(indent + "+ " + name + "/");
        for (FileSystemComponent child : children) {
            child.show(indent + "  ");
        }
    }
}

public class Example1_FileSystem {
    public static void main(String[] args) {
        Folder root = new Folder("root");
        Folder docs = new Folder("documents");
        Folder pics = new Folder("pictures");
        
        docs.add(new File("resume.pdf"));
        docs.add(new File("notes.txt"));
        
        pics.add(new File("photo.jpg"));
        
        root.add(docs);
        root.add(pics);
        root.add(new File("readme.txt"));
        
        root.show("");
    }
}
