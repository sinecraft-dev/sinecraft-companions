import java.util.*;

// World Memory：分级存储
// 所有实体可读；只有采集机制可写入、失效清理机制可淘汰
public class WorldMemory {
    // 位置节点：时间戳 + 位置 + 经过这里的实体
    public record PathNode(
        long tick, int x, int y, int z,
        UUID entityId, String entityType
    ) {}

    // 全局时间上限：可配置；超过就清理，不看实体路径长短
    long maxTimestampTicks;

    // 第一层：位置 → 时间戳队列
    // 队列元素是时间戳-实体ID
    Map<Point, Queue<Timestamp>> positionIndex;

    // 第二层：时间戳 → 同一时刻经过各位置的实体节点列表
    // 只有时间戳到期，或被实体路径引用时，才写入
    Map<Long, List<PathNode>> postickentities;

    // 第三层：实体路径索引
    // 只限制每个实体的位置节点数量，不限制时间
    Map<UUID, Deque<PathNode>> entityPaths;

    // 时间戳队列元素
    public record Timestamp(long tick, UUID entityId) {}

    // 正常玩法：Goal 只能嗅探范围，不能直接按 entityId 拿完整路径
    public List<PathNode> sniffRange(int chunkX, int chunkZ) {
        return List.of();
    }

    // 嗅觉能力：把范围内节点按 entityId 聚合，分离各实体路径
    public Map<UUID, List<PathNode>> aggregateByEntity(List<PathNode> sniffedNodes) {
        Map<UUID, List<PathNode>> result = new HashMap<>();
        for (PathNode node : sniffedNodes) {
            result.computeIfAbsent(node.entityId(), id -> new ArrayList<>()).add(node);
        }
        return result;
    }

    // 底层内部能力：只向 World Memory 内部开放，不向 Goal 或玩法模组开放
    public Deque<PathNode> getFullPathInternal(UUID entityId) {
        return entityPaths.get(entityId);
    }

    // 失效清理：超过全局配置时间上限的记录全部删除
    public void expire(long nowTick) {
    }
}
