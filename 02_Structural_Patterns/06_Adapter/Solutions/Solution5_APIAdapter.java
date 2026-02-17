/**
 * Solution 5: API Adapter
 */

interface APIClient {
    String get(String endpoint);
    String post(String endpoint, String data);
}

class ThirdPartyAPI {
    public String fetchData(String url) {
        System.out.println("API: Fetching from " + url);
        return "{\"status\":\"ok\"}";
    }
    
    public void pushData(String url, String payload) {
        System.out.println("API: Pushing to " + url);
    }
}

class APIAdapter implements APIClient {
    private ThirdPartyAPI api;
    
    public APIAdapter() { this.api = new ThirdPartyAPI(); }
    
    @Override
    public String get(String endpoint) {
        return api.fetchData(endpoint);
    }
    
    @Override
    public String post(String endpoint, String data) {
        api.pushData(endpoint, data);
        return "Posted";
    }
}

public class Solution5_APIAdapter {
    public static void main(String[] args) {
        APIClient client = new APIAdapter();
        System.out.println(client.get("/users"));
        System.out.println(client.post("/users", "name=John"));
    }
}
