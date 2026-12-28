package cloud.seungho.homepage.post.service;

import cloud.seungho.homepage.post.dto.PostRequest;
import cloud.seungho.homepage.post.dto.PostResponse;
import cloud.seungho.homepage.post.entity.Difficulty;
import cloud.seungho.homepage.post.entity.PostStatus;
import cloud.seungho.homepage.post.entity.PostType;
import cloud.seungho.homepage.post.exception.InvalidPostException;
import cloud.seungho.homepage.post.exception.PostNotFoundException;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Transactional
class PostServiceTest {

    @Autowired
    private PostService postService;

    @Autowired
    private EntityManager entityManager;

    // 블로그 생성, 조회, 수정, 삭제
    @Test
    void blogCrudTest() {

        // 게시글 생성
        PostResponse created = postService.createPost(
                createBlogRequest("Java 공부", Set.of("Java", "JPA"))
        );

        Long id = created.id();

        assertThat(id).isNotNull();
        assertThat(created.postType()).isEqualTo(PostType.BLOG);
        assertThat(created.createdAt()).isNotNull();

        flushAndClear();

        // 게시글 조회
        PostResponse found = postService.getPost(id);

        assertThat(found.title()).isEqualTo("Java 공부");
        assertThat(found.tags()).containsExactlyInAnyOrder("Java", "JPA");

        // 게시글 수정
        PostResponse updated = postService.updatePost(
                id,
                createBlogRequest("Spring 공부", Set.of("Spring", "JPA"))
        );

        assertThat(updated.title()).isEqualTo("Spring 공부");

        flushAndClear();

        PostResponse updatedPost = postService.getPost(id);

        assertThat(updatedPost.title()).isEqualTo("Spring 공부");
        assertThat(updatedPost.tags())
                .containsExactlyInAnyOrder("Spring", "JPA");

        // 게시글 삭제
        postService.deletePost(id);

        flushAndClear();

        assertThatThrownBy(() -> postService.getPost(id))
                .isInstanceOf(PostNotFoundException.class)
                .hasMessage("게시글을 찾을 수 없습니다.");
    }

    // 트러블슈팅 생성 및 수정
    @Test
    void troubleshootingTest() {

        PostResponse created = postService.createPost(
                createTroubleshootingRequest(
                        "08001",
                        PostStatus.INVESTIGATING
                )
        );

        flushAndClear();

        PostResponse found = postService.getPost(created.id());

        assertThat(found.postType()).isEqualTo(PostType.TROUBLESHOOTING);
        assertThat(found.status()).isEqualTo(PostStatus.INVESTIGATING);
        assertThat(found.errorCode()).isEqualTo("08001");

        postService.updatePost(
                created.id(),
                createTroubleshootingRequest("08001", PostStatus.SOLVED)
        );

        flushAndClear();

        PostResponse updated = postService.getPost(created.id());

        assertThat(updated.status()).isEqualTo(PostStatus.SOLVED);
        assertThat(updated.tags())
                .containsExactlyInAnyOrder("Docker", "PostgreSQL");
    }

    // 전체 및 유형별 게시글 목록 조회
    @Test
    void getPostsTest() {

        PostResponse blog = postService.createPost(
                createBlogRequest("블로그 테스트", Set.of("Java"))
        );

        PostResponse troubleshooting = postService.createPost(
                createTroubleshootingRequest("08001", PostStatus.SOLVED)
        );

        flushAndClear();

        List<PostResponse> allPosts = postService.getPosts(null);
        List<PostResponse> blogs = postService.getPosts(PostType.BLOG);
        List<PostResponse> troubleshootingPosts =
                postService.getPosts(PostType.TROUBLESHOOTING);

        // 최신순 정렬 확인
        assertThat(allPosts)
                .extracting(PostResponse::id)
                .containsSubsequence(troubleshooting.id(), blog.id());

        // 블로그 유형 확인
        assertThat(blogs)
                .extracting(PostResponse::id)
                .contains(blog.id())
                .doesNotContain(troubleshooting.id());

        assertThat(blogs)
                .allMatch(post -> post.postType() == PostType.BLOG);

        // 트러블슈팅 유형 확인
        assertThat(troubleshootingPosts)
                .extracting(PostResponse::id)
                .contains(troubleshooting.id())
                .doesNotContain(blog.id());

        assertThat(troubleshootingPosts)
                .allMatch(post ->
                        post.postType() == PostType.TROUBLESHOOTING);
    }

    // 게시글 유형 변경 방지
    @Test
    void updatePostTypeFailTest() {

        PostResponse blog = postService.createPost(
                createBlogRequest("블로그 테스트", Set.of("Java"))
        );

        assertThatThrownBy(() -> postService.updatePost(
                blog.id(),
                createTroubleshootingRequest("08001", PostStatus.SOLVED)
        ))
                .isInstanceOf(InvalidPostException.class)
                .hasMessage("게시글 유형은 변경할 수 없습니다.");
    }

    // 트러블슈팅 오류 코드 필수 검증
    @Test
    void createTroubleshootingWithoutErrorCodeTest() {

        PostRequest request =
                createTroubleshootingRequest("   ", PostStatus.SOLVED);

        assertThatThrownBy(() -> postService.createPost(request))
                .isInstanceOf(InvalidPostException.class)
                .hasMessage("트러블슈팅 오류 코드는 필수입니다.");
    }

    // 블로그 테스트 요청 생성
    private PostRequest createBlogRequest(String title, Set<String> tags) {
        return new PostRequest(
                PostType.BLOG,
                title,
                "게시글 요약",
                "게시글 본문",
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
                tags
        );
    }

    // 트러블슈팅 테스트 요청 생성
    private PostRequest createTroubleshootingRequest(
            String errorCode,
            PostStatus status
    ) {
        return new PostRequest(
                PostType.TROUBLESHOOTING,
                "PostgreSQL 연결 오류",
                null,
                null,
                null,
                status,
                errorCode,
                "Connection refused",
                "Docker",
                Difficulty.MEDIUM,
                "데이터베이스 연결 실패",
                "컨테이너 상태 확인",
                "컨테이너 중지",
                "컨테이너 재시작",
                "2026.12",
                null,
                Set.of("Docker", "PostgreSQL")
        );
    }

    // DB 동기화 및 영속성 컨텍스트 초기화
    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }
}