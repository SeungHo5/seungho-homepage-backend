package cloud.seungho.homepage.post.repository;

import cloud.seungho.homepage.post.entity.Difficulty;
import cloud.seungho.homepage.post.entity.Post;
import cloud.seungho.homepage.post.entity.PostStatus;
import cloud.seungho.homepage.post.entity.PostType;
import jakarta.persistence.EntityManager;
import org.springframework.transaction.annotation.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;


@SpringBootTest
@Transactional
class PostRepositoryTest {
    @Autowired
    private PostRepository postRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void saveBlogTest() {
        Post post = Post.createBlog(
                "Spring Boot 테스트",
                "JPA 게시글 저장 테스트",
                "게시글 본문입니다",
                "Backend",
                "2026.12.22",
                5,
                Set.of("Java", "Spring Boot", "JPA")
        );
        // when - 게시글 저장
        Post savedPost = postRepository.save(post);

        entityManager.flush();
        entityManager.clear();

        // then - 저장된 게시글 조회
        Post foundPost = postRepository.findById(savedPost.getId())
                .orElseThrow();

        // 게시글 기본 정보 검증
        assertThat(foundPost.getId()).isEqualTo(savedPost.getId());
        assertThat(foundPost.getPostType()).isEqualTo(PostType.BLOG);
        assertThat(foundPost.getTitle()).isEqualTo("Spring Boot 테스트");
        assertThat(foundPost.getSummary()).isEqualTo("JPA 게시글 저장 테스트");
        assertThat(foundPost.getContent()).isEqualTo("게시글 본문입니다");
        assertThat(foundPost.getCategory()).isEqualTo("Backend");
        assertThat(foundPost.getDisplayDate()).isEqualTo("2026.12.22");
        assertThat(foundPost.getReadTimeMinutes()).isEqualTo(5);

        // 게시글 태그 검증
        assertThat(foundPost.getTags()).containsExactlyInAnyOrder("Java", "Spring Boot", "JPA");

        assertThat(foundPost.getCreatedAt()).isNotNull();
        assertThat(foundPost.getUpdatedAt()).isNotNull();

    }
    @Test
    void saveTroubleshootingTest() {

        // given - 트러블슈팅 테스트 데이터 준비
        Post post = Post.createTroubleshooting(
                "PostgreSQL 연결 오류 해결",
                PostStatus.SOLVED,
                "CONNECTION_REFUSED",
                "데이터베이스 연결 실패",
                "Spring Boot / PostgreSQL / Docker",
                Difficulty.MEDIUM,
                "애플리케이션 실행 시 DB 연결 실패",
                "Docker 컨테이너 상태 및 포트 확인",
                "PostgreSQL 컨테이너 중지",
                "PostgreSQL 컨테이너 실행",
                "2026.12.26",
                Set.of("PostgreSQL", "Docker", "Spring Boot")
        );

        // when - 게시글 저장
        Post savedPost = postRepository.save(post);

        entityManager.flush();
        entityManager.clear();

        // then - 저장된 게시글 조회
        Post foundPost = postRepository.findById(savedPost.getId()).orElseThrow();

        // 게시글 기본 정보 검증
        assertThat(foundPost.getId()).isEqualTo(savedPost.getId());
        assertThat(foundPost.getPostType()).isEqualTo(PostType.TROUBLESHOOTING);
        assertThat(foundPost.getTitle()).isEqualTo("PostgreSQL 연결 오류 해결");

        // 트러블슈팅 상세 정보 검증
        assertThat(foundPost.getStatus()).isEqualTo(PostStatus.SOLVED);
        assertThat(foundPost.getErrorCode()).isEqualTo("CONNECTION_REFUSED");
        assertThat(foundPost.getErrorMsg()).isEqualTo("데이터베이스 연결 실패");
        assertThat(foundPost.getEnvironment()).isEqualTo("Spring Boot / PostgreSQL / Docker");
        assertThat(foundPost.getDifficulty()).isEqualTo(Difficulty.MEDIUM);
        assertThat(foundPost.getProblem()).isEqualTo("애플리케이션 실행 시 DB 연결 실패");
        assertThat(foundPost.getInvestigation()).isEqualTo("Docker 컨테이너 상태 및 포트 확인");
        assertThat(foundPost.getCause()).isEqualTo("PostgreSQL 컨테이너 중지");
        assertThat(foundPost.getSolution()).isEqualTo("PostgreSQL 컨테이너 실행");
        assertThat(foundPost.getDisplayDate()).isEqualTo("2026.12.26");

        // 태그 검증
        assertThat(foundPost.getTags()).containsExactlyInAnyOrder("PostgreSQL", "Docker", "Spring Boot");

        // 블로그 전용 필드 검증
        assertThat(foundPost.getSummary()).isNull();
        assertThat(foundPost.getContent()).isNull();
        assertThat(foundPost.getCategory()).isNull();
        assertThat(foundPost.getReadTimeMinutes()).isNull();

        // 생성 및 수정 시간 검증
        assertThat(foundPost.getCreatedAt()).isNotNull();
        assertThat(foundPost.getUpdatedAt()).isNotNull();
    }

    @Test
    void updateBlogTest() {

        // given - 기존 게시글 생성 및 저장
        Post post = Post.createBlog(
                "Java 기초",
                "Java 기초 문법 정리",
                "기존 게시글 본문",
                "Study",
                "2026.12.25",
                5,
                Set.of("Java", "Study")
        );

        Post savedPost = postRepository.save(post);

        entityManager.flush();
        entityManager.clear();

        // 저장된 게시글 조회
        Post foundPost = postRepository.findById(savedPost.getId()).orElseThrow();

        // when - 게시글 수정
        foundPost.updateBlog(
                "Java 심화",
                "Java 객체지향 심화 정리",
                "수정된 게시글 본문",
                "Backend",
                "2026.12.26",
                10,
                Set.of("Java", "OOP", "Spring")
        );

        // save() 호출 없이 변경 사항 반영
        entityManager.flush();
        entityManager.clear();

        // then - 수정된 게시글 재조회
        Post updatedPost = postRepository.findById(savedPost.getId()).orElseThrow();

        // 게시글 기본 정보 검증
        assertThat(updatedPost.getId()).isEqualTo(savedPost.getId());
        assertThat(updatedPost.getPostType()).isEqualTo(PostType.BLOG);
        assertThat(updatedPost.getTitle()).isEqualTo("Java 심화");
        assertThat(updatedPost.getSummary()).isEqualTo("Java 객체지향 심화 정리");
        assertThat(updatedPost.getContent()).isEqualTo("수정된 게시글 본문");
        assertThat(updatedPost.getCategory()).isEqualTo("Backend");
        assertThat(updatedPost.getDisplayDate()).isEqualTo("2026.12.26");
        assertThat(updatedPost.getReadTimeMinutes()).isEqualTo(10);

        // 변경된 태그 검증
        assertThat(updatedPost.getTags()).containsExactlyInAnyOrder("Java", "OOP", "Spring");

        // 생성 시간 유지 검증
        assertThat(updatedPost.getCreatedAt()).isEqualTo(foundPost.getCreatedAt());

        // 수정 시간 존재 여부 검증
        assertThat(updatedPost.getUpdatedAt()).isNotNull();
    }

    @Test
    void updateTroubleshootingTest() {

        // given - 조사 중인 트러블슈팅 게시글 생성
        Post post = Post.createTroubleshooting(
                "PostgreSQL 연결 오류",
                PostStatus.INVESTIGATING,
                "CONNECTION_REFUSED",
                "데이터베이스 연결 실패",
                "Spring Boot / PostgreSQL / Docker",
                Difficulty.MEDIUM,
                "애플리케이션 실행 시 DB 연결 실패",
                "로그 확인 중",
                null,
                null,
                "2026.12.25",
                Set.of("PostgreSQL", "Error")
        );

        Post savedPost = postRepository.save(post);

        entityManager.flush();
        entityManager.clear();

        // 기존 게시글 조회
        Post foundPost = postRepository.findById(savedPost.getId()).orElseThrow();

        // 수정 전 상태 검증
        assertThat(foundPost.getStatus()).isEqualTo(PostStatus.INVESTIGATING);

        assertThat(foundPost.getCause()).isNull();
        assertThat(foundPost.getSolution()).isNull();

        // when - 트러블슈팅 해결 후 게시글 수정
        foundPost.updateTroubleshooting(
                "PostgreSQL 연결 오류 해결",
                PostStatus.SOLVED,
                "CONNECTION_REFUSED",
                "데이터베이스 연결 실패",
                "Spring Boot / PostgreSQL / Docker",
                Difficulty.LOW,
                "애플리케이션 실행 시 DB 연결 실패",
                "컨테이너 상태 확인 완료",
                "PostgreSQL 컨테이너 중지",
                "컨테이너 재시작",
                "2026.12.26",
                Set.of("PostgreSQL", "Docker")
        );

        entityManager.flush();
        entityManager.clear();

        // then - 수정된 게시글 재조회
        Post updatedPost = postRepository.findById(savedPost.getId()).orElseThrow();

        // 게시글 기본 정보 검증
        assertThat(updatedPost.getId()).isEqualTo(savedPost.getId());
        assertThat(updatedPost.getPostType()).isEqualTo(PostType.TROUBLESHOOTING);
        assertThat(updatedPost.getTitle()).isEqualTo("PostgreSQL 연결 오류 해결");

        // 해결 상태 및 난이도 변경 검증
        assertThat(updatedPost.getStatus()).isEqualTo(PostStatus.SOLVED);
        assertThat(updatedPost.getDifficulty()).isEqualTo(Difficulty.LOW);

        // 트러블슈팅 상세 정보 검증
        assertThat(updatedPost.getErrorCode()).isEqualTo("CONNECTION_REFUSED");
        assertThat(updatedPost.getErrorMsg()).isEqualTo("데이터베이스 연결 실패");
        assertThat(updatedPost.getEnvironment()).isEqualTo("Spring Boot / PostgreSQL / Docker");
        assertThat(updatedPost.getProblem()).isEqualTo("애플리케이션 실행 시 DB 연결 실패");
        assertThat(updatedPost.getInvestigation()).isEqualTo("컨테이너 상태 확인 완료");
        assertThat(updatedPost.getCause()).isEqualTo("PostgreSQL 컨테이너 중지");
        assertThat(updatedPost.getSolution()).isEqualTo("컨테이너 재시작");
        assertThat(updatedPost.getDisplayDate()).isEqualTo("2026.12.26");

        // 변경된 태그 검증
        assertThat(updatedPost.getTags()).containsExactlyInAnyOrder("PostgreSQL", "Docker");

        // 생성 시간 유지 및 수정 시간 존재 여부 검증
        assertThat(updatedPost.getCreatedAt()).isEqualTo(foundPost.getCreatedAt());

        assertThat(updatedPost.getUpdatedAt()).isNotNull();
    }

    @Test
    void updateTagsWithNullTest() {

        // given - 기존 태그가 있는 게시글 준비
        Post post = createAndSaveBlog();

        assertThat(post.getTags()).containsExactlyInAnyOrder("Java", "Spring");

        // when - 태그에 null 전달
        post.updateBlog(
                "Java 공부 수정",
                "Java 테스트 요약",
                "Java 테스트 본문",
                "Backend",
                "2026.12.26",
                5,
                null
        );

        entityManager.flush();
        entityManager.clear();

        // then - 기존 태그 유지 확인
        Post updatedPost = postRepository.findById(post.getId()).orElseThrow();

        assertThat(updatedPost.getTitle()).isEqualTo("Java 공부 수정");
        assertThat(updatedPost.getTags()).containsExactlyInAnyOrder("Java", "Spring");
    }

    @Test
    void updateTagsWithEmptySetTest() {

        // given - 기존 태그가 있는 게시글 준비
        Post post = createAndSaveBlog();

        assertThat(post.getTags()).containsExactlyInAnyOrder("Java", "Spring");

        // when - 빈 태그 컬렉션 전달
        post.updateBlog(
                "Java 공부",
                "Java 테스트 요약",
                "Java 테스트 본문",
                "Backend",
                "2026.12.26",
                5,
                Set.of()
        );

        entityManager.flush();
        entityManager.clear();

        // then - 태그 전체 삭제 확인
        Post updatedPost = postRepository.findById(post.getId()).orElseThrow();

        assertThat(updatedPost.getTags()).isEmpty();
    }

    @Test
    void deletePostTest() {

        // given - 게시글과 태그 생성
        Post post = createAndSaveBlog();
        Long postId = post.getId();

        // 삭제 전 게시글 및 태그 존재 확인
        assertThat(postRepository.existsById(postId)).isTrue();
        assertThat(countTagsByPostId(postId)).isEqualTo(2L);

        // when - 게시글 삭제
        postRepository.deleteById(postId);

        entityManager.flush();
        entityManager.clear();

        // then - 게시글 삭제 검증
        assertThat(postRepository.findById(postId)).isEmpty();

        // 해당 게시글에 연결된 태그 삭제 검증
        assertThat(countTagsByPostId(postId)).isZero();
    }

    // 테스트용 블로그 게시글 생성 및 저장
    private Post createAndSaveBlog() {
        Post post = Post.createBlog(
                "Java 공부",
                "Java 테스트 요약",
                "Java 테스트 본문",
                "Backend",
                "2026.12.26",
                5,
                Set.of("Java", "Spring")
        );

        Post savedPost = postRepository.save(post);

        entityManager.flush();
        entityManager.clear();

        return postRepository.findById(savedPost.getId()).orElseThrow();
    }

    // 게시글에 연결된 태그 개수 조회
    private long countTagsByPostId(Long postId) {
        Number count = (Number) entityManager.createNativeQuery(
                "SELECT COUNT(*) FROM post_tags WHERE post_id = ?1"
        )
                .setParameter(1, postId)
                .getSingleResult();
        return count.longValue();
    }
}
