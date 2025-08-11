package uploadVideos.mediahub.uploadVideos.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.connection.RedisConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Service
public class ChunkTrackerService {

	@Autowired
    private  StringRedisTemplate redisTemplate;
    private static final long UPLOAD_EXPIRATION_HOURS = 24; // Auto-cleanup for abandoned uploads

    private String chunkKey(String uploadId) {
        return "upload:chunks:" + uploadId;
    }

    /**
     * Marks a chunk as received by setting a bit at the given index to 1.
     * Also sets an expiration on the key to handle abandoned uploads.
     */
    public void markChunkReceived(String uploadId, int index) {
        String key = chunkKey(uploadId);
        // REVISED: Using opsForValue() is cleaner than a raw RedisCallback.
        redisTemplate.opsForValue().setBit(key, index, true);
        // REVISED: Set an expiration to automatically clean up stale data.
        redisTemplate.expire(key, UPLOAD_EXPIRATION_HOURS, TimeUnit.HOURS);
    }

    /**
     * Checks if a specific chunk has been received.
     */
    public boolean isChunkReceived(String uploadId, int index) {
        // REVISED: Cleaner API usage and handles the null case gracefully.
        Boolean isSet = redisTemplate.opsForValue().getBit(chunkKey(uploadId), index);
        return Boolean.TRUE.equals(isSet);
    }

    /**
     * Counts the total number of received chunks using the fast BITCOUNT command.
     * NOTE: RedisCallback is necessary here as StringRedisTemplate doesn't directly expose bitCount.
     */
    public long countReceivedChunks(String uploadId) {
        byte[] rawKey = chunkKey(uploadId).getBytes();
        // The raw callback is appropriate here because bitCount is a byte-level command.
        return redisTemplate.execute(
            (RedisConnection conn) -> conn.bitCount(rawKey), 
            true // Use existing connection
        );
    }

    /**
     * Efficiently finds all missing chunk indices by fetching the entire bitmap at once.
     */
    public List<Integer> getMissingChunks(String uploadId, int totalChunks) {
        // REVISED: This is the most critical optimization.
        // Instead of N network calls, we make one call to get the whole bitmap.
        byte[] bitmap = Objects.requireNonNull(redisTemplate.getConnectionFactory())
                               .getConnection()
                               .get(chunkKey(uploadId).getBytes());

        List<Integer> missing = new ArrayList<>();
        if (bitmap == null) {
            // If the key doesn't exist, all chunks are missing.
            for (int i = 0; i < totalChunks; i++) {
                missing.add(i);
            }
            return missing;
        }

        // Check each bit in the returned byte array locally.
        for (int i = 0; i < totalChunks; i++) {
            int byteIndex = i / 8;
            int bitIndex = i % 8;
            if (byteIndex < bitmap.length) {
                // Check if the bit is 0 (not set)
                if ((bitmap[byteIndex] & (1 << bitIndex)) == 0) {
                    missing.add(i);
                }
            } else {
                // If we are past the end of the bitmap, all subsequent chunks are missing.
                missing.add(i);
            }
        }
        return missing;
    }

    /**
     * Deletes the tracking key from Redis, typically after a successful file assembly.
     */
    public void clearChunks(String uploadId) {
        redisTemplate.delete(chunkKey(uploadId));
    }
}