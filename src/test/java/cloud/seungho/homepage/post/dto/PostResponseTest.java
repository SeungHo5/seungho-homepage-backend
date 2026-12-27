package cloud.seungho.homepage.post.dto;

import cloud.seungho.homepage.post.entity.Difficulty;
import cloud.seungho.homepage.post.entity.Post;
import cloud.seungho.homepage.post.entity.PostStatus;
import cloud.seungho.homepage.post.entity.PostType;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PostResponseTest {

    @Test
    void fromBlogTest() {

        // given
        Post post = Post.createBlog(
                "Spring Boot 테스트",
                "게시글 요약입니다.",
                "게시글 본문입니다.",
                "Backend",
                "2026.12.27",
                5,
                Set.of("Java", "Spring Boot", "JPA")
        );

        // when
        PostResponse response = PostResponse.from(post);

        // then
        assertThat(response.postType()).isEqualTo(PostType.BLOG);
        assertThat(response.title()).isEqualTo("Spring Boot 테스트");
        assertThat(response.summary()).isEqualTo("게시글 요약입니다.");
        assertThat(response.content()).isEqualTo("게시글 본문입니다.");
        assertThat(response.category()).isEqualTo("Backend");
        assertThat(response.displayDate()).isEqualTo("2026.12.27");
        assertThat(response.readTimeMinutes()).isEqualTo(5);
        assertThat(response.tags()).containsExactlyInAnyOrder(
                "Java", "Spring Boot", "JPA");
    }

    @Test
    void fromTroubleshootingTest() {

        // given
        Post post = Post.createTroubleshooting(
                "PostgreSQL 연결 오류",
                PostStatus.SOLVED,
                "08001",
                "Connection refused",
                "Spring Boot, Docker, PostgreSQL",
                Difficulty.MEDIUM,
                "데이터베이스 연결 실패",
                "Docker 컨테이너 상태 확인",
                "PostgreSQL 컨테이너 중지",
                "컨테이너 재시작",
                "2026.12",
                Set.of("Docker", "PostgreSQL")
        );

        // when
        PostResponse response = PostResponse.from(post);

        // then
        assertThat(response.postType()).isEqualTo(PostType.TROUBLESHOOTING);
        assertThat(response.title()).isEqualTo("PostgreSQL 연결 오류");
        assertThat(response.status()).isEqualTo(PostStatus.SOLVED);
        assertThat(response.errorCode()).isEqualTo("08001");
        assertThat(response.errorMsg()).isEqualTo("Connection refused");
        assertThat(response.environment()).isEqualTo("Spring Boot, Docker, PostgreSQL");
        assertThat(response.difficulty()).isEqualTo(Difficulty.MEDIUM);
        assertThat(response.problem()).isEqualTo("데이터베이스 연결 실패");
        assertThat(response.investigation()).isEqualTo("Docker 컨테이너 상태 확인");
        assertThat(response.cause()).isEqualTo("PostgreSQL 컨테이너 중지");
        assertThat(response.solution()).isEqualTo("컨테이너 재시작");
        assertThat(response.displayDate()).isEqualTo("2026.12");
        assertThat(response.tags()).containsExactlyInAnyOrder("Docker", "PostgreSQL");

        // 블로그 전용 필드 검증
        assertThat(response.summary()).isNull();
        assertThat(response.content()).isNull();
        assertThat(response.category()).isNull();
        assertThat(response.readTimeMinutes()).isNull();
    }

    @Test
    void defensiveCopyTagTest() {

        // given
        Post post = Post.createBlog(
                "태그 테스트",
                "방어적 복사 테스트",
                "게시글 본문입니다.",
                "Backend",
                "2026.12.27",
                5,
                Set.of("Java", "Spring")
        );

        PostResponse response = PostResponse.from(post);

        // when
        post.updateBlog(
                "태그 테스트",
                "방어적 복사 테스트",
                "게시글 본문입니다.",
                "Backend",
                "2026.12.27",
                5,
                Set.of("Docker", "PostgreSQL")
        );

        // then
        assertThat(post.getTags()).containsExactlyInAnyOrder("Docker", "PostgreSQL");

        assertThat(response.tags()).containsExactlyInAnyOrder("Java", "Spring");

        assertThatThrownBy(() -> response.tags().add("JPA"))
                .isInstanceOf(UnsupportedOperationException.class);

    }
}
