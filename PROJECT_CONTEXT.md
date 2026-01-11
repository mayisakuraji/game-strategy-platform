# Project Context
Updated on 01/11/2026 15:12:08

## File: src\main\java\org\terminate\common\JwtUtils.java
```
package org.terminate.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtils {

    private static final String SECRET_KEY = "GameStrategyPlatformSecretKeyDoNotLeak";
    private static final long EXPIRATION_TIME = 86400000L; // 24小时

    public String generateToken(String username, String role) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("role", role);
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(username)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SignatureAlgorithm.HS512, SECRET_KEY)
                .compact();
    }

    public String getUsernameFromToken(String token) {
        return getClaimsFromToken(token).getSubject();
    }

    public boolean validateToken(String token) {
        try {
            getClaimsFromToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private Claims getClaimsFromToken(String token) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY)
                .parseClaimsJws(token)
                .getBody();
    }
}

```

## File: src\main\java\org\terminate\common\Result.java
```
package org.terminate.common;

import lombok.Data;

/**
 * 全局统一响应结果封装
 * 理由：规范前后端交互协议，便于前端统一处理逻辑
 */
@Data
public class Result<T> {
    private Integer code;    // 状态码：200成功，500错误
    private String message;  // 提示信息
    private T data;          // 数据载体

    public static <T> Result<T> success(T data) {
        Result<T> result = new Result<>();
        result.setCode(200);
        result.setMessage("操作成功");
        result.setData(data);
        return result;
    }

    public static <T> Result<T> error(String message) {
        Result<T> result = new Result<>();
        result.setCode(500);
        result.setMessage(message);
        return result;
    }
}
```

## File: src\main\java\org\terminate\common\SecurityUtils.java
```
package org.terminate.common;

import org.springframework.util.DigestUtils;

public class SecurityUtils {
    /**
     * 采用 MD5 加盐加密
     * 对应要求：数据安全存储
     */
    public static String md5(String password) {
        String salt = "game_share_platform"; // 加上自定义盐值提高安全性
        return DigestUtils.md5DigestAsHex((password + salt).getBytes());
    }
}
```

## File: src\main\java\org\terminate\config\DataInitializer.java
```
package org.terminate.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.terminate.entity.Strategy;
import org.terminate.entity.User;
import org.terminate.repository.StrategyRepository;
import org.terminate.repository.UserRepository;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StrategyRepository strategyRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, StrategyRepository strategyRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.strategyRepository = strategyRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // 1. 初始化用户
        if (userRepository.count() == 0) {
            // 创建管理员
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("123456"));
            admin.setNickname("系统管理员");
            admin.setRole("ROLE_ADMIN");
            userRepository.save(admin);

            // 创建普通用户
            User user = new User();
            user.setUsername("player");
            user.setPassword(passwordEncoder.encode("123456"));
            user.setNickname("骨灰级玩家");
            user.setRole("ROLE_USER");
            userRepository.save(user);
            
            System.out.println(">>> 用户初始化成功！(账号: admin/123456, player/123456)");
        }

        // 2. 初始化攻略数据
        if (strategyRepository.count() == 0) {
            User author = userRepository.findByUsername("player").orElse(null);
            if (author != null) {
                // Strategy 1
                Strategy s1 = new Strategy();
                s1.setTitle("《黑神话：悟空》新手入门战斗技巧详解");
                s1.setGameTag("RPG");
                s1.setContent("# 黑神话：悟空 新手指南\n\n## 1. 棍法基础\n熟悉三种棍势...\n\n## 2. 定身术\n定身术是前期核心...");
                s1.setAuthorId(author.getId());
                s1.setStatus(1);
                s1.setViewCount(1205);
                s1.setLikeCount(342);
                s1.setCoverImage("https://image.gcores.com/71f65485-86a0-4221-995b-060410499092.jpg");
                strategyRepository.save(s1);

                // Strategy 2
                Strategy s2 = new Strategy();
                s2.setTitle("《英雄联盟》S14赛季上单上分英雄推荐");
                s2.setGameTag("MOBA");
                s2.setContent("# S14 上单梯队\n\n1. 剑魔：依然强势\n2. 诺手：低分段杀手\n3. 奎桑提：机制怪");
                s2.setAuthorId(author.getId());
                s2.setStatus(1);
                s2.setViewCount(892);
                s2.setLikeCount(156);
                s2.setCoverImage("https://img.redbull.com/images/c_crop,x_345,y_0,h_1080,w_1620/c_fill,w_1260,h_840/q_auto,f_auto/redbullcom/2022/11/14/ctw8c0w1z8w8w8w8w8w8/league-of-legends-s13-preseason-changes");
                strategyRepository.save(s2);

                // Strategy 3
                Strategy s3 = new Strategy();
                s3.setTitle("《Valorant》霓虹町地图点位教学");
                s3.setGameTag("FPS");
                s3.setContent("A点防守站位...");
                s3.setAuthorId(author.getId());
                s3.setStatus(1);
                s3.setViewCount(450);
                s3.setLikeCount(88);
                s3.setCoverImage("https://images.contentstack.io/v3/assets/bltb6530b271fddd0b1/blt7275cf5222722b5e/620bd1265050845eb5b02663/Neon_Screenshot_1920x1080.jpg");
                strategyRepository.save(s3);
            }
        }
    }
}

```

## File: src\main\java\org\terminate\config\JwtAuthenticationFilter.java
```
package org.terminate.config;

import org.terminate.common.JwtUtils;
import org.terminate.service.UserDetailsServiceImpl;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsServiceImpl userDetailsService;

    public JwtAuthenticationFilter(JwtUtils jwtUtils, UserDetailsServiceImpl userDetailsService) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String authHeader = request.getHeader("Authorization");
        String token = null;
        String username = null;

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7);
            try {
                username = jwtUtils.getUsernameFromToken(token);
            } catch (Exception e) {
                // Token invalid
            }
        }

        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            if (jwtUtils.validateToken(token)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        chain.doFilter(request, response);
    }
}

```

## File: src\main\java\org\terminate\config\SecurityConfig.java
```
package org.terminate.config;

import org.terminate.service.UserDetailsServiceImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    private final UserDetailsServiceImpl userDetailsService;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(UserDetailsServiceImpl userDetailsService, JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(userDetailsService).passwordEncoder(passwordEncoder());
    }

    @Override
    @Bean
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeRequests()
            .antMatchers("/api/auth/**").permitAll()
            .antMatchers("/api/strategy/public/**", "/api/strategy/search", "/api/strategy/*/status").permitAll()
            .antMatchers("/api/comment/list/**").permitAll()
            .antMatchers("/api/admin/**").hasRole("ADMIN")
            .anyRequest().authenticated();
            
        // 添加 JWT 过滤器
        http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
    }
}

```

## File: src\main\java\org\terminate\controller\AuthController.java
```
package org.terminate.controller;

import org.terminate.common.JwtUtils;
import org.terminate.common.Result;
import org.terminate.entity.User;
import org.terminate.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    public AuthController(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtils jwtUtils) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtils = jwtUtils;
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return Result.error("用户名已存在");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 默认注册为普通用户
        if (user.getRole() == null) {
            user.setRole("ROLE_USER");
        }
        userRepository.save(user);
        return Result.success("注册成功");
    }

    @PostMapping("/login")
    public Result<?> login(@RequestBody User loginUser) {
        Optional<User> userOptional = userRepository.findByUsername(loginUser.getUsername());
        if (!userOptional.isPresent()) {
            return Result.error("用户不存在");
        }
        User user = userOptional.get();
        if (!passwordEncoder.matches(loginUser.getPassword(), user.getPassword())) {
            return Result.error("密码错误");
        }

        String token = jwtUtils.generateToken(user.getUsername(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("role", user.getRole());
        data.put("username", user.getUsername());
        
        return Result.success(data);
    }
}

```

## File: src\main\java\org\terminate\controller\CategoryController.java
```
package org.terminate.controller;

import org.terminate.common.Result;
import org.terminate.entity.Category;
import org.terminate.repository.CategoryRepository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/category")
@CrossOrigin // 解决跨域，方便 Vue 调用
public class CategoryController {

    private final CategoryRepository categoryRepository;

    public CategoryController(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.success(categoryRepository.findAll());
    }
}
```

## File: src\main\java\org\terminate\controller\CommentController.java
```
package org.terminate.controller;

import org.terminate.common.Result;
import org.terminate.entity.Comment;
import org.terminate.entity.User;
import org.terminate.repository.UserRepository;
import org.terminate.service.CommentService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comment")
public class CommentController {

    private final CommentService commentService;
    private final UserRepository userRepository;

    public CommentController(CommentService commentService, UserRepository userRepository) {
        this.commentService = commentService;
        this.userRepository = userRepository;
    }

    @PostMapping("/add")
    public Result<Comment> add(@RequestBody Comment comment) {
        String username = getCurrentUsername();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        comment.setUserId(user.getId());
        return Result.success(commentService.save(comment));
    }

    @GetMapping("/list/{strategyId}")
    public Result<List<org.terminate.vo.CommentVO>> list(@PathVariable Long strategyId) {
        return Result.success(commentService.findByStrategyId(strategyId));
    }

    private String getCurrentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
}

```

## File: src\main\java\org\terminate\controller\StrategyController.java
```
package org.terminate.controller;

import org.terminate.common.Result;
import org.terminate.entity.Strategy;
import org.terminate.entity.User;
import org.terminate.repository.UserRepository;
import org.terminate.service.StrategyService;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/strategy")
@CrossOrigin
public class StrategyController {

    private final StrategyService strategyService;
    private final UserRepository userRepository;

    public StrategyController(StrategyService strategyService, UserRepository userRepository) {
        this.strategyService = strategyService;
        this.userRepository = userRepository;
    }

    // 发布攻略
    @PostMapping("/publish")
    public Result<Strategy> publish(@RequestBody Strategy strategy) {
        String username = getCurrentUsername();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        return Result.success(strategyService.create(strategy, user.getId()));
    }

    // 公开列表
    @GetMapping("/public/list")
    public Result<List<Strategy>> publicList() {
        return Result.success(strategyService.findAllPublic());
    }

    // 管理员获取指定状态的攻略列表
    @GetMapping("/admin/list")
    public Result<List<Strategy>> adminList(@RequestParam(required = false, defaultValue = "0") Integer status) {
        return Result.success(strategyService.findByStatus(status));
    }

    // 管理员审核
    @PutMapping("/admin/audit/{id}")
    public Result<Strategy> audit(@PathVariable Long id, @RequestParam Integer status) {
        return Result.success(strategyService.audit(id, status));
    }
    
    // 获取当前作者的攻略
    @GetMapping("/my")
    public Result<List<Strategy>> myStrategies() {
        String username = getCurrentUsername();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        return Result.success(strategyService.findByAuthor(user.getId()));
    }

    // 搜索攻略
    @GetMapping("/search")
    public Result<List<Strategy>> search(@RequestParam String keyword) {
        return Result.success(strategyService.search(keyword));
    }

    // 点赞
    @PostMapping("/like/{id}")
    public Result<String> like(@PathVariable Long id) {
        String username = getCurrentUsername();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        strategyService.toggleLike(user.getId(), id);
        return Result.success("操作成功");
    }

    // 收藏
    @PostMapping("/favorite/{id}")
    public Result<String> favorite(@PathVariable Long id) {
        String username = getCurrentUsername();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        strategyService.toggleFavorite(user.getId(), id);
        return Result.success("操作成功");
    }

    // 获取我的收藏
    @GetMapping("/my-favorites")
    public Result<List<Strategy>> myFavorites() {
        String username = getCurrentUsername();
        User user = userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
        return Result.success(strategyService.findMyFavorites(user.getId()));
    }
    
    // 获取详情状态（是否点赞/收藏）
    @GetMapping("/{id}/status")
    public Result<Map<String, Boolean>> getStatus(@PathVariable Long id) {
        String username = getCurrentUsername();
        Map<String, Boolean> statusMap = new HashMap<>();
        try {
             User user = userRepository.findByUsername(username).orElse(null);
             if (user == null) {
                 statusMap.put("liked", false);
                 statusMap.put("favorited", false);
                 return Result.success(statusMap);
             }
             boolean liked = strategyService.isLiked(user.getId(), id);
             boolean favorited = strategyService.isFavorited(user.getId(), id);
             statusMap.put("liked", liked);
             statusMap.put("favorited", favorited);
             return Result.success(statusMap);
        } catch (Exception e) {
             statusMap.put("liked", false);
             statusMap.put("favorited", false);
             return Result.success(statusMap);
        }
    }

    private String getCurrentUsername() {
        Object principal = SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        if (principal instanceof UserDetails) {
            return ((UserDetails) principal).getUsername();
        } else {
            return principal.toString();
        }
    }
}

```

## File: src\main\java\org\terminate\controller\StrategyDetailController.java
```
package org.terminate.controller;

import org.terminate.common.Result;
import org.terminate.entity.Strategy;
import org.terminate.service.StrategyService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/strategy")
@CrossOrigin
public class StrategyDetailController {

    private final StrategyService strategyService;

    public StrategyDetailController(StrategyService strategyService) {
        this.strategyService = strategyService;
    }

    @GetMapping("/{id}")
    public Result<Strategy> getById(@PathVariable Long id) {
        return Result.success(strategyService.findById(id));
    }
}

```

## File: src\main\java\org\terminate\entity\Category.java
```
package org.terminate.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 游戏分类实体类
 * 对应数据库 category 表，用于区分 MOBA、RPG 等不同游戏品类
 */
@Data
@Entity
@Table(name = "category")
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name; // 分类名称，如：MOBA、第一人称射击、角色扮演

    private String icon; // 分类图标 URL（预留给前端显示用）

    private LocalDateTime createTime = LocalDateTime.now(); // 创建时间
}
```

## File: src\main\java\org\terminate\entity\Comment.java
```
package org.terminate.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 策略问答/评论实体
 * 对应要求：支持玩家对攻略发起回复或问答交互
 */
@Data
@Entity
@Table(name = "comment")
public class Comment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long strategyId; // 所属攻略ID

    @Column(nullable = false)
    private String content; // 评论或问答内容

    private Long parentId; // 父评论ID（回复）
    
    private Long userId; // 评论人ID

    private LocalDateTime createTime = LocalDateTime.now();
}
```

## File: src\main\java\org\terminate\entity\Favorite.java
```
package org.terminate.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "favorite", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"userId", "strategyId"})
})
public class Favorite {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long strategyId;

    private LocalDateTime createTime = LocalDateTime.now();
}

```

## File: src\main\java\org\terminate\entity\Strategy.java
```
package org.terminate.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "strategy")
public class Strategy {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title; // 攻略标题

    @Column(nullable = false)
    private String gameTag; // 游戏标签（如MOBA/RPG）

    @Lob
    @Column(columnDefinition = "TEXT")
    private String content; // 攻略正文（Markdown格式）

    private String videoUrl; // 视频攻略地址（支持视频发布）
    private String coverImage; // 封面图片

    /**
     * 状态：0-待审核, 1-已发布, 2-驳回
     * 对应要求：管理员审核攻略内容
     */
    private Integer status = 0; 

    private Long authorId; // 作者ID

    private Integer viewCount = 0; // 浏览量
    private Integer likeCount = 0; // 点赞量
    private LocalDateTime createTime = LocalDateTime.now(); // 创建时间
}
```

## File: src\main\java\org\terminate\entity\StrategyLike.java
```
package org.terminate.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "strategy_like", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"userId", "strategyId"})
})
public class StrategyLike {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long strategyId;

    private LocalDateTime createTime = LocalDateTime.now();
}

```

## File: src\main\java\org\terminate\entity\User.java
```
package org.terminate.entity;

import lombok.Data;
import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 用户实体
 * 对应要求：管理端维护用户权限，普通玩家/作者/管理员角色区分
 */
@Data
@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username; // 账号

    @Column(nullable = false)
    private String password; // 密码（加密存储）

    private String nickname; // 昵称

    private String avatar; // 头像URL

    private String email; // 邮箱

    /**
     * 角色：ROLE_USER(普通玩家), ROLE_AUTHOR(策略作者), ROLE_ADMIN(管理员)
     */
    @Column(nullable = false)
    private String role;

    private LocalDateTime createTime = LocalDateTime.now();
}

```

## File: src\main\java\org\terminate\exception\BusinessException.java
```
package org.terminate.exception;

public class BusinessException extends RuntimeException {
    private Integer code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
    }

    public Integer getCode() {
        return code;
    }
}

```

## File: src\main\java\org\terminate\exception\GlobalExceptionHandler.java
```
package org.terminate.exception;

import org.terminate.common.Result;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    public Result<String> handleBusinessException(BusinessException e) {
        logger.warn("Business Exception: {}", e.getMessage());
        Result<String> result = new Result<>();
        result.setCode(e.getCode());
        result.setMessage(e.getMessage());
        return result;
    }

    @ExceptionHandler(BadCredentialsException.class)
    public Result<String> handleBadCredentialsException(BadCredentialsException e) {
        logger.warn("Authentication Failed: {}", e.getMessage());
        Result<String> result = new Result<>();
        result.setCode(401);
        result.setMessage("用户名或密码错误");
        return result;
    }

    @ExceptionHandler(AccessDeniedException.class)
    public Result<String> handleAccessDeniedException(AccessDeniedException e) {
        logger.warn("Access Denied: {}", e.getMessage());
        Result<String> result = new Result<>();
        result.setCode(403);
        result.setMessage("权限不足，无法访问");
        return result;
    }

    @ExceptionHandler(Exception.class)
    public Result<String> handleException(Exception e) {
        logger.error("System Error", e);
        return Result.error("系统繁忙，请稍后重试");
    }
}

```

## File: src\main\java\org\terminate\repository\CategoryRepository.java
```
package org.terminate.repository;

import org.terminate.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {
    // 自动具备增删改查
}
```

## File: src\main\java\org\terminate\repository\CommentRepository.java
```
package org.terminate.repository;

import org.terminate.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByStrategyIdOrderByCreateTimeDesc(Long strategyId);
}

```

## File: src\main\java\org\terminate\repository\FavoriteRepository.java
```
package org.terminate.repository;

import org.terminate.entity.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    Optional<Favorite> findByUserIdAndStrategyId(Long userId, Long strategyId);
    List<Favorite> findByUserId(Long userId);
    void deleteByUserIdAndStrategyId(Long userId, Long strategyId);
}

```

## File: src\main\java\org\terminate\repository\StrategyLikeRepository.java
```
package org.terminate.repository;

import org.terminate.entity.StrategyLike;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StrategyLikeRepository extends JpaRepository<StrategyLike, Long> {
    Optional<StrategyLike> findByUserIdAndStrategyId(Long userId, Long strategyId);
    void deleteByUserIdAndStrategyId(Long userId, Long strategyId);
}

```

## File: src\main\java\org\terminate\repository\StrategyRepository.java
```
package org.terminate.repository;

import org.terminate.entity.Strategy;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 攻略持久层：负责与数据库 strategy 表交互
 */
@Repository
public interface StrategyRepository extends JpaRepository<Strategy, Long> {
    List<Strategy> findByStatusOrderByCreateTimeDesc(Integer status);
    List<Strategy> findByAuthorId(Long authorId);
    
    // Search functionality
    List<Strategy> findByTitleContainingAndStatus(String title, Integer status);
}

```

## File: src\main\java\org\terminate\repository\UserRepository.java
```
package org.terminate.repository;

import org.terminate.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
}

```

## File: src\main\java\org\terminate\service\CommentService.java
```
package org.terminate.service;

import org.terminate.entity.Comment;
import org.terminate.entity.User;
import org.terminate.repository.CommentRepository;
import org.terminate.repository.UserRepository;
import org.terminate.vo.CommentVO;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final UserRepository userRepository;

    public CommentService(CommentRepository commentRepository, UserRepository userRepository) {
        this.commentRepository = commentRepository;
        this.userRepository = userRepository;
    }

    public Comment save(Comment comment) {
        comment.setCreateTime(java.time.LocalDateTime.now());
        return commentRepository.save(comment);
    }

    public List<CommentVO> findByStrategyId(Long strategyId) {
        List<Comment> comments = commentRepository.findByStrategyIdOrderByCreateTimeDesc(strategyId);
        
        // 1. Convert to VOs
        List<CommentVO> vos = comments.stream().map(c -> {
            User user = userRepository.findById(c.getUserId()).orElse(new User());
            return CommentVO.from(c, user.getUsername(), user.getAvatar());
        }).collect(Collectors.toList());

        // 2. Build Tree
        Map<Long, CommentVO> map = vos.stream().collect(Collectors.toMap(CommentVO::getId, v -> v));
        List<CommentVO> rootComments = new ArrayList<>();

        for (CommentVO vo : vos) {
            if (vo.getParentId() == null) {
                rootComments.add(vo);
            } else {
                CommentVO parent = map.get(vo.getParentId());
                if (parent != null) {
                    parent.getChildren().add(vo);
                } else {
                    // Orphaned comment or parent not loaded, treat as root or ignore
                    rootComments.add(vo); 
                }
            }
        }
        
        return rootComments;
    }
}

```

## File: src\main\java\org\terminate\service\StrategyService.java
```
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
    private final StrategyLikeRepository strategyLikeRepository;
    private final FavoriteRepository favoriteRepository;
    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;

    public StrategyService(StrategyRepository strategyRepository, 
                           StrategyLikeRepository strategyLikeRepository,
                           FavoriteRepository favoriteRepository,
                           StringRedisTemplate redisTemplate,
                           ObjectMapper objectMapper) {
        this.strategyRepository = strategyRepository;
        this.strategyLikeRepository = strategyLikeRepository;
        this.favoriteRepository = favoriteRepository;
        this.redisTemplate = redisTemplate;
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

    public List<Strategy> findByStatus(Integer status) {
        return strategyRepository.findByStatusOrderByCreateTimeDesc(status);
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

```

## File: src\main\java\org\terminate\service\UserDetailsServiceImpl.java
```
package org.terminate.service;

import org.terminate.entity.User;
import org.terminate.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    public UserDetailsServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("用户不存在: " + username));

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                Collections.singleton(() -> user.getRole()) // 简单处理角色
        );
    }
}

```

## File: src\main\java\org\terminate\vo\CommentVO.java
```
package org.terminate.vo;

import lombok.Data;
import org.terminate.entity.Comment;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class CommentVO {
    private Long id;
    private Long strategyId;
    private String content;
    private Long parentId;
    private Long userId;
    private String username;
    private String avatar;
    private LocalDateTime createTime;
    private List<CommentVO> children = new ArrayList<>();

    public static CommentVO from(Comment comment, String username, String avatar) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setStrategyId(comment.getStrategyId());
        vo.setContent(comment.getContent());
        vo.setParentId(comment.getParentId());
        vo.setUserId(comment.getUserId());
        vo.setCreateTime(comment.getCreateTime());
        vo.setUsername(username);
        vo.setAvatar(avatar);
        return vo;
    }
}

```

## File: src\main\java\org\terminate\Main.java
```
package org.terminate;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目启动类
 * 对应要求：基于 Spring Boot 2.7.x 框架实现
 */
@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        // 启动 Spring Boot 应用
        SpringApplication.run(Main.class, args);
        System.out.println("=======================================");
        System.out.println("游戏策略知识共享平台后端 启动成功！");
        System.out.println("=======================================");
    }
}
```

## File: src\main\resources\application.yml
```
server:
  port: 8080 # 项目启动端口

spring:
  datasource:
    # 本地数据库的名字和密码
    url: jdbc:mysql://localhost:3306/game_strategy?serverTimezone=UTC&useUnicode=true&characterEncoding=utf-8
    username: root
    password: 123456
    driver-class-name: com.mysql.cj.jdbc.Driver

  jpa:
    hibernate:
      ddl-auto: update # 自动根据 Java 代码生成/更新数据库表
    show-sql: true # 在控制台打印 SQL 语句

  spring:
    redis:
      host: localhost
      port: 6379
```

## File: pom.xml
```
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 https://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>2.7.12</version>
    </parent>

    <groupId>org.terminate</groupId>
    <artifactId>game-strategy</artifactId>
    <version>0.0.1-SNAPSHOT</version>

    <properties>
        <java.version>1.8</java.version>
    </properties>

    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-web</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-jpa</artifactId>
        </dependency>
        <dependency>
            <groupId>com.mysql</groupId>
            <artifactId>mysql-connector-j</artifactId>
            <scope>runtime</scope>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.projectlombok</groupId>
            <artifactId>lombok</artifactId>
            <optional>true</optional>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-security</artifactId>
        </dependency>
        <dependency>
            <groupId>io.jsonwebtoken</groupId>
            <artifactId>jjwt</artifactId>
            <version>0.9.1</version>
        </dependency>
    </dependencies>
</project>
```

## File: game-ui\.vscode\extensions.json
```
{
  "recommendations": ["Vue.volar"]
}

```

## File: game-ui\src\components\HelloWorld.vue
```
<script setup>
import { ref } from 'vue'

defineProps({
  msg: String,
})

const count = ref(0)
</script>

<template>
  <h1>{{ msg }}</h1>

  <div class="card">
    <button type="button" @click="count++">count is {{ count }}</button>
    <p>
      Edit
      <code>components/HelloWorld.vue</code> to test HMR
    </p>
  </div>

  <p>
    Check out
    <a href="https://vuejs.org/guide/quick-start.html#local" target="_blank"
      >create-vue</a
    >, the official Vue + Vite starter
  </p>
  <p>
    Learn more about IDE Support for Vue in the
    <a
      href="https://vuejs.org/guide/scaling-up/tooling.html#ide-support"
      target="_blank"
      >Vue Docs Scaling up Guide</a
    >.
  </p>
  <p class="read-the-docs">Click on the Vite and Vue logos to learn more</p>
</template>

<style scoped>
.read-the-docs {
  color: #888;
}
</style>

```

## File: game-ui\src\components\StrategyCard.vue
```
<template>
  <el-card class="strategy-card" :body-style="{ padding: '0px' }" shadow="hover">
    <img v-if="strategy.coverImage" :src="strategy.coverImage" class="image" />
    <div v-else class="image-placeholder">
      <el-icon :size="40"><Picture /></el-icon>
    </div>
    <div style="padding: 14px">
      <span class="title">{{ strategy.title }}</span>
      <div class="bottom">
        <el-tag size="small">{{ strategy.gameTag }}</el-tag>
        <span class="time">{{ formatDate(strategy.createTime) }}</span>
      </div>
      <div class="stats">
        <span>👁️ {{ strategy.viewCount || 0 }}</span>
        <span>👍 {{ strategy.likeCount || 0 }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { Picture } from '@element-plus/icons-vue'

defineProps({
  strategy: {
    type: Object,
    required: true
  }
})

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  return date.toLocaleDateString()
}
</script>

<style scoped>
.strategy-card {
  width: 100%;
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s;
}
.strategy-card:hover {
  transform: translateY(-5px);
}
.image {
  width: 100%;
  height: 150px;
  object-fit: cover;
  display: block;
}
.image-placeholder {
  width: 100%;
  height: 150px;
  background-color: #f5f7fa;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #909399;
}
.title {
  font-size: 16px;
  font-weight: bold;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  height: 44px;
}
.bottom {
  margin-top: 13px;
  line-height: 12px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.time {
  font-size: 12px;
  color: #999;
}
.stats {
  margin-top: 10px;
  font-size: 12px;
  color: #666;
  display: flex;
  gap: 10px;
}
</style>

```

## File: game-ui\src\router\index.js
```
import { createRouter, createWebHistory } from 'vue-router'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: () => import('../views/Home.vue')
    },
    {
      path: '/login',
      name: 'login',
      component: () => import('../views/Login.vue')
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('../views/Register.vue')
    },
    { path: '/create', name: 'create', component: () => import('../views/CreateStrategy.vue') },
    { path: '/strategy/:id', name: 'strategy-detail', component: () => import('../views/StrategyDetail.vue') },
    { path: '/profile', name: 'user-profile', component: () => import('../views/UserProfile.vue') },
    { path: '/search', name: 'search', component: () => import('../views/Search.vue') }
  ]
})

export default router

```

## File: game-ui\src\stores\user.js
```
import { ref, computed } from 'vue'
import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('token') || '')
  const user = ref(JSON.parse(localStorage.getItem('user') || '{}'))

  const isLoggedIn = computed(() => !!token.value)

  function login(data) {
    token.value = data.token
    user.value = { username: data.username, role: data.role }
    localStorage.setItem('token', data.token)
    localStorage.setItem('user', JSON.stringify(user.value))
  }

  function logout() {
    token.value = ''
    user.value = {}
    localStorage.removeItem('token')
    localStorage.removeItem('user')
  }

  return { token, user, isLoggedIn, login, logout }
})

```

## File: game-ui\src\utils\request.js
```
import axios from 'axios'
import { useUserStore } from '../stores/user'

const request = axios.create({
  baseURL: '/api', // Vite proxy will handle this
  timeout: 5000
})

// 请求拦截器
request.interceptors.request.use(
  config => {
    const userStore = useUserStore()
    if (userStore.token) {
      config.headers['Authorization'] = `Bearer ${userStore.token}`
    }
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器
request.interceptors.response.use(
  response => {
    const res = response.data
    // 假设后端返回格式 { code: 200, msg: "success", data: ... }
    if (res.code !== 200) {
      // 可以结合 Element Plus ElMessage 提示错误
      console.error(res.msg)
      return Promise.reject(new Error(res.msg || 'Error'))
    }
    return res
  },
  error => {
    return Promise.reject(error)
  }
)

export default request

```

## File: game-ui\src\views\CreateStrategy.vue
```
<template>
  <div class="create-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>发布新攻略</span>
        </div>
      </template>
      
      <el-form :model="form" label-width="100px" ref="formRef" :rules="rules">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入攻略标题" />
        </el-form-item>
        
        <el-form-item label="游戏类型" prop="gameTag">
          <el-select v-model="form.gameTag" placeholder="选择游戏类型">
            <el-option label="MOBA" value="MOBA" />
            <el-option label="RPG" value="RPG" />
            <el-option label="FPS" value="FPS" />
            <el-option label="独立游戏" value="INDIE" />
          </el-select>
        </el-form-item>

        <el-form-item label="封面图片" prop="coverImage">
          <el-input v-model="form.coverImage" placeholder="输入图片URL (暂未对接文件上传)" />
        </el-form-item>
        
        <el-form-item label="攻略内容" prop="content">
          <el-input 
            v-model="form.content" 
            type="textarea" 
            :rows="10" 
            placeholder="支持 Markdown 格式" 
          />
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="onSubmit" :loading="submitting">立即发布</el-button>
          <el-button @click="$router.back()">取消</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  title: '',
  gameTag: '',
  content: '',
  coverImage: ''
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  gameTag: [{ required: true, message: '请选择游戏类型', trigger: 'change' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const onSubmit = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const res = await request.post('/strategy/publish', form)
        if (res.code === 200) {
          ElMessage.success('发布成功，已提交审核')
          router.push('/user') // Go to user center to see status
        }
      } catch (error) {
        console.error(error)
        ElMessage.error(error.message || '发布失败，请稍后重试')
      } finally {
        submitting.value = false
      }
    } else {
        ElMessage.warning('请检查表单是否填写完整')
        return false
    }
  })
}
</script>

<style scoped>
.create-container {
  max-width: 800px;
  margin: 0 auto;
}
</style>

```

## File: game-ui\src\views\Home.vue
```
<template>
  <div class="home-container">
    <!-- Hero Banner with Search -->
    <div class="hero-banner">
      <div class="hero-content">
        <h1>🎮 游戏策略共享平台</h1>
        <p>汇聚全球顶尖玩家智慧，助你成为游戏大神</p>
        
        <div class="search-box">
          <el-input 
            v-model="searchKeyword" 
            placeholder="搜索游戏攻略、技巧..." 
            class="search-input"
            size="large"
            @keyup.enter="handleSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="handleSearch" />
            </template>
          </el-input>
        </div>
      </div>
    </div>

    <!-- Main Content Area -->
    <div class="main-content">
      <el-row :gutter="30">
        <!-- Left: Strategy List -->
        <el-col :span="18">
          <el-tabs v-model="activeTab" class="custom-tabs" @tab-click="handleTabClick">
            <el-tab-pane label="🔥 热门推荐" name="hot">
              <div class="strategy-list" v-loading="loading">
                <el-empty v-if="!loading && strategies.length === 0" description="暂无攻略数据" />
                <StrategyCard v-for="item in strategies" :key="item.id" :strategy="item" @click="goToDetail(item.id)" />
              </div>
            </el-tab-pane>
            <el-tab-pane label="🆕 最新发布" name="new">
              <div class="strategy-list" v-loading="loading">
                 <StrategyCard v-for="item in strategies" :key="item.id" :strategy="item" @click="goToDetail(item.id)" />
              </div>
            </el-tab-pane>
            <el-tab-pane label="⚔️ MOBA" name="MOBA">
               <div class="strategy-list" v-loading="loading">
                 <StrategyCard v-for="item in strategies" :key="item.id" :strategy="item" @click="goToDetail(item.id)" />
               </div>
            </el-tab-pane>
             <el-tab-pane label="🔫 FPS" name="FPS">
               <div class="strategy-list" v-loading="loading">
                 <StrategyCard v-for="item in strategies" :key="item.id" :strategy="item" @click="goToDetail(item.id)" />
               </div>
            </el-tab-pane>
          </el-tabs>
        </el-col>
        
        <!-- Right: Sidebar -->
        <el-col :span="6">
          <el-card class="sidebar-card announcement">
            <template #header>
              <div class="card-header">
                <span>📢 平台公告</span>
              </div>
            </template>
            <div class="announcement-item">🎉 欢迎来到游戏策略共享平台！</div>
            <div class="announcement-item">📝 毕业设计项目演示版上线</div>
            <div class="announcement-item">🔒 只有登录后才能发布攻略哦</div>
          </el-card>

          <el-card class="sidebar-card hot-tags">
            <template #header>
              <div class="card-header">
                <span>🏷️ 热门标签</span>
              </div>
            </template>
            <div class="tags-cloud">
              <el-tag>黑神话：悟空</el-tag>
              <el-tag type="success">英雄联盟</el-tag>
              <el-tag type="warning">Valorant</el-tag>
              <el-tag type="danger">CS:GO</el-tag>
              <el-tag type="info">原神</el-tag>
              <el-tag>绝地求生</el-tag>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import StrategyCard from '../components/StrategyCard.vue'
import { ElMessage } from 'element-plus'
import { Search, ArrowDown } from '@element-plus/icons-vue'

const router = useRouter()
const strategies = ref([])
const loading = ref(true)
const searchKeyword = ref('')
const activeTab = ref('hot')

const fetchStrategies = async () => {
  loading.value = true
  try {
    let url = '/strategy/public/list'
    if (searchKeyword.value) {
      url = `/strategy/search?keyword=${searchKeyword.value}`
    }
    
    const res = await request.get(url)
    if (res.code === 200) {
      strategies.value = res.data
      
      // Client-side filtering for demo purpose if not using search API for tabs
      if (activeTab.value !== 'hot' && activeTab.value !== 'new' && !searchKeyword.value) {
          strategies.value = strategies.value.filter(s => s.gameTag === activeTab.value)
      }
    }
  } catch (error) {
    ElMessage.error('获取攻略列表失败')
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  fetchStrategies()
}

const handleTabClick = () => {
  searchKeyword.value = '' // Clear search when switching tabs
  fetchStrategies()
}

const goToDetail = (id) => {
  router.push(`/strategy/${id}`)
}

onMounted(() => {
  fetchStrategies()
})
</script>

<style scoped>
.home-container {
  min-height: 100vh;
}

.hero-banner {
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  color: white;
  padding: 80px 0;
  text-align: center;
  margin-bottom: 40px;
  border-radius: 0 0 20px 20px;
}

.hero-content h1 {
  font-size: 3em;
  margin-bottom: 10px;
  text-shadow: 0 2px 4px rgba(0,0,0,0.3);
}

.hero-content p {
  font-size: 1.2em;
  opacity: 0.9;
  margin-bottom: 30px;
}

.search-box {
  max-width: 600px;
  margin: 0 auto;
}

.main-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
}

.strategy-list {
  min-height: 300px;
}

.sidebar-card {
  margin-bottom: 20px;
}

.announcement-item {
  padding: 10px 0;
  border-bottom: 1px solid #f0f0f0;
  color: #666;
  font-size: 14px;
}

.tags-cloud .el-tag {
  margin: 5px;
  cursor: pointer;
}
</style>
```

## File: game-ui\src\views\Login.vue
```
<template>
  <div class="login-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>用户登录</span>
        </div>
      </template>
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSubmit">登录</el-button>
          <el-button @click="$router.push('/register')">去注册</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const form = reactive({
  username: '',
  password: ''
})

const onSubmit = async () => {
  try {
    const res = await request.post('/auth/login', form)
    if (res.code === 200) {
      userStore.login(res.data)
      ElMessage.success('登录成功')
      router.push('/')
    }
  } catch (error) {
    ElMessage.error('登录失败: ' + error.message)
  }
}
</script>

<style scoped>
.login-container {
  display: flex;
  justify-content: center;
  margin-top: 100px;
}
.box-card {
  width: 400px;
}
</style>

```

## File: game-ui\src\views\Register.vue
```
<template>
  <div class="register-container">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span>用户注册</span>
        </div>
      </template>
      <el-form :model="form" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="form.username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="form.nickname" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="onSubmit">注册</el-button>
          <el-button @click="$router.push('/login')">返回登录</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script setup>
import { reactive } from 'vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import { ElMessage } from 'element-plus'

const router = useRouter()

const form = reactive({
  username: '',
  password: '',
  nickname: ''
})

const onSubmit = async () => {
  try {
    const res = await request.post('/auth/register', form)
    if (res.code === 200) {
      ElMessage.success('注册成功，请登录')
      router.push('/login')
    }
  } catch (error) {
    ElMessage.error('注册失败: ' + error.message)
  }
}
</script>

<style scoped>
.register-container {
  display: flex;
  justify-content: center;
  margin-top: 100px;
}
.box-card {
  width: 400px;
}
</style>

```

## File: game-ui\src\views\Search.vue
```
<template>
  <div class="search-container">
    <h2>搜索结果: "{{ keyword }}"</h2>
    <div v-loading="loading">
      <div v-if="strategies.length > 0" class="strategy-list">
        <el-card
          v-for="item in strategies"
          :key="item.id"
          class="strategy-card"
          shadow="hover"
          @click="$router.push(`/strategy/${item.id}`)"
        >
          <template #header>
            <div class="card-header">
              <span class="title">{{ item.title }}</span>
              <el-tag size="small">{{ item.gameTag }}</el-tag>
            </div>
          </template>
          <div class="card-content">
            <p class="summary">{{ item.content.substring(0, 100) }}...</p>
            <div class="card-footer">
              <span>By User {{ item.authorId }}</span>
              <span>{{ formatDate(item.createTime) }}</span>
              <span>👁️ {{ item.viewCount }}</span>
              <span>👍 {{ item.likeCount }}</span>
            </div>
          </div>
        </el-card>
      </div>
      <el-empty v-else description="未找到相关攻略" />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import request from '../utils/request'

const route = useRoute()
const keyword = ref('')
const strategies = ref([])
const loading = ref(false)

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString()
}

const fetchSearchResults = async () => {
  keyword.value = route.query.keyword || ''
  if (!keyword.value) return
  
  loading.value = true
  try {
    const res = await request.get('/strategy/search', {
      params: { keyword: keyword.value }
    })
    if (res.code === 200) {
      strategies.value = res.data
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

watch(() => route.query.keyword, () => {
  fetchSearchResults()
})

onMounted(() => {
  fetchSearchResults()
})
</script>

<style scoped>
.search-container {
  padding: 20px;
}
.strategy-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
}
.strategy-card:hover {
  transform: translateY(-2px);
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.title {
  font-weight: bold;
  font-size: 1.1em;
}
.card-footer {
  margin-top: 10px;
  color: #999;
  font-size: 0.9em;
  display: flex;
  gap: 15px;
}
</style>

```

## File: game-ui\src\views\StrategyDetail.vue
```
<template>
  <div class="detail-container" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="18">
        <template v-if="strategy">
          <el-card class="strategy-card">
            <div class="header">
              <h1>{{ strategy.title }}</h1>
              <div class="meta">
                <el-tag>{{ strategy.gameTag }}</el-tag>
                <span class="date">{{ formatDate(strategy.createTime) }}</span>
                <span class="views"><el-icon><View /></el-icon> {{ strategy.viewCount }}</span>
              </div>
            </div>

            <el-divider />

            <div class="content">
              <MdPreview :modelValue="strategy.content" />
            </div>

            <div class="actions">
              <el-button 
                :type="isLiked ? 'primary' : 'default'" 
                circle 
                size="large"
                @click="toggleLike"
              >
                <el-icon><ThumbsUp /></el-icon>
              </el-button>
              <span class="count">{{ strategy.likeCount }}</span>

              <el-button 
                :type="isFavorited ? 'warning' : 'default'" 
                circle 
                size="large"
                @click="toggleFavorite"
                style="margin-left: 20px"
              >
                <el-icon><Star /></el-icon>
              </el-button>
              <span class="count">收藏</span>
            </div>
          </el-card>

          <!-- 评论区 -->
          <el-card class="comments-card">
            <h3>评论与问答</h3>
            <div class="comment-input" v-if="userStore.isLoggedIn">
              <el-input
                v-model="newComment"
                type="textarea"
                placeholder="写下你的看法或提问..."
                :rows="3"
              />
              <el-button type="primary" style="margin-top: 10px" @click="submitComment(null)">发表评论</el-button>
            </div>
            <div v-else class="login-tip">
              <el-button type="text" @click="$router.push('/login')">登录</el-button> 后参与讨论
            </div>

            <div class="comment-list">
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-main">
                  <div class="comment-avatar">
                    <el-avatar :size="40" :src="comment.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" />
                  </div>
                  <div class="comment-body">
                    <div class="comment-user">{{ comment.username || '用户' + comment.userId }}</div>
                    <div class="comment-content">{{ comment.content }}</div>
                    <div class="comment-meta">
                      <span>{{ formatDate(comment.createTime) }}</span>
                      <el-button type="text" size="small" @click="showReplyInput(comment.id)">回复</el-button>
                    </div>
                    
                    <!-- 回复输入框 -->
                    <div v-if="activeReplyId === comment.id" class="reply-input">
                      <el-input v-model="replyContent" placeholder="回复..." size="small">
                        <template #append>
                          <el-button @click="submitComment(comment.id)">发送</el-button>
                        </template>
                      </el-input>
                    </div>
                  </div>
                </div>

                <!-- 子评论 -->
                <div v-if="comment.children && comment.children.length > 0" class="sub-comments">
                  <div v-for="child in comment.children" :key="child.id" class="sub-comment-item">
                     <div class="comment-user">{{ child.username || '用户' + child.userId }}</div>
                     <div class="comment-content">回复 @{{ comment.username }}: {{ child.content }}</div>
                     <div class="comment-time">{{ formatDate(child.createTime) }}</div>
                  </div>
                </div>
              </div>
              <el-empty v-if="comments.length === 0" description="暂无评论，快来抢沙发" />
            </div>
          </el-card>
        </template>
        <el-empty v-else-if="!loading" description="攻略不存在或已被删除" />
      </el-col>
      
      <el-col :span="6">
        <el-card class="author-card" v-if="strategy">
          <template #header>
            <div class="card-header">
              <span>关于作者</span>
            </div>
          </template>
          <div class="author-info">
            <el-avatar :size="64" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <h3>User {{ strategy.authorId }}</h3>
            <p>游戏爱好者，攻略达人</p>
            <el-button type="primary" plain size="small">关注作者</el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import request from '../utils/request'
import { ElMessage } from 'element-plus'
import { View, Pointer, Star } from '@element-plus/icons-vue'
import { MdPreview } from 'md-editor-v3'
import 'md-editor-v3/lib/preview.css'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const strategy = ref(null)
const comments = ref([])
const loading = ref(true)
const newComment = ref('')
const replyContent = ref('')
const activeReplyId = ref(null)
const isLiked = ref(false)
const isFavorited = ref(false)

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleString()
}

const fetchDetail = async () => {
  try {
    const res = await request.get(`/strategy/${route.params.id}`)
    if (res.code === 200) {
      strategy.value = res.data
      fetchStatus()
      fetchComments()
    }
  } catch (error) {
    ElMessage.error('获取攻略详情失败')
  } finally {
    loading.value = false
  }
}

const fetchStatus = async () => {
  if (!userStore.isLoggedIn) return
  try {
    const res = await request.get(`/strategy/${route.params.id}/status`)
    if (res.code === 200) {
      isLiked.value = res.data.liked
      isFavorited.value = res.data.favorited
    }
  } catch (e) {
    console.error(e)
  }
}

const fetchComments = async () => {
  try {
    const res = await request.get(`/comment/list/${route.params.id}`)
    if (res.code === 200) {
      comments.value = res.data
    }
  } catch (error) {
    console.error(error)
  }
}

const toggleLike = async () => {
  if (!userStore.isLoggedIn) return router.push('/login')
  try {
    const res = await request.post(`/strategy/like/${strategy.value.id}`)
    if (res.code === 200) {
      isLiked.value = !isLiked.value
      strategy.value.likeCount += isLiked.value ? 1 : -1
      ElMessage.success(isLiked.value ? '点赞成功' : '取消点赞')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const toggleFavorite = async () => {
  if (!userStore.isLoggedIn) return router.push('/login')
  try {
    const res = await request.post(`/strategy/favorite/${strategy.value.id}`)
    if (res.code === 200) {
      isFavorited.value = !isFavorited.value
      ElMessage.success(isFavorited.value ? '收藏成功' : '取消收藏')
    }
  } catch (e) {
    ElMessage.error('操作失败')
  }
}

const showReplyInput = (commentId) => {
  if (!userStore.isLoggedIn) return router.push('/login')
  if (activeReplyId.value === commentId) {
    activeReplyId.value = null
  } else {
    activeReplyId.value = commentId
    replyContent.value = ''
  }
}

const submitComment = async (parentId) => {
  if (!userStore.isLoggedIn) return router.push('/login')
  
  const content = parentId ? replyContent.value : newComment.value
  if (!content.trim()) return ElMessage.warning('请输入评论内容')

  try {
    const res = await request.post('/comment/add', {
      strategyId: strategy.value.id,
      content: content,
      parentId: parentId
    })
    if (res.code === 200) {
      ElMessage.success('评论成功')
      if (parentId) {
        activeReplyId.value = null
        replyContent.value = ''
      } else {
        newComment.value = ''
      }
      fetchComments()
    }
  } catch (e) {
    ElMessage.error('评论失败')
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.detail-container {
  padding: 20px;
}
.strategy-card {
  min-height: 400px;
}
.header h1 {
  margin-bottom: 10px;
}
.meta {
  color: #999;
  font-size: 0.9em;
  display: flex;
  gap: 15px;
  align-items: center;
}
.content {
  margin: 30px 0;
  line-height: 1.6;
}
.actions {
  display: flex;
  justify-content: center;
  align-items: center;
  margin-top: 40px;
  gap: 10px;
}
.count {
  font-size: 1.2em;
  font-weight: bold;
  color: #666;
}
.comments-card {
  margin-top: 20px;
}
.comment-item {
  border-bottom: 1px solid #f0f0f0;
  padding: 15px 0;
}
.comment-main {
  display: flex;
  gap: 15px;
}
.comment-body {
  flex: 1;
}
.comment-user {
  font-weight: bold;
  margin-bottom: 5px;
}
.comment-meta {
  font-size: 0.85em;
  color: #999;
  margin-top: 5px;
}
.sub-comments {
  margin-left: 55px;
  background: #f9f9f9;
  padding: 10px;
  border-radius: 4px;
  margin-top: 10px;
}
.sub-comment-item {
  margin-bottom: 10px;
  font-size: 0.9em;
}
.author-info {
  text-align: center;
}
.author-info h3 {
  margin: 10px 0 5px;
}
.author-info p {
  color: #999;
  margin-bottom: 15px;
}
</style>

```

## File: game-ui\src\views\UserProfile.vue
```
<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="6">
        <el-card class="profile-card">
          <div class="avatar-area">
            <el-avatar :size="100" src="https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png" />
            <h2>{{ userStore.user.username }}</h2>
            <p>ID: {{ userStore.user.id }}</p>
          </div>
          <el-menu default-active="1" class="profile-menu">
            <el-menu-item index="1" @click="activeTab = 'published'">
              <el-icon><Document /></el-icon>
              <span>我发布的</span>
            </el-menu-item>
            <el-menu-item index="2" @click="activeTab = 'favorites'">
              <el-icon><Star /></el-icon>
              <span>我的收藏</span>
            </el-menu-item>
            <el-menu-item v-if="userStore.user.role === 'ROLE_ADMIN'" index="3" @click="activeTab = 'audit'">
              <el-icon><Check /></el-icon>
              <span>审核队列</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <el-col :span="18">
        <el-card class="content-card">
          <template #header>
            <div class="card-header">
              <span>{{ getTabTitle() }}</span>
            </div>
          </template>

          <div v-loading="loading">
            <div v-if="strategies.length > 0">
              <div v-for="item in strategies" :key="item.id" class="strategy-item">
                <div class="item-main" @click="$router.push(`/strategy/${item.id}`)">
                  <h3>{{ item.title }}</h3>
                  <p class="summary">{{ item.content ? item.content.substring(0, 80) : '' }}...</p>
                  <div class="meta">
                    <el-tag size="small">{{ item.gameTag }}</el-tag>
                    <span>{{ formatDate(item.createTime) }}</span>
                    <span>👁️ {{ item.viewCount }}</span>
                    <span>👍 {{ item.likeCount }}</span>
                    <el-tag v-if="activeTab === 'published' || activeTab === 'audit'" :type="getStatusType(item.status)" size="small" style="margin-left: auto">
                      {{ getStatusText(item.status) }}
                    </el-tag>
                  </div>
                </div>
                <div v-if="activeTab === 'audit'" class="audit-actions">
                  <el-button type="success" size="small" @click="handleAudit(item.id, 1)">通过</el-button>
                  <el-button type="danger" size="small" @click="handleAudit(item.id, 2)">驳回</el-button>
                </div>
              </div>
            </div>
            <el-empty v-else :description="getEmptyText()" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue'
import { useUserStore } from '../stores/user'
import request from '../utils/request'
import { Document, Star, Check } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const userStore = useUserStore()
const activeTab = ref('published')
const strategies = ref([])
const loading = ref(false)

const formatDate = (dateStr) => {
  if (!dateStr) return ''
  return new Date(dateStr).toLocaleDateString()
}

const getStatusText = (status) => {
  const map = { 0: '审核中', 1: '已发布', 2: '违规' }
  return map[status] || '未知'
}

const getStatusType = (status) => {
  const map = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}

const getTabTitle = () => {
  if (activeTab.value === 'published') return '我发布的攻略'
  if (activeTab.value === 'favorites') return '我的收藏'
  if (activeTab.value === 'audit') return '审核队列 (管理员)'
  return ''
}

const getEmptyText = () => {
  if (activeTab.value === 'published') return '暂无发布内容'
  if (activeTab.value === 'favorites') return '暂无收藏内容'
  if (activeTab.value === 'audit') return '暂无待审核内容'
  return '暂无数据'
}

const fetchData = async () => {
  loading.value = true
  try {
    let url = ''
    if (activeTab.value === 'published') {
      url = '/strategy/my'
    } else if (activeTab.value === 'favorites') {
      url = '/strategy/my-favorites'
    } else if (activeTab.value === 'audit') {
      url = '/strategy/admin/list?status=0'
    }
    
    if (url) {
      const res = await request.get(url)
      if (res.code === 200) {
        strategies.value = res.data
      }
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleAudit = async (id, status) => {
  try {
    const res = await request.put(`/strategy/admin/audit/${id}?status=${status}`)
    if (res.code === 200) {
      ElMessage.success('操作成功')
      fetchData() // Refresh list
    } else {
      ElMessage.error(res.message || '操作失败')
    }
  } catch (error) {
    console.error(error)
    ElMessage.error('操作失败')
  }
}

watch(activeTab, () => {
  fetchData()
})

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}
.avatar-area {
  text-align: center;
  padding: 20px 0;
}
.profile-menu {
  border-right: none;
}
.strategy-item {
  padding: 15px;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background 0.2s;
}
.strategy-item:hover {
  background: #f9f9f9;
}
.item-main h3 {
  margin: 0 0 10px;
  font-size: 1.1em;
}
.summary {
  color: #666;
  font-size: 0.9em;
  margin-bottom: 10px;
}
.meta {
  display: flex;
  gap: 15px;
  color: #999;
  font-size: 0.85em;
  align-items: center;
}
</style>

```

## File: game-ui\src\App.vue
```
<template>
  <div class="common-layout">
    <el-container>
      <el-header>
        <div class="header-content">
          <div class="logo" @click="$router.push('/')">
            <h2>🎮 游戏策略共享平台</h2>
          </div>
          
          <div class="search-area">
            <el-input
              v-model="searchKeyword"
              placeholder="搜索攻略..."
              class="search-input"
              @keyup.enter="handleSearch"
            >
              <template #append>
                <el-button @click="handleSearch">
                  <el-icon><Search /></el-icon>
                </el-button>
              </template>
            </el-input>
          </div>

          <div class="user-area">
            <template v-if="userStore.isLoggedIn">
              <el-button type="primary" link @click="$router.push('/create')">✍️ 发布攻略</el-button>
              <el-dropdown>
                <span class="el-dropdown-link">
                  {{ userStore.user.username }}<el-icon class="el-icon--right"><arrow-down /></el-icon>
                </span>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="$router.push('/profile')">个人中心</el-dropdown-item>
                    <el-dropdown-item divided @click="handleLogout">退出登录</el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </template>
            <template v-else>
              <el-button type="primary" @click="$router.push('/login')">登录</el-button>
              <el-button @click="$router.push('/register')">注册</el-button>
            </template>
          </div>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useUserStore } from './stores/user'
import { useRouter } from 'vue-router'
import { Search, ArrowDown } from '@element-plus/icons-vue'

const userStore = useUserStore()
const router = useRouter()
const searchKeyword = ref('')

const handleSearch = () => {
  if (searchKeyword.value.trim()) {
    router.push({
      path: '/search',
      query: { keyword: searchKeyword.value }
    })
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.el-header {
  background-color: #fff;
  border-bottom: 1px solid #dcdfe6;
  display: flex;
  align-items: center;
  position: sticky;
  top: 0;
  z-index: 100;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
}
.header-content {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  max-width: 1200px;
  margin: 0 auto;
}
.logo {
  cursor: pointer;
  display: flex;
  align-items: center;
}
.search-area {
  flex: 1;
  max-width: 400px;
  margin: 0 20px;
}
.el-main {
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  padding-top: 20px;
  min-height: calc(100vh - 60px);
}
.el-dropdown-link {
  cursor: pointer;
  display: flex;
  align-items: center;
  color: var(--el-color-primary);
}
</style>

```

## File: game-ui\src\main.js
```
import { createApp } from 'vue'
import { createPinia } from 'pinia'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'

import App from './App.vue'
import router from './router'
import './style.css'

const app = createApp(App)

app.use(createPinia())
app.use(router)
app.use(ElementPlus)

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component)
}

app.mount('#app')

```

## File: game-ui\src\style.css
```
:root {
  font-family: system-ui, Avenir, Helvetica, Arial, sans-serif;
  line-height: 1.5;
  font-weight: 400;

  color-scheme: light dark;
  color: rgba(255, 255, 255, 0.87);
  background-color: #242424;

  font-synthesis: none;
  text-rendering: optimizeLegibility;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

a {
  font-weight: 500;
  color: #646cff;
  text-decoration: inherit;
}
a:hover {
  color: #535bf2;
}

body {
  margin: 0;
  display: flex;
  place-items: center;
  min-width: 320px;
  min-height: 100vh;
}

h1 {
  font-size: 3.2em;
  line-height: 1.1;
}

button {
  border-radius: 8px;
  border: 1px solid transparent;
  padding: 0.6em 1.2em;
  font-size: 1em;
  font-weight: 500;
  font-family: inherit;
  background-color: #1a1a1a;
  cursor: pointer;
  transition: border-color 0.25s;
}
button:hover {
  border-color: #646cff;
}
button:focus,
button:focus-visible {
  outline: 4px auto -webkit-focus-ring-color;
}

.card {
  padding: 2em;
}

#app {
  max-width: 1280px;
  margin: 0 auto;
  padding: 2rem;
  text-align: center;
}

@media (prefers-color-scheme: light) {
  :root {
    color: #213547;
    background-color: #ffffff;
  }
  a:hover {
    color: #747bff;
  }
  button {
    background-color: #f9f9f9;
  }
}

```

## File: game-ui\index.html
```
<!doctype html>
<html lang="en">
  <head>
    <meta charset="UTF-8" />
    <link rel="icon" type="image/svg+xml" href="/vite.svg" />
    <meta name="viewport" content="width=device-width, initial-scale=1.0" />
    <title>game-ui</title>
  </head>
  <body>
    <div id="app"></div>
    <script type="module" src="/src/main.js"></script>
  </body>
</html>

```

## File: game-ui\jsconfig.json
```
{
  "compilerOptions": {
    "baseUrl": ".",
    "paths": {
      "@/*": ["./src/*"]
    }
  },
  "exclude": ["node_modules", "dist"]
}

```

## File: game-ui\package.json
```
{
  "name": "game-ui",
  "private": true,
  "version": "0.0.0",
  "type": "module",
  "scripts": {
    "dev": "vite",
    "build": "vite build",
    "preview": "vite preview"
  },
  "dependencies": {
    "@element-plus/icons-vue": "^2.3.2",
    "axios": "^1.13.2",
    "echarts": "^6.0.0",
    "element-plus": "^2.13.0",
    "lucide-vue-next": "^0.562.0",
    "md-editor-v3": "^6.3.0",
    "pinia": "^3.0.4",
    "vue": "^3.5.24",
    "vue-router": "^4.6.4"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "^6.0.1",
    "vite": "^7.2.4"
  }
}

```

## File: game-ui\vite.config.js
```
import { fileURLToPath, URL } from 'node:url'
import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    proxy: {
      '/api': {
        target: 'http://localhost:8080', // Spring Boot default port
        changeOrigin: true,
        // rewrite: (path) => path.replace(/^\/api/, '') // keep /api prefix if backend expects it
      }
    }
  }
})

```

