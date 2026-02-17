/**
 * Example 1: Data Mining Template
 */

abstract class DataMiner {
    void mine() {
        openFile();
        extractData();
        parseData();
        analyzeData();
        sendReport();
    }
    abstract void openFile();
    abstract void extractData();
    void parseData() { System.out.println("Parsing data..."); }
    void analyzeData() { System.out.println("Analyzing data..."); }
    void sendReport() { System.out.println("Sending report..."); }
}

class PDFMiner extends DataMiner {
    public void openFile() { System.out.println("Opening PDF..."); }
    public void extractData() { System.out.println("Extracting PDF data..."); }
}

class CSVMiner extends DataMiner {
    public void openFile() { System.out.println("Opening CSV..."); }
    public void extractData() { System.out.println("Extracting CSV data..."); }
}

public class Example1_DataMiner {
    public static void main(String[] args) {
        DataMiner miner = new PDFMiner();
        miner.mine();
    }
}
