package dev.pavel.kursovaya.service;

import dev.pavel.kursovaya.entity.User;
import dev.pavel.kursovaya.dto.ReviewDTO;
import dev.pavel.kursovaya.entity.Product;
import dev.pavel.kursovaya.entity.Review;
import dev.pavel.kursovaya.repository.ProductRepository;
import dev.pavel.kursovaya.repository.ReviewRepository;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.Date;
import java.util.List;
import java.util.OptionalDouble;

@Service
public class ReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private MongoTemplate mongoTemplate;

    @Autowired
    private ProductRepository productRepository;

    @Transactional
    public Review createReview(ReviewDTO reviewDto) {
        ObjectId productId = new ObjectId(reviewDto.getProductId());

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || !(authentication.getPrincipal() instanceof User)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Пользователь не аутентифицирован или данные пользователя недоступны");
        }
        User currentUser = (User) authentication.getPrincipal();

        Review review = new Review();
        review.setProductId(productId);
        review.setComment(reviewDto.getComment());
        review.setRating(reviewDto.getRating());
        review.setCreatedAt(new Date());
        review.setUserId(currentUser.getId());
        review.setUserName(currentUser.getName());

        Review savedReview = reviewRepository.insert(review);

        Update update = new Update()
                .push("reviewIds").value(savedReview);

        List<Review> reviews = reviewRepository.findByProductId(productId);
        OptionalDouble averageOpt = reviews.stream()
                .filter(r -> r.getRating() != null)
                .mapToInt(Review::getRating)
                .average();

        if (averageOpt.isPresent()) {
            double newAverageRating = averageOpt.getAsDouble();
            update.set("averageRating", newAverageRating);
        } else {
            update.unset("averageRating");
        }

        mongoTemplate.updateFirst(
                Query.query(Criteria.where("id").is(productId)),
                update,
                Product.class
        );

        return savedReview;
    }

    public List<Review> getReviewsByProductId(ObjectId productId) {
        return reviewRepository.findByProductId(productId);
    }
}