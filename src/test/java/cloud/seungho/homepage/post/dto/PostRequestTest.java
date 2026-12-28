package cloud.seungho.homepage.post.dto;

import cloud.seungho.homepage.post.entity.PostType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PostRequestTest {

    private static ValidatorFactory validatorFactory;
    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void tearDown() {
        validatorFactory.close();
    }

    @Test
    void validBlogRequestTest() {

        // given
        PostRequest request = new PostRequest(
                PostType.BLOG,
                "Spring Boot 테스트",
                "게시글 요약입니다.",
                "게시글 본문입니다.",
                "Backend",
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                "2026.12.27",
                5,
                Set.of("Java", "Spring Boot")
        );

        // when
        Set<ConstraintViolation<PostRequest>> violations =
                validator.validate(request);

        // then
        assertThat(violations).isEmpty();
    }
}
