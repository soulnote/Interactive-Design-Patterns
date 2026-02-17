
/**
 * Solution 4: Cache Chain
 */
interface CacheHandler {
    void setNext(CacheHandler c);
    Object get(String key);
}
abstract class CacheChain implements CacheHandler {
    protected CacheHandler next;
    public void setNext(CacheHandler c) { next = c; }
    public Object get(String key) {
        return next != null ? next.get(key) : null;
    }
}
class MemoryCache extends CacheChain {
    public Object get(String key) { System.out.println("Memory cache check"); return super.get(key); }
}
public class Solution4_Cache {
    public static void main(String[] args) { new MemoryCache().get("key"); }
}
