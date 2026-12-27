package db.cache;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CacheIndex<K, V> extends ConcurrentHashMap<K, V> {
	
    /**
	 * 
	 */
	private static final long serialVersionUID = 1L;
	/*
	 * 
	 */
    private ScheduledExecutorService executorService = Executors.newScheduledThreadPool(10); // thread pool of 10, good for 4 CPUs and small TTL (threads are queued if overflowing the size of 10)
    private int TTL = 2000; // == Time To Live, 2 seconds is good because ElasticSearch refresh every 1 second

    public CacheIndex() {
    	
    }

    public V put(K key, V value) {
        super.put(key, value);
        // Schedule the entry to be evicted after TTL
        executorService.schedule(() -> {
                remove(key);
        }, TTL, TimeUnit.MILLISECONDS); // Time To Live
        //
		return value;
    }
}
