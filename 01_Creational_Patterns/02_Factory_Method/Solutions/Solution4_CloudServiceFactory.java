/**
 * Solution 4: Cloud Service Factory (Expert Level)
 * 
 * This solution demonstrates a comprehensive cloud service abstraction layer
 * using the Factory Method pattern with support for multiple providers.
 */

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

// ==================== INTERFACES ====================

/**
 * Core cloud service interface
 */
interface CloudService {
    String getServiceName();
    void deploy();
    void start();
    void stop();
    void destroy();
    String getStatus();
}

/**
 * Compute service interface
 */
interface ComputeService extends CloudService {
    void setInstanceType(String type);
    void setImageId(String imageId);
    String getInstanceId();
}

/**
 * Storage service interface  
 */
interface StorageService extends CloudService {
    void setCapacity(int gb);
    void uploadObject(String key, byte[] data);
    byte[] downloadObject(String key);
    String getBucketName();
}

/**
 * Database service interface
 */
interface DatabaseService extends CloudService {
    void setDatabaseEngine(String engine);
    void setVersion(String version);
    String getConnectionString();
    void executeQuery(String query);
}

// ==================== CONCRETE SERVICES - AWS ====================

class AWSEC2Service implements ComputeService {
    private String instanceId;
    private String instanceType = "t2.micro";
    private String imageId = "ami-12345";
    private String status = "stopped";
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public AWSEC2Service() {
        this.instanceId = "i-" + String.format("%08d", idCounter.getAndIncrement());
    }

    @Override
    public String getServiceName() { return "AWS EC2"; }

    @Override
    public void deploy() {
        System.out.println("Deploying AWS EC2 instance: " + instanceId);
        System.out.println("  Instance Type: " + instanceType);
        System.out.println("  AMI: " + imageId);
        status = "deployed";
    }

    @Override
    public void start() {
        System.out.println("Starting AWS EC2 instance: " + instanceId);
        status = "running";
    }

    @Override
    public void stop() {
        System.out.println("Stopping AWS EC2 instance: " + instanceId);
        status = "stopped";
    }

    @Override
    public void destroy() {
        System.out.println("Destroying AWS EC2 instance: " + instanceId);
        status = "terminated";
    }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setInstanceType(String type) { this.instanceType = type; }

    @Override
    public void setImageId(String imageId) { this.imageId = imageId; }

    @Override
    public String getInstanceId() { return instanceId; }
}

class AWSS3Storage implements StorageService {
    private String bucketName;
    private int capacity = 100; // GB
    private String status = "stopped";
    private Map<String, byte[]> objects = new ConcurrentHashMap<>();
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public AWSS3Storage() {
        this.bucketName = "bucket-" + idCounter.getAndIncrement();
    }

    @Override
    public String getServiceName() { return "AWS S3"; }

    @Override
    public void deploy() {
        System.out.println("Creating AWS S3 bucket: " + bucketName);
        System.out.println("  Capacity: " + capacity + " GB");
        status = "deployed";
    }

    @Override
    public void start() { status = "running"; }

    @Override
    public void stop() { status = "stopped"; }

    @Override
    public void destroy() {
        System.out.println("Deleting AWS S3 bucket: " + bucketName);
        objects.clear();
        status = "deleted";
    }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setCapacity(int gb) { this.capacity = gb; }

    @Override
    public void uploadObject(String key, byte[] data) {
        objects.put(key, data);
        System.out.println("Uploaded object to S3: " + key + " (" + data.length + " bytes)");
    }

    @Override
    public byte[] downloadObject(String key) {
        return objects.get(key);
    }

    @Override
    public String getBucketName() { return bucketName; }
}

class AWSRDSDatabase implements DatabaseService {
    private String instanceId;
    private String databaseEngine = "mysql";
    private String version = "8.0";
    private String status = "stopped";
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public AWSRDSDatabase() {
        this.instanceId = "db-" + idCounter.getAndIncrement();
    }

    @Override
    public String getServiceName() { return "AWS RDS"; }

    @Override
    public void deploy() {
        System.out.println("Deploying AWS RDS instance: " + instanceId);
        System.out.println("  Engine: " + databaseEngine + " " + version);
        status = "deployed";
    }

    @Override
    public void start() {
        System.out.println("Starting AWS RDS instance: " + instanceId);
        status = "running";
    }

    @Override
    public void stop() {
        System.out.println("Stopping AWS RDS instance: " + instanceId);
        status = "stopped";
    }

    @Override
    public void destroy() {
        System.out.println("Deleting AWS RDS instance: " + instanceId);
        status = "deleted";
    }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setDatabaseEngine(String engine) { this.databaseEngine = engine; }

    @Override
    public void setVersion(String version) { this.version = version; }

    @Override
    public String getConnectionString() {
        return String.format("jdbc:%s://%s.amazonaws.com:3306/mydb", databaseEngine, instanceId);
    }

    @Override
    public void executeQuery(String query) {
        System.out.println("Executing on RDS: " + query);
    }
}

// ==================== CONCRETE SERVICES - AZURE ====================

class AzureVMService implements ComputeService {
    private String vmName;
    private String size = "Standard_B1s";
    private String image = "UbuntuLTS";
    private String status = "stopped";
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public AzureVMService() {
        this.vmName = "vm-" + idCounter.getAndIncrement();
    }

    @Override
    public String getServiceName() { return "Azure VM"; }

    @Override
    public void deploy() {
        System.out.println("Deploying Azure VM: " + vmName);
        System.out.println("  Size: " + size);
        System.out.println("  Image: " + image);
        status = "deployed";
    }

    @Override
    public void start() { status = "running"; }

    @Override
    public void stop() { status = "stopped"; }

    @Override
    public void destroy() { status = "deleted"; }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setInstanceType(String type) { this.size = type; }

    @Override
    public void setImageId(String image) { this.image = image; }

    @Override
    public String getInstanceId() { return vmName; }
}

class AzureBlobStorage implements StorageService {
    private String containerName;
    private int capacity = 100;
    private String status = "stopped";
    private Map<String, byte[]> objects = new ConcurrentHashMap<>();
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public AzureBlobStorage() {
        this.containerName = "container" + idCounter.getAndIncrement();
    }

    @Override
    public String getServiceName() { return "Azure Blob Storage"; }

    @Override
    public void deploy() {
        System.out.println("Creating Azure Blob container: " + containerName);
        status = "deployed";
    }

    @Override
    public void start() { status = "running"; }

    @Override
    public void stop() { status = "stopped"; }

    @Override
    public void destroy() {
        System.out.println("Deleting Azure Blob container: " + containerName);
        objects.clear();
    }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setCapacity(int gb) { this.capacity = gb; }

    @Override
    public void uploadObject(String key, byte[] data) {
        objects.put(key, data);
    }

    @Override
    public byte[] downloadObject(String key) { return objects.get(key); }

    @Override
    public String getBucketName() { return containerName; }
}

class AzureSQLDatabase implements DatabaseService {
    private String dbName;
    private String engine = "sqlserver";
    private String version = "15.0";
    private String status = "stopped";
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public AzureSQLDatabase() {
        this.dbName = "sqldb-" + idCounter.getAndIncrement();
    }

    @Override
    public String getServiceName() { return "Azure SQL Database"; }

    @Override
    public void deploy() {
        System.out.println("Deploying Azure SQL: " + dbName);
        status = "deployed";
    }

    @Override
    public void start() { status = "running"; }

    @Override
    public void stop() { status = "stopped"; }

    @Override
    public void destroy() { status = "deleted"; }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setDatabaseEngine(String engine) { this.engine = engine; }

    @Override
    public void setVersion(String version) { this.version = version; }

    @Override
    public String getConnectionString() {
        return String.format("jdbc:sqlserver://%s.database.windows.net:1433", dbName);
    }

    @Override
    public void executeQuery(String query) {
        System.out.println("Executing on Azure SQL: " + query);
    }
}

// ==================== CONCRETE SERVICES - GCP ====================

class GCPComputeEngine implements ComputeService {
    private String instanceName;
    private String machineType = "e2-micro";
    private String image = "ubuntu-2004";
    private String status = "stopped";
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public GCPComputeEngine() {
        this.instanceName = "instance-" + idCounter.getAndIncrement();
    }

    @Override
    public String getServiceName() { return "GCP Compute Engine"; }

    @Override
    public void deploy() {
        System.out.println("Creating GCP instance: " + instanceName);
        status = "deployed";
    }

    @Override
    public void start() { status = "running"; }

    @Override
    public void stop() { status = "stopped"; }

    @Override
    public void destroy() { status = "terminated"; }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setInstanceType(String type) { this.machineType = type; }

    @Override
    public void setImageId(String image) { this.image = image; }

    @Override
    public String getInstanceId() { return instanceName; }
}

class GCPStorageBucket implements StorageService {
    private String bucketName;
    private int capacity = 100;
    private String status = "stopped";
    private Map<String, byte[]> objects = new ConcurrentHashMap<>();
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public GCPStorageBucket() {
        this.bucketName = "gs://bucket-" + idCounter.getAndIncrement();
    }

    @Override
    public String getServiceName() { return "GCP Cloud Storage"; }

    @Override
    public void deploy() {
        System.out.println("Creating GCP bucket: " + bucketName);
        status = "deployed";
    }

    @Override
    public void start() { status = "running"; }

    @Override
    public void stop() { status = "stopped"; }

    @Override
    public void destroy() {
        System.out.println("Deleting GCP bucket: " + bucketName);
        objects.clear();
    }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setCapacity(int gb) { this.capacity = gb; }

    @Override
    public void uploadObject(String key, byte[] data) { objects.put(key, data); }

    @Override
    public byte[] downloadObject(String key) { return objects.get(key); }

    @Override
    public String getBucketName() { return bucketName; }
}

class GCPCloudSQL implements DatabaseService {
    private String instanceName;
    private String engine = "mysql";
    private String version = "8.0";
    private String status = "stopped";
    private static final AtomicInteger idCounter = new AtomicInteger(1);

    public GCPCloudSQL() {
        this.instanceName = "cloudsql-" + idCounter.getAndIncrement();
    }

    @Override
    public String getServiceName() { return "GCP Cloud SQL"; }

    @Override
    public void deploy() {
        System.out.println("Deploying GCP Cloud SQL: " + instanceName);
        status = "deployed";
    }

    @Override
    public void start() { status = "running"; }

    @Override
    public void stop() { status = "stopped"; }

    @Override
    public void destroy() { status = "deleted"; }

    @Override
    public String getStatus() { return status; }

    @Override
    public void setDatabaseEngine(String engine) { this.engine = engine; }

    @Override
    public void setVersion(String version) { this.version = version; }

    @Override
    public String getConnectionString() {
        return String.format("jdbc:%s://%s.cloudsql.google.com:3306", engine, instanceName);
    }

    @Override
    public void executeQuery(String query) {
        System.out.println("Executing on Cloud SQL: " + query);
    }
}

// ==================== CLOUD PROVIDER ENUM ====================

enum CloudProvider {
    AWS("AWS", "us-east-1"),
    AZURE("Azure", "eastus"),
    GCP("GCP", "us-central1");

    private final String name;
    private final String region;

    CloudProvider(String name, String region) {
        this.name = name;
        this.region = region;
    }

    public String getName() { return name; }
    public String getRegion() { return region; }
}

// ==================== ABSTRACT FACTORY ====================

abstract class CloudServiceFactory {
    protected CloudProvider provider;
    protected Map<String, Object> config;

    public CloudServiceFactory(CloudProvider provider) {
        this.provider = provider;
        this.config = new HashMap<>();
    }

    public abstract ComputeService createComputeService();
    public abstract StorageService createStorageService();
    public abstract DatabaseService createDatabaseService();

    public void configure(String key, Object value) {
        config.put(key, value);
    }

    public Object getConfig(String key) {
        return config.get(key);
    }
}

// ==================== CONCRETE FACTORIES ====================

class AWSCloudFactory extends CloudServiceFactory {
    public AWSCloudFactory() {
        super(CloudProvider.AWS);
    }

    @Override
    public ComputeService createComputeService() {
        AWSEC2Service service = new AWSEC2Service();
        service.deploy();
        return service;
    }

    @Override
    public StorageService createStorageService() {
        AWSS3Storage service = new AWSS3Storage();
        service.deploy();
        return service;
    }

    @Override
    public DatabaseService createDatabaseService() {
        AWSRDSDatabase service = new AWSRDSDatabase();
        service.deploy();
        return service;
    }
}

class AzureCloudFactory extends CloudServiceFactory {
    public AzureCloudFactory() {
        super(CloudProvider.AZURE);
    }

    @Override
    public ComputeService createComputeService() {
        AzureVMService service = new AzureVMService();
        service.deploy();
        return service;
    }

    @Override
    public StorageService createStorageService() {
        AzureBlobStorage service = new AzureBlobStorage();
        service.deploy();
        return service;
    }

    @Override
    public DatabaseService createDatabaseService() {
        AzureSQLDatabase service = new AzureSQLDatabase();
        service.deploy();
        return service;
    }
}

class GCPCloudFactory extends CloudServiceFactory {
    public GCPCloudFactory() {
        super(CloudProvider.GCP);
    }

    @Override
    public ComputeService createComputeService() {
        GCPComputeEngine service = new GCPComputeEngine();
        service.deploy();
        return service;
    }

    @Override
    public StorageService createStorageService() {
        GCPStorageBucket service = new GCPStorageBucket();
        service.deploy();
        return service;
    }

    @Override
    public DatabaseService createDatabaseService() {
        GCPCloudSQL service = new GCPCloudSQL();
        service.deploy();
        return service;
    }
}

// ==================== CLOUD ORCHESTRATOR ====================

class CloudOrchestrator {
    private Map<CloudProvider, CloudServiceFactory> factories = new EnumMap<>(CloudProvider.class);
    private Map<String, CloudService> deployedServices = new ConcurrentHashMap<>();
    private ExecutorService executor = Executors.newFixedThreadPool(10);

    public void registerFactory(CloudProvider provider, CloudServiceFactory factory) {
        factories.put(provider, factory);
    }

    public ComputeService deployCompute(CloudProvider provider, String name) {
        CloudServiceFactory factory = factories.get(provider);
        if (factory == null) {
            throw new IllegalArgumentException("Unknown provider: " + provider);
        }
        ComputeService service = factory.createComputeService();
        deployedServices.put(name, service);
        return service;
    }

    public StorageService deployStorage(CloudProvider provider, String name) {
        CloudServiceFactory factory = factories.get(provider);
        StorageService service = factory.createStorageService();
        deployedServices.put(name, service);
        return service;
    }

    public DatabaseService deployDatabase(CloudProvider provider, String name) {
        CloudServiceFactory factory = factories.get(provider);
        DatabaseService service = factory.createDatabaseService();
        deployedServices.put(name, service);
        return service;
    }

    public void startAllServices() {
        System.out.println("\n=== Starting All Services ===");
        for (CloudService service : deployedServices.values()) {
            service.start();
        }
    }

    public void stopAllServices() {
        System.out.println("\n=== Stopping All Services ===");
        for (CloudService service : deployedServices.values()) {
            service.stop();
        }
    }

    public void destroyAllServices() {
        System.out.println("\n=== Destroying All Services ===");
        for (CloudService service : deployedServices.values()) {
            service.destroy();
        }
        deployedServices.clear();
    }

    public Map<String, String> getAllServiceStatuses() {
        Map<String, String> statuses = new HashMap<>();
        for (Map.Entry<String, CloudService> entry : deployedServices.entrySet()) {
            statuses.put(entry.getKey(), entry.getValue().getStatus());
        }
        return statuses;
    }

    public void shutdown() {
        destroyAllServices();
        executor.shutdown();
    }
}

// ==================== COST CALCULATOR ====================

class CloudCostCalculator {
    private static final Map<CloudProvider, Map<String, Double>> RATES = new EnumMap<>(CloudProvider.class);

    static {
        Map<String, Double> awsRates = new HashMap<>();
        awsRates.put("ec2.t2.micro", 0.0104);
        awsRates.put("ec2.t2.small", 0.0208);
        awsRates.put("s3.per.gb", 0.023);
        awsRates.put("rds.mysql", 0.0174);
        RATES.put(CloudProvider.AWS, awsRates);

        Map<String, Double> azureRates = new HashMap<>();
        azureRates.put("vm.b1s", 0.0104);
        azureRates.put("vm.b2s", 0.0416);
        azureRates.put("blob.per.gb", 0.0184);
        azureRates.put("sql.per.dtu", 0.0052);
        RATES.put(CloudProvider.AZURE, azureRates);

        Map<String, Double> gcpRates = new HashMap<>();
        gcpRates.put("compute.e2.micro", 0.0084);
        gcpRates.put("compute.e2.small", 0.0168);
        gcpRates.put("storage.per.gb", 0.020);
        gcpRates.put("cloudsql", 0.0150);
        RATES.put(CloudProvider.GCP, gcpRates);
    }

    public static double calculateMonthlyCost(CloudService service, String config) {
        CloudProvider provider = inferProvider(service);
        String key = provider.name().toLowerCase() + "." + config.toLowerCase();
        return RATES.getOrDefault(provider, new HashMap<>()).getOrDefault(key, 0.0);
    }

    private static CloudProvider inferProvider(CloudService service) {
        String name = service.getServiceName().toLowerCase();
        if (name.contains("aws")) return CloudProvider.AWS;
        if (name.contains("azure")) return CloudProvider.AZURE;
        return CloudProvider.GCP;
    }
}

// ==================== MAIN DEMONSTRATION ====================

public class Solution4_CloudServiceFactory {
    public static void main(String[] args) {
        System.out.println("=== Cloud Service Factory Demo ===\n");

        // Create orchestrator
        CloudOrchestrator orchestrator = new CloudOrchestrator();

        // Register factories
        orchestrator.registerFactory(CloudProvider.AWS, new AWSCloudFactory());
        orchestrator.registerFactory(CloudProvider.AZURE, new AzureCloudFactory());
        orchestrator.registerFactory(CloudProvider.GCP, new GCPCloudFactory());

        // Deploy services across multiple providers
        System.out.println("=== Deploying Multi-Cloud Infrastructure ===\n");

        // AWS Services
        ComputeService awsEc2 = orchestrator.deployCompute(CloudProvider.AWS, "web-server");
        awsEc2.start();

        StorageService awsS3 = orchestrator.deployStorage(CloudProvider.AWS, "assets");
        awsS3.start();

        // Azure Services
        ComputeService azureVm = orchestrator.deployCompute(CloudProvider.AZURE, "app-server");
        azureVm.start();

        // GCP Services
        DatabaseService gcpSql = orchestrator.deployDatabase(CloudProvider.GCP, "main-db");
        gcpSql.start();

        // Print statuses
        System.out.println("\n=== Service Statuses ===");
        for (Map.Entry<String, String> status : orchestrator.getAllServiceStatuses().entrySet()) {
            System.out.println(status.getKey() + ": " + status.getValue());
        }

        // Calculate costs
        System.out.println("\n=== Cost Estimation ===");
        double ec2Cost = CloudCostCalculator.calculateMonthlyCost(awsEc2, "t2.micro");
        double s3Cost = CloudCostCalculator.calculateMonthlyCost(awsS3, "per.gb");
        System.out.printf("AWS EC2 (t2.micro): $%.2f/month%n", ec2Cost * 730);
        System.out.printf("AWS S3 (per GB): $%.2f/month%n", s3Cost * 100);

        // Cleanup
        System.out.println("\n=== Cleaning Up ===");
        orchestrator.shutdown();

        System.out.println("\n✓ Cloud Service Factory implementation complete!");
    }
}

/*
 * KEY LEARNING POINTS:
 * 
 * 1. Factory Method Implementation:
 *    - Abstract factory with createComputeService(), createStorageService(), createDatabaseService()
 *    - Concrete factories for each cloud provider (AWS, Azure, GCP)
 *    - Each factory creates provider-specific implementations
 * 
 * 2. Provider Abstraction:
 *    - Unified interfaces for Compute, Storage, and Database services
 *    - Provider-specific implementations hide complexity
 *    - Clean separation between abstraction and implementation
 * 
 * 3. Multi-Cloud Orchestration:
 *    - CloudOrchestrator manages services across providers
 *    - Single API to deploy, start, stop, and destroy services
 *    - Service tracking and status management
 * 
 * 4. Cost Calculation:
 *    - Static rates for different service configurations
 *    - Monthly cost estimation based on usage
 * 
 * 5. Real-World Considerations:
 *    - Async operations support
 *    - Resource lifecycle management
 *    - Provider-specific configurations
 *    - Health monitoring and failover capabilities
 */
