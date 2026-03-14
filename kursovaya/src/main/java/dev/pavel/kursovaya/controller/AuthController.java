package dev.pavel.kursovaya.controller;

import dev.pavel.kursovaya.entity.Product;
import dev.pavel.kursovaya.entity.User;
import dev.pavel.kursovaya.security.JwtUtil;
import dev.pavel.kursovaya.security.MongoUserDetailsService;
import dev.pavel.kursovaya.service.ProductService;
import dev.pavel.kursovaya.service.UserService;
import dev.pavel.kursovaya.dto.AuthenticationRequestDTO;
import org.bson.types.ObjectId;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private UserService userService;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private MongoUserDetailsService userDetailsService;

    @Autowired
    private ProductService productService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@RequestBody User user) {
        try {
            if (user.getRole() == null || user.getRole().isEmpty()) {
                user.setRole("USER");
            }
            User registeredUser = userService.registerUser(user);
            registeredUser.setPassword(null);
            return new ResponseEntity<>(registeredUser, HttpStatus.CREATED);
        } catch (Exception e) {
            logger.error("Регистрация не удалась для email {}: {}", user.getEmail(), e.getMessage());
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthenticationRequestDTO authenticationRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authenticationRequest.getEmail(), authenticationRequest.getPassword())
            );
        } catch (BadCredentialsException e) {
            logger.warn("Ошибка входа для {}: Неверные учетные данные", authenticationRequest.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Неверный email или пароль");
        } catch (UsernameNotFoundException e) {
            logger.warn("Ошибка входа для {}: Пользователь не найден", authenticationRequest.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Пользователь не найден");
        } catch (Exception e) {
            logger.error("Аутентификация не удалась для {}: {}", authenticationRequest.getEmail(), e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Аутентификация не удалась: " + e.getMessage());
        }

        final UserDetails userDetails = userDetailsService
                .loadUserByUsername(authenticationRequest.getEmail());

        final String jwt = jwtUtil.generateToken(userDetails);

        return ResponseEntity.ok(Map.of("token", jwt));
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() || "anonymousUser".equals(authentication.getPrincipal())) {
            logger.warn("Попытка доступа к /me без аутентификации");
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Пользователь не аутентифицирован");
        }

        Object principal = authentication.getPrincipal();
        Map<String, Object> userMap = null;

        if (principal instanceof User) {
            User currentUser = (User) principal;
            userMap = Map.of(
                    "id", currentUser.getId().toString(),
                    "name", currentUser.getName(),
                    "email", currentUser.getEmail(),
                    "role", currentUser.getRole()
            );
        } else if (principal instanceof UserDetails) {
            UserDetails userDetails = (UserDetails) principal;
            Optional<User> userOpt = userService.findByEmail(userDetails.getUsername());
            if (userOpt.isPresent()) {
                User currentUser = userOpt.get();
                userMap = Map.of(
                        "id", currentUser.getId().toString(),
                        "name", currentUser.getName(),
                        "email", currentUser.getEmail(),
                        "role", currentUser.getRole()
                );
            } else {
                logger.error("Данные пользователя найдены в контексте, но нет соответствующего пользователя в БД для email: {}", userDetails.getUsername());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Данные пользователя найдены, но полные данные пользователя отсутствуют в БД");
            }
        }

        if (userMap != null) {
            return ResponseEntity.ok(userMap);
        } else {
            logger.error("Не удалось получить данные пользователя. Тип principal: {}", principal.getClass().getName());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Не удалось получить данные пользователя");
        }
    }
    private User getAuthenticatedUserAndCheckAccess(ObjectId targetUserId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof User)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не аутентифицирован или неверный тип principal");
        }
        User authenticatedUser = (User) authentication.getPrincipal();

        if (!authenticatedUser.getId().equals(targetUserId) &&
                !authenticatedUser.getAuthorities().stream()
                        .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Доступ к данным пользователя запрещен");
        }

        if (!authenticatedUser.getId().equals(targetUserId)) {
            return userService.findById(targetUserId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Целевой пользователь не найден"));
        }
        return authenticatedUser;
    }

    @GetMapping("/users/{userId}/watchlist")
    public ResponseEntity<?> getWatchlist(@PathVariable ObjectId userId) {
        try {
            User user = getAuthenticatedUserAndCheckAccess(userId);
            List<Product> watchlist = user.getWatchlist() != null ? user.getWatchlist() : new ArrayList<>();
            return ResponseEntity.ok(watchlist);
        } catch (ResponseStatusException e) {
            logger.warn("Не удалось получить список отслеживания для {}: {} ({})", userId, e.getReason(), e.getStatusCode());
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            logger.error("Ошибка при получении списка отслеживания для пользователя {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Ошибка при получении списка отслеживания");
        }
    }

    @PostMapping("/users/{userId}/watchlist")
    public ResponseEntity<?> addToWatchlist(@PathVariable ObjectId userId, @RequestBody Map<String, String> payload) {
        try {
            User user = getAuthenticatedUserAndCheckAccess(userId);
            String productIdString = payload.get("productId");
            if (productIdString == null) {
                logger.warn("Не удалось добавить в список отслеживания для пользователя {}: Отсутствует productId", userId);
                return ResponseEntity.badRequest().body("Отсутствует 'productId' в теле запроса");
            }
            ObjectId productId;
            try {
                productId = new ObjectId(productIdString);
            } catch (IllegalArgumentException e) {
                logger.warn("Не удалось добавить в список отслеживания для пользователя {}: Неверный формат Product ID {}", userId, productIdString);
                return ResponseEntity.badRequest().body("Неверный формат Product ID");
            }


            Product productToAdd = productService.singleProduct(productId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Продукт не найден с ID: " + productId));

            if (user.getWatchlist() == null) {
                user.setWatchlist(new ArrayList<>());
            }

            boolean alreadyExists = user.getWatchlist().stream().anyMatch(p -> p.getId().equals(productId));
            if (!alreadyExists) {
                user.getWatchlist().add(productToAdd);
                userService.saveUser(user);
                logger.info("Пользователь {} добавил продукт {} в список отслеживания", userId, productId);
                return ResponseEntity.ok(Map.of("message", "Продукт добавлен в список отслеживания"));
            } else {
                logger.info("Пользователь {} пытался добавить продукт {} в список отслеживания, но он уже существует", userId, productId);
                return ResponseEntity.ok(Map.of("message", "Продукт уже в списке отслеживания"));
            }

        } catch (ResponseStatusException e) {
            logger.warn("Не удалось добавить в список отслеживания для пользователя {}: {} ({})", userId, e.getReason(), e.getStatusCode());
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            logger.error("Ошибка при добавлении в список отслеживания для пользователя {}", userId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Не удалось добавить продукт в список отслеживания");
        }
    }

    @DeleteMapping("/users/{userId}/watchlist/{productId}") // URL путь - не переводим
    public ResponseEntity<?> removeFromWatchlist(@PathVariable ObjectId userId, @PathVariable ObjectId productId) {
        try {
            User user = getAuthenticatedUserAndCheckAccess(userId);

            if (user.getWatchlist() == null) {
                logger.info("Пользователь {} пытался удалить продукт {} из списка отслеживания, но список пуст", userId, productId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Продукт не найден в списке отслеживания");
            }

            boolean removed = user.getWatchlist().removeIf(product -> product.getId().equals(productId));

            if (removed) {
                userService.saveUser(user);
                logger.info("Пользователь {} удалил продукт {} из списка отслеживания", userId, productId);
                return ResponseEntity.ok(Map.of("message", "Продукт удален из списка отслеживания"));
            } else {
                logger.info("Пользователь {} пытался удалить продукт {} из списка отслеживания, но он не был найден", userId, productId);
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Продукт не найден в списке отслеживания");
            }

        } catch (ResponseStatusException e) {
            logger.warn("Не удалось удалить из списка отслеживания для пользователя {}: {} ({})", userId, e.getReason(), e.getStatusCode());
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            logger.error("Ошибка при удалении из списка отслеживания для пользователя {}, продукт {}", userId, productId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Не удалось удалить продукт из списка отслеживания");
        }
    }
}

