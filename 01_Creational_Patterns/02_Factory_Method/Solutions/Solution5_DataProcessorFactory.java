/**
 * Solution 5: Data Processing Factory (Master Level)
 * 
 * This solution demonstrates a comprehensive data processing system
 * using the Factory Method pattern with support for various data sources and formats.
 */

import java.util.*;
import java.util.concurrent.*;
import java.util.function.Function;
import java.util.stream.Collectors;

// ==================== DATA MODELS ====================

class DataRecord {
    private String id;
    private Map<String, Object> fields;
    private Date timestamp;

    public DataRecord(String id) {
        this.id = id;
        this.fields = new HashMap<>();
        this.timestamp = new Date();
    }

    public void setField(String key, Object value) {
        fields.put(key, value);
    }

    public Object getField(String key) {
        return fields.get(key);
    }

    public String getId() { return id; }
    public Date getTimestamp() { return timestamp; }
    public Map<String, Object> getFields() { return fields; }

    @Override
    public String toString() {
        return "DataRecord{id='" + id + "', fields=" + fields + "}";
    }
}

class ProcessingResult {
    private boolean success;
    private int recordsProcessed;
    private List<String> errors;
    private Map<String, Object> metrics;
    private long processingTimeMs;

    public ProcessingResult() {
        this.errors = new ArrayList<>();
        this.metrics = new HashMap<>();
    }

    public void addError(String error) { errors.add(error); }
    public void setSuccess(boolean success) { this.success = success; }
    public void setRecordsProcessed(int count) { this.recordsProcessed = count; }
    public void setProcessingTimeMs(long time) { this.processingTimeMs = time; }
    public void addMetric(String key, Object value) { metrics.put(key, value); }

    public boolean isSuccess() { return success; }
    public int getRecordsProcessed() { return recordsProcessed; }
    public List<String> getErrors() { return errors; }
    public Map<String, Object> getMetrics() { return metrics; }
    public long getProcessingTimeMs() { return processingTimeMs; }

    @Override
    public String toString() {
        return String.format("ProcessingResult{success=%s, records=%d, errors=%d, time=%dms}",
            success, recordsProcessed, errors.size(), processingTimeMs);
    }
}

// ==================== DATA SOURCE INTERFACES ====================

interface DataSource {
    void connect() throws Exception;
    void disconnect();
    List<DataRecord> fetchRecords(int limit) throws Exception;
    boolean isConnected();
}

interface DataProcessor {
    ProcessingResult process(List<DataRecord> records);
    String getProcessorName();
}

interface DataSink {
    void write(List<DataRecord> records) throws Exception;
    void flush();
}

// ==================== CONCRETE DATA SOURCES ====================

class DatabaseDataSource implements DataSource {
    private String connectionString;
    private String query;
    private boolean connected = false;
    private List<DataRecord> mockData;

    public DatabaseDataSource(String connectionString, String query) {
        this.connectionString = connectionString;
        this.query = query;
        this.mockData = generateMockData(50);
    }

    private List<DataRecord> generateMockData(int count) {
        List<DataRecord> records = new ArrayList<>();
        String[] types = {"user", "order", "product", "transaction"};
        for (int i = 0; i < count; i++) {
            DataRecord record = new DataRecord("db_" + i);
            record.setField("type", types[i % types.length]);
            record.setField("value", Math.random() * 1000);
            record.setField("status", i % 2 == 0 ? "active" : "pending");
            records.add(record);
        }
        return records;
    }

    @Override
    public void connect() throws Exception {
        System.out.println("Connecting to database: " + connectionString);
        Thread.sleep(100); // Simulate connection time
        connected = true;
        System.out.println("Database connected successfully");
    }

    @Override
    public void disconnect() {
        System.out.println("Disconnecting from database");
        connected = false;
    }

    @Override
    public List<DataRecord> fetchRecords(int limit) throws Exception {
        if (!connected) throw new Exception("Not connected to database");
        System.out.println("Fetching " + limit + " records from database...");
        return mockData.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    public boolean isConnected() { return connected; }
}

class APIDataSource implements DataSource {
    private String apiEndpoint;
    private Map<String, String> headers;
    private boolean connected = false;
    private List<DataRecord> mockData;

    public APIDataSource(String apiEndpoint) {
        this.apiEndpoint = apiEndpoint;
        this.headers = new HashMap<>();
        this.mockData = generateMockData(30);
    }

    private List<DataRecord> generateMockData(int count) {
        List<DataRecord> records = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            DataRecord record = new DataRecord("api_" + i);
            record.setField("source", "api");
            record.setField("data", "payload_" + i);
            record.setField("priority", i % 3);
            records.add(record);
        }
        return records;
    }

    @Override
    public void connect() throws Exception {
        System.out.println("Connecting to API: " + apiEndpoint);
        Thread.sleep(50);
        connected = true;
        System.out.println("API connected successfully");
    }

    @Override
    public void disconnect() { connected = false; }

    @Override
    public List<DataRecord> fetchRecords(int limit) throws Exception {
        if (!connected) throw new Exception("Not connected to API");
        System.out.println("Fetching " + limit + " records from API...");
        return mockData.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    public boolean isConnected() { return connected; }
}

class FileDataSource implements DataSource {
    private String filePath;
    private boolean connected = false;
    private List<DataRecord> mockData;

    public FileDataSource(String filePath) {
        this.filePath = filePath;
        this.mockData = generateMockData(20);
    }

    private List<DataRecord> generateMockData(int count) {
        List<DataRecord> records = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            DataRecord record = new DataRecord("file_" + i);
            record.setField("filename", "data_" + i + ".csv");
            record.setField("size", (int)(Math.random() * 10000));
            record.setField("format", "csv");
            records.add(record);
        }
        return records;
    }

    @Override
    public void connect() throws Exception {
        System.out.println("Reading from file: " + filePath);
        connected = true;
    }

    @Override
    public void disconnect() { connected = false; }

    @Override
    public List<DataRecord> fetchRecords(int limit) throws Exception {
        if (!connected) throw new Exception("File not open");
        System.out.println("Reading " + limit + " records from file...");
        return mockData.stream().limit(limit).collect(Collectors.toList());
    }

    @Override
    public boolean isConnected() { return connected; }
}

class StreamingDataSource implements DataSource {
    private String streamTopic;
    private boolean connected = false;
    private int recordCounter = 0;

    public StreamingDataSource(String streamTopic) {
        this.streamTopic = streamTopic;
    }

    @Override
    public void connect() throws Exception {
        System.out.println("Connecting to stream: " + streamTopic);
        connected = true;
    }

    @Override
    public void disconnect() { connected = false; }

    @Override
    public List<DataRecord> fetchRecords(int limit) throws Exception {
        if (!connected) throw new Exception("Stream not connected");
        System.out.println("Fetching " + limit + " records from stream...");
        List<DataRecord> records = new ArrayList<>();
        for (int i = 0; i < limit; i++) {
            DataRecord record = new DataRecord("stream_" + recordCounter++);
            record.setField("topic", streamTopic);
            record.setField("sequence", recordCounter);
            record.setField("data", "event_" + recordCounter);
            records.add(record);
        }
        return records;
    }

    @Override
    public boolean isConnected() { return connected; }
}

// ==================== CONCRETE DATA PROCESSORS ====================

class ValidationProcessor implements DataProcessor {
    @Override
    public ProcessingResult process(List<DataRecord> records) {
        ProcessingResult result = new ProcessingResult();
        long startTime = System.currentTimeMillis();

        int validCount = 0;
        int invalidCount = 0;

        for (DataRecord record : records) {
            boolean valid = validateRecord(record);
            if (valid) {
                validCount++;
            } else {
                invalidCount++;
                result.addError("Invalid record: " + record.getId());
            }
        }

        result.setSuccess(invalidCount == 0);
        result.setRecordsProcessed(records.size());
        result.addMetric("validRecords", validCount);
        result.addMetric("invalidRecords", invalidCount);
        result.setProcessingTimeMs(System.currentTimeMillis() - startTime);

        return result;
    }

    private boolean validateRecord(DataRecord record) {
        return record.getId() != null && !record.getId().isEmpty() &&
               record.getFields() != null && !record.getFields().isEmpty();
    }

    @Override
    public String getProcessorName() { return "ValidationProcessor"; }
}

class TransformationProcessor implements DataProcessor {
    @Override
    public ProcessingResult process(List<DataRecord> records) {
        ProcessingResult result = new ProcessingResult();
        long startTime = System.currentTimeMillis();

        for (DataRecord record : records) {
            transformRecord(record);
        }

        result.setSuccess(true);
        result.setRecordsProcessed(records.size());
        result.addMetric("transformedRecords", records.size());
        result.setProcessingTimeMs(System.currentTimeMillis() - startTime);

        return result;
    }

    private void transformRecord(DataRecord record) {
        // Normalize field names to uppercase
        Map<String, Object> newFields = new HashMap<>();
        for (Map.Entry<String, Object> entry : record.getFields().entrySet()) {
            String newKey = entry.getKey().toUpperCase();
            Object value = entry.getValue();

            // Transform string values
            if (value instanceof String) {
                value = ((String) value).trim().toLowerCase();
            }

            newFields.put(newKey, value);
        }
        record.getFields().clear();
        record.getFields().putAll(newFields);
    }

    @Override
    public String getProcessorName() { return "TransformationProcessor"; }
}

class AggregationProcessor implements DataProcessor {
    @Override
    public ProcessingResult process(List<DataRecord> records) {
        ProcessingResult result = new ProcessingResult();
        long startTime = System.currentTimeMillis();

        Map<String, Integer> counts = new HashMap<>();
        double sum = 0;
        int numericCount = 0;

        for (DataRecord record : records) {
            Object type = record.getField("type");
            if (type != null) {
                String key = type.toString();
                counts.put(key, counts.getOrDefault(key, 0) + 1);
            }

            Object value = record.getField("value");
            if (value instanceof Number) {
                sum += ((Number) value).doubleValue();
                numericCount++;
            }
        }

        result.setSuccess(true);
        result.setRecordsProcessed(records.size());
        result.addMetric("typeCounts", counts);
        result.addMetric("totalSum", sum);
        result.addMetric("averageValue", numericCount > 0 ? sum / numericCount : 0);
        result.setProcessingTimeMs(System.currentTimeMillis() - startTime);

        return result;
    }

    @Override
    public String getProcessorName() { return "AggregationProcessor"; }
}

class EnrichmentProcessor implements DataProcessor {
    @Override
    public ProcessingResult process(List<DataRecord> records) {
        ProcessingResult result = new ProcessingResult();
        long startTime = System.currentTimeMillis();

        for (DataRecord record : records) {
            enrichRecord(record);
        }

        result.setSuccess(true);
        result.setRecordsProcessed(records.size());
        result.addMetric("enrichedRecords", records.size());
        result.setProcessingTimeMs(System.currentTimeMillis() - startTime);

        return result;
    }

    private void enrichRecord(DataRecord record) {
        record.setField("processed_at", new Date());
        record.setField("processor_version", "1.0.0");
        record.setField("environment", "production");

        // Add computed fields
        if (record.getField("value") != null) {
            double value = ((Number) record.getField("value")).doubleValue();
            record.setField("value_squared", value * value);
            record.setField("value_category", value > 500 ? "high" : "low");
        }
    }

    @Override
    public String getProcessorName() { return "EnrichmentProcessor"; }
}

// ==================== DATA SINKS ====================

class DatabaseSink implements DataSink {
    private String connectionString;

    public DatabaseSink(String connectionString) {
        this.connectionString = connectionString;
    }

    @Override
    public void write(List<DataRecord> records) throws Exception {
        System.out.println("Writing " + records.size() + " records to database...");
    }

    @Override
    public void flush() {
        System.out.println("Flushing database buffer...");
    }
}

class FileSink implements DataSink {
    private String filePath;

    public FileSink(String filePath) {
        this.filePath = filePath;
    }

    @Override
    public void write(List<DataRecord> records) throws Exception {
        System.out.println("Writing " + records.size() + " records to file: " + filePath);
    }

    @Override
    public void flush() {
        System.out.println("Flushing file buffer...");
    }
}

class APISink implements DataSink {
    private String apiEndpoint;

    public APISink(String apiEndpoint) {
        this.apiEndpoint = apiEndpoint;
    }

    @Override
    public void write(List<DataRecord> records) throws Exception {
        System.out.println("Sending " + records.size() + " records to API: " + apiEndpoint);
    }

    @Override
    public void flush() {
        System.out.println("API buffer flushed");
    }
}

// ==================== ABSTRACT FACTORY ====================

abstract class DataProcessorFactory {
    public abstract DataSource createDataSource();
    public abstract DataProcessor createProcessor();
    public abstract DataSink createSink();

    public ProcessingResult executePipeline(int recordLimit) {
        try {
            // Connect to source
            DataSource source = createDataSource();
            source.connect();

            // Fetch data
            List<DataRecord> records = source.fetchRecords(recordLimit);
            System.out.println("Fetched " + records.size() + " records");

            // Process data
            DataProcessor processor = createProcessor();
            ProcessingResult result = processor.process(records);

            // Write to sink if successful
            if (result.isSuccess()) {
                DataSink sink = createSink();
                sink.write(records);
                sink.flush();
            }

            // Disconnect
            source.disconnect();

            return result;
        } catch (Exception e) {
            ProcessingResult result = new ProcessingResult();
            result.setSuccess(false);
            result.addError("Pipeline execution failed: " + e.getMessage());
            return result;
        }
    }
}

// ==================== CONCRETE FACTORIES ====================

class ETLDatabaseFactory extends DataProcessorFactory {
    private String connectionString;
    private String query;

    public ETLDatabaseFactory(String connectionString, String query) {
        this.connectionString = connectionString;
        this.query = query;
    }

    @Override
    public DataSource createDataSource() {
        return new DatabaseDataSource(connectionString, query);
    }

    @Override
    public DataProcessor createProcessor() {
        return new ValidationProcessor();
    }

    @Override
    public DataSink createSink() {
        return new DatabaseSink(connectionString);
    }
}

class ETLAPIFactory extends DataProcessorFactory {
    private String apiEndpoint;

    public ETLAPIFactory(String apiEndpoint) {
        this.apiEndpoint = apiEndpoint;
    }

    @Override
    public DataSource createDataSource() {
        return new APIDataSource(apiEndpoint);
    }

    @Override
    public DataProcessor createProcessor() {
        return new TransformationProcessor();
    }

    @Override
    public DataSink createSink() {
        return new APISink(apiEndpoint);
    }
}

class ETLStreamFactory extends DataProcessorFactory {
    private String streamTopic;

    public ETLStreamFactory(String streamTopic) {
        this.streamTopic = streamTopic;
    }

    @Override
    public DataSource createDataSource() {
        return new StreamingDataSource(streamTopic);
    }

    @Override
    public DataProcessor createProcessor() {
        return new EnrichmentProcessor();
    }

    @Override
    public DataSink createSink() {
        return new DatabaseSink("jdbc:default://stream-processor");
    }
}

// ==================== PIPELINE ORCHESTRATOR ====================

class PipelineOrchestrator {
    private List<DataProcessorFactory> factories = new ArrayList<>();
    private ExecutorService executor = Executors.newFixedThreadPool(5);

    public void registerFactory(DataProcessorFactory factory) {
        factories.add(factory);
    }

    public ProcessingResult runPipeline(int factoryIndex, int recordLimit) {
        if (factoryIndex < 0 || factoryIndex >= factories.size()) {
            throw new IndexOutOfBoundsException("Invalid factory index");
        }
        return factories.get(factoryIndex).executePipeline(recordLimit);
    }

    public List<ProcessingResult> runAllPipelines(int recordLimit) {
        List<Callable<ProcessingResult>> tasks = new ArrayList<>();
        for (DataProcessorFactory factory : factories) {
            final DataProcessorFactory f = factory;
            tasks.add(() -> f.executePipeline(recordLimit));
        }

        try {
            List<Future<ProcessingResult>> futures = executor.invokeAll(tasks);
            List<ProcessingResult> results = new ArrayList<>();
            for (Future<ProcessingResult> future : futures) {
                results.add(future.get());
            }
            return results;
        } catch (Exception e) {
            throw new RuntimeException("Pipeline execution failed", e);
        }
    }

    public void shutdown() {
        executor.shutdown();
    }
}

// ==================== MAIN DEMONSTRATION ====================

public class Solution5_DataProcessorFactory {
    public static void main(String[] args) {
        System.out.println("=== Data Processor Factory Demo ===\n");

        PipelineOrchestrator orchestrator = new PipelineOrchestrator();

        // Register factories
        orchestrator.registerFactory(new ETLDatabaseFactory("jdbc:mysql://localhost:3306/mydb", "SELECT * FROM records"));
        orchestrator.registerFactory(new ETLAPIFactory("https://api.example.com/data"));
        orchestrator.registerFactory(new ETLStreamFactory("kafka://events-topic"));

        // Run individual pipelines
        System.out.println("=== Running Database ETL Pipeline ===");
        ProcessingResult dbResult = orchestrator.runPipeline(0, 10);
        System.out.println("Result: " + dbResult);
        System.out.println();

        System.out.println("=== Running API ETL Pipeline ===");
        ProcessingResult apiResult = orchestrator.runPipeline(1, 10);
        System.out.println("Result: " + apiResult);
        System.out.println();

        System.out.println("=== Running Stream ETL Pipeline ===");
        ProcessingResult streamResult = orchestrator.runPipeline(2, 10);
        System.out.println("Result: " + streamResult);
        System.out.println();

        // Run all pipelines
        System.out.println("=== Running All Pipelines ===");
        List<ProcessingResult> allResults = orchestrator.runAllPipelines(5);
        for (int i = 0; i < allResults.size(); i++) {
            System.out.println("Pipeline " + i + ": " + allResults.get(i));
        }

        orchestrator.shutdown();
        System.out.println("\n✓ Data Processor Factory implementation complete!");
    }
}

/*
 * KEY LEARNING POINTS:
 * 
 * 1. Factory Method Implementation:
 *    - Abstract factory with createDataSource(), createProcessor(), createSink()
 *    - Concrete factories for different data pipelines (Database, API, Stream)
 *    - Each factory creates compatible components for the pipeline
 * 
 * 2. Data Processing Pipeline:
 *    - Data sources fetch data from various sources
 *    - Data processors transform, validate, aggregate, and enrich data
 *    - Data sinks write processed data to destinations
 * 
 * 3. Pipeline Orchestration:
 *    - Orchestrator manages multiple ETL pipelines
 *    - Can execute pipelines individually or in parallel
 *    - Provides consistent error handling and result tracking
 * 
 * 4. Processing Results:
 *    - Track success/failure status
 *    - Record processing metrics
 *    - Capture errors for debugging
 * 
 * 5. Real-World Considerations:
 *    - Connection pooling and resource management
 *    - Error handling and retry logic
 *    - Monitoring and logging
 *    - Scalability with async processing
 */
