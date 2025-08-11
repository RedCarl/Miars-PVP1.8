package cn.mcarl.miars.megawalls.game.manager;

import cn.mcarl.miars.core.MiarsCore;
import cn.mcarl.miars.megawalls.game.entitiy.GamePlayer;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 游戏玩家管理器
 */
public class GamePlayerManager {
    private static final GamePlayerManager instance = new GamePlayerManager();
    
    public static GamePlayerManager getInstance() {
        return instance;
    }

    // 使用ConcurrentHashMap解决并发问题
    private final Map<UUID, GamePlayer> playerMap = new ConcurrentHashMap<>();
    private BukkitRunnable cleanupTask;
    
    /**
     * 启动定期清理任务，每5分钟清理一次离线玩家数据
     */
    public void startCleanupTask() {
        if (cleanupTask != null) {
            cleanupTask.cancel();
        }
        cleanupTask = new BukkitRunnable() {
            @Override
            public void run() {
                cleanupOfflinePlayers();
            }
        };
        // 每5分钟(6000 ticks)执行一次清理
        cleanupTask.runTaskTimer(MiarsCore.getInstance(), 6000, 6000);
    }
    
    /**
     * 停止清理任务
     */
    public void stopCleanupTask() {
        if (cleanupTask != null) {
            cleanupTask.cancel();
            cleanupTask = null;
        }
    }


    /**
     * 获取游戏玩家信息
     * @param player 玩家对象
     * @return 游戏玩家对象，如果玩家不在线返回null
     */
    public GamePlayer getGamePlayer(Player player) {
        if (player == null) {
            return null;
        }
        
        UUID playerId = player.getUniqueId();
        GamePlayer gamePlayer = playerMap.get(playerId);
        
        if (gamePlayer != null) {
            return gamePlayer;
        }

        // 查询玩家是否在线
        if (!player.isOnline()) {
            return null;
        }

        // 创建新的游戏玩家对象
        gamePlayer = new GamePlayer(playerId);
        playerMap.put(playerId, gamePlayer);
        
        return gamePlayer;
    }

    /**
     * 清除指定玩家
     * @param player 要清除的玩家
     */
    public void removeGamePlayer(Player player) {
        if (player != null) {
            playerMap.remove(player.getUniqueId());
        }
    }
    
    /**
     * 根据UUID清除玩家
     * @param playerId 玩家UUID
     */
    public void removeGamePlayer(UUID playerId) {
        if (playerId != null) {
            playerMap.remove(playerId);
        }
    }
    
    /**
     * 清理所有离线玩家数据，防止内存泄漏
     */
    public void cleanupOfflinePlayers() {
        playerMap.entrySet().removeIf(entry -> {
            Player player = Bukkit.getPlayer(entry.getKey());
            return player == null || !player.isOnline();
        });
    }
    
    /**
     * 清理所有玩家数据，游戏结束时调用
     */
    public void clearAllPlayers() {
        stopCleanupTask();
        playerMap.clear();
    }
    
    /**
     * 获取当前在线玩家数量
     * @return 在线玩家数量
     */
    public int getOnlinePlayerCount() {
        return (int) playerMap.values().stream()
                .filter(gamePlayer -> {
                    Player player = Bukkit.getPlayer(gamePlayer.getUuid());
                    return player != null && player.isOnline();
                })
                .count();
    }
    
    /**
     * 获取所有游戏玩家
     * @return 游戏玩家集合的副本
     */
    public Collection<GamePlayer> getAllGamePlayers() {
        return new ArrayList<>(playerMap.values());
    }
}
