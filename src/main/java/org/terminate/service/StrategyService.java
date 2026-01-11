package org.terminate.service;

import org.terminate.entity.Strategy;
import org.terminate.repository.StrategyRepository;
import org.terminate.repository.StrategyLikeRepository;
import org.terminate.repository.FavoriteRepository;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import java.util.concurrent.TimeUnit;
import java.util.List;

@Service
public class StrategyService {

    private final StrategyRepository strategyRepository;
    private final StringRedisTemplate redisTemplate;
    private final StrategyLikeRepository strategyLikeRepository;
    private final FavoriteRepository favoriteRepository;
    private final ObjectMapper objectMapper;

    public StrategyService(StrategyRepository strategyRepository, 
                           StringRedisTemplate redisTemplate,
                           StrategyLikeRepository strategyLikeRepository,
                           FavoriteRepository favoriteRepository,
                           ObjectMapper objectMapper) {
        this.strategyRepository = strategyRepository;
        this.redisTemplate = redisTemplate;
        this.strategyLikeRepository = strategyLikeRepository;
        this.favoriteRepository = favoriteRepository;
        this.objectMapper = objectMapper;
    }

    public Strategy create(Strategy strategy, Long authorId) {
        // 限流检查：1小时内最多发布5篇
        String rateLimitKey = "rate_limit:publish:" + authorId;
        String countStr = redisTemplate.opsForValue().get(rateLimitKey);
        int count = countStr == null ? 0 : Integer.parseInt(countStr);
        
        if (count >= 5) {
            throw new org.terminate.exception.BusinessException(429, "发布过于频繁，请稍后再试");
        }
        
        redisTemplate.opsForValue().increment(rateLimitKey);
        if (count == 0) {
            redisTemplate.expire(rateLimitKey, 1, java.util.concurrent.TimeUnit.HOURS);
        }

        strategy.setAuthorId(authorId);
        strategy.setStatus(0);
        strategy.setCreateTime(java.time.LocalDateTime.now());
        return strategyRepository.save(strategy);
    }

    public Strategy audit(Long id, Integer status) {
        Strategy strategy = strategyRepository.findById(id).orElseThrow(() -> new RuntimeException("攻略不存在"));
        strategy.setStatus(status);
        Strategy saved = strategyRepository.save(strategy);
        if (status == 1) {
            redisTemplate.opsForZSet().add("hot_strategies", saved.getId().toString(), 0);
            // Clear Cache
            redisTemplate.delete("public_strategies");
        }
        return saved;
    }

    public List<Strategy> findAllPublic() {
        String cacheKey = "public_strategies";
        String cacheValue = redisTemplate.opsForValue().get(cacheKey);
        if (StringUtils.hasText(cacheValue)) {
            try {
                return objectMapper.readValue(cacheValue, new TypeReference<List<Strategy>>() {});
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        
        List<Strategy> strategies = strategyRepository.findByStatusOrderByCreateTimeDesc(1);
        try {
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(strategies), 10, TimeUnit.MINUTES);
        } catch (Exception e) {
            e.printStackTrace();
        }
        return strategies;
    }
    
    public List<Strategy> findByAuthor(Long authorId) {
        return strategyRepository.findByAuthorId(authorId);
    }

    public List<Strategy> findByStatus(Integer status) {
        return strategyRepository.findByStatusOrderByCreateTimeDesc(status);
    }

    public List<Strategy> search(String keyword) {
        return strategyRepository.findByTitleContainingAndStatus(keyword, 1);
    }

    // 新增：根据ID查询
    public Strategy findById(Long id) {
        Strategy strategy = strategyRepository.findById(id).orElseThrow(() -> new RuntimeException("攻略不存在"));
        // 增加浏览量
        strategy.setViewCount(strategy.getViewCount() + 1);
        strategyRepository.save(strategy);
        // 更新Redis热度
        redisTemplate.opsForZSet().incrementScore("hot_strategies", id.toString(), 1);
        return strategy;
    }

    @org.springframework.transaction.annotation.Transactional
    public void toggleLike(Long userId, Long strategyId) {
        java.util.Optional<org.terminate.entity.StrategyLike> like = strategyLikeRepository.findByUserIdAndStrategyId(userId, strategyId);
        Strategy strategy = strategyRepository.findById(strategyId).orElseThrow(() -> new RuntimeException("攻略不存在"));
        
        if (like.isPresent()) {
            strategyLikeRepository.deleteByUserIdAndStrategyId(userId, strategyId);
            strategy.setLikeCount(Math.max(0, strategy.getLikeCount() - 1));
            // 减少热度
            redisTemplate.opsForZSet().incrementScore("hot_strategies", strategyId.toString(), -2);
        } else {
            org.terminate.entity.StrategyLike newLike = new org.terminate.entity.StrategyLike();
            newLike.setUserId(userId);
            newLike.setStrategyId(strategyId);
            strategyLikeRepository.save(newLike);
            strategy.setLikeCount(strategy.getLikeCount() + 1);
            // 增加热度 (点赞权重更高)
            redisTemplate.opsForZSet().incrementScore("hot_strategies", strategyId.toString(), 2);
        }
        strategyRepository.save(strategy);
    }

    @org.springframework.transaction.annotation.Transactional
    public void toggleFavorite(Long userId, Long strategyId) {
        java.util.Optional<org.terminate.entity.Favorite> fav = favoriteRepository.findByUserIdAndStrategyId(userId, strategyId);
        
        if (fav.isPresent()) {
            favoriteRepository.deleteByUserIdAndStrategyId(userId, strategyId);
            redisTemplate.opsForZSet().incrementScore("hot_strategies", strategyId.toString(), -5);
        } else {
            org.terminate.entity.Favorite newFav = new org.terminate.entity.Favorite();
            newFav.setUserId(userId);
            newFav.setStrategyId(strategyId);
            favoriteRepository.save(newFav);
            redisTemplate.opsForZSet().incrementScore("hot_strategies", strategyId.toString(), 5);
        }
    }

    public boolean isLiked(Long userId, Long strategyId) {
        return strategyLikeRepository.findByUserIdAndStrategyId(userId, strategyId).isPresent();
    }

    public boolean isFavorited(Long userId, Long strategyId) {
        return favoriteRepository.findByUserIdAndStrategyId(userId, strategyId).isPresent();
    }

    public List<Strategy> findMyFavorites(Long userId) {
        List<org.terminate.entity.Favorite> favorites = favoriteRepository.findByUserId(userId);
        List<Long> strategyIds = favorites.stream().map(org.terminate.entity.Favorite::getStrategyId).collect(java.util.stream.Collectors.toList());
        return strategyRepository.findAllById(strategyIds);
    }

    public Strategy save(Strategy strategy) {
        return strategyRepository.save(strategy);
    }

    public List<Strategy> findAll() {
        return strategyRepository.findAll();
    }
}
