package hr.algebra.streamlog.config;

import hr.algebra.streamlog.entity.ContentItem;
import hr.algebra.streamlog.entity.User;
import hr.algebra.streamlog.enums.ContentStatus;
import hr.algebra.streamlog.enums.ContentType;
import hr.algebra.streamlog.enums.Role;
import hr.algebra.streamlog.repository.ContentItemRepository;
import hr.algebra.streamlog.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements ApplicationRunner {

    private final UserRepository userRepository;
    private final ContentItemRepository contentItemRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
        UserRepository userRepository,
        ContentItemRepository contentItemRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.contentItemRepository = contentItemRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.count() > 0) return;

        User admin = new User();
        admin.setUsername("admin");
        admin.setEmail("admin@streamlog.hr");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRole(Role.ADMIN);
        admin = userRepository.save(admin);

        User user = new User();
        user.setUsername("user");
        user.setEmail("user@streamlog.hr");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setRole(Role.USER);
        userRepository.save(user);

        createItem("Attack on Titan", ContentType.ANIME, "Action", 2013, 9.9, ContentStatus.COMPLETED,
            "Humanity lives inside cities surrounded by enormous walls due to the Titans.", admin);

        createItem("Frieren: Beyond Journey's End", ContentType.ANIME, "Fantasy", 2023, 9.4, ContentStatus.WATCHING,
            "An elven mage reflects on the nature of life and time after her adventuring party disbands.", admin);

        createItem("Jujutsu Kaisen", ContentType.ANIME, "Action", 2020, 8.7, ContentStatus.WATCHING,
            "A boy joins a secret organization to fight cursed spirits after swallowing a cursed artifact.", admin);

        createItem("The Last of Us", ContentType.SERIES, "Drama", 2023, 9.0, ContentStatus.COMPLETED,
            "Post-pandemic survival story following a hardened smuggler and a teenage girl.", admin);

        createItem("Elden Ring", ContentType.GAME, "RPG", 2022, 9.6, ContentStatus.COMPLETED,
            "Open-world action RPG set in the Lands Between, created by FromSoftware.", admin);

        createItem("Cyberpunk 2077", ContentType.GAME, "RPG", 2020, 8.5, ContentStatus.ON_HOLD,
            "Open-world action-adventure set in the dystopian Night City.", admin);

        createItem("Chainsaw Man", ContentType.MANGA, "Action", 2018, 9.1, ContentStatus.WATCHING,
            "A young man merges with his chainsaw dog devil to survive in a world of devil hunters.", admin);

        createItem("Oppenheimer", ContentType.MOVIE, "Drama", 2023, 8.9, ContentStatus.COMPLETED,
            "The story of J. Robert Oppenheimer and the development of the atomic bomb.", admin);
    }

    private void createItem(String title, ContentType type, String genre, int year,
                             double rating, ContentStatus status, String synopsis, User creator) {
        ContentItem item = new ContentItem();
        item.setTitle(title);
        item.setContentType(type);
        item.setGenre(genre);
        item.setReleaseYear(year);
        item.setRating(rating);
        item.setStatus(status);
        item.setSynopsis(synopsis);
        item.setCreatedBy(creator);
        contentItemRepository.save(item);
    }
}
