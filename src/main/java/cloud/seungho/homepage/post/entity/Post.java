package cloud.seungho.homepage.post.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "posts")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {

    // 게시글 고유 식별자
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 게시글 유형
    @Enumerated(EnumType.STRING)
    @Column(name = "post_type", nullable = false, length = 20)
    private PostType postType;

    // 공통 게시글 정보
    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 500)
    private String summary;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(length = 50)
    private String category;

    // 트러블슈팅 해결 상태
    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private PostStatus status;

    // 트러블슈팅 상세 정보
    @Column(name = "error_code", length = 200)
    private String errorCode;

    @Column(name = "error_msg", columnDefinition = "TEXT")
    private String errorMsg;

    @Column(length = 500)
    private String environment;

    @Enumerated(EnumType.STRING)
    @Column(length = 10)
    private Difficulty difficulty;

    @Column(columnDefinition = "TEXT")
    private String problem;

    @Column(columnDefinition = "TEXT")
    private String investigation;

    @Column(columnDefinition = "TEXT")
    private String cause;

    @Column(columnDefinition = "TEXT")
    private String solution;

    // 게시글 화면 표시 정보
    @Column(name = "display_date", length = 10)
    private String displayDate;

    @Column(name = "read_time_minutes")
    private Integer readTimeMinutes;

    // 게시글 생성 및 수정 시간
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    // 게시글 태그
    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "post_tags",
            joinColumns = @JoinColumn(name = "post_id")
    )
    @Column(name = "tag", nullable = false, length = 50)
    private Set<String> tags = new HashSet<>();

    // 기술 블로그 게시글 생성
    public static Post createBlog(
            String title,
            String summary,
            String content,
            String category,
            String displayDate,
            Integer readTimeMinutes,
            Set<String> tags
    ) {
        Post post = new Post();

        post.postType = PostType.BLOG;
        post.title = title;
        post.summary = summary;
        post.content = content;
        post.category = category;
        post.displayDate = displayDate;
        post.readTimeMinutes = readTimeMinutes;

        post.replaceTags(tags);

        return post;
    }

    // 트러블슈팅 게시글 생성
    public static Post createTroubleshooting(
            String title,
            PostStatus status,
            String errorCode,
            String errorMsg,
            String environment,
            Difficulty difficulty,
            String problem,
            String investigation,
            String cause,
            String solution,
            String displayDate,
            Set<String> tags
    ) {
        Post post = new Post();

        post.postType = PostType.TROUBLESHOOTING;
        post.title = title;
        post.status = status;
        post.errorCode = errorCode;
        post.errorMsg = errorMsg;
        post.environment = environment;
        post.difficulty = difficulty;
        post.problem = problem;
        post.investigation = investigation;
        post.cause = cause;
        post.solution = solution;
        post.displayDate = displayDate;

        post.replaceTags(tags);

        return post;
    }

    public void updateBlog(
            String title,
            String summary,
            String content,
            String category,
            String displayDate,
            Integer readTimeMinutes,
            Set<String> tags
    ) {
        if (this.postType != PostType.BLOG) {
            throw new IllegalStateException("블로그 게시글만 수정할 수 있습니다.");
        }

        this.title = title;
        this.summary = summary;
        this.content = content;
        this.category = category;
        this.displayDate = displayDate;
        this.readTimeMinutes = readTimeMinutes;
        this.replaceTags(tags);
    }

    public void updateTroubleshooting(
            String title,
            PostStatus status,
            String errorCode,
            String errorMsg,
            String environment,
            Difficulty difficulty,
            String problem,
            String investigation,
            String cause,
            String solution,
            String displayDate,
            Set<String> tags
    ) {
        if (this.postType != PostType.TROUBLESHOOTING) {
            throw new IllegalStateException("트러블슈팅 게시글만 수정할 수 있습니다.");
        }

        this.title = title;
        this.status = status;
        this.errorCode = errorCode;
        this.errorMsg = errorMsg;
        this.environment = environment;
        this.difficulty = difficulty;
        this.problem = problem;
        this.investigation = investigation;
        this.cause = cause;
        this.solution = solution;
        this.displayDate = displayDate;
        this.replaceTags(tags);
    }

    private void replaceTags(Set<String> tags) {
        if (tags == null) {
            return;
        }

        Set<String> newTags = new HashSet<>(tags);

        this.tags.clear();
        this.tags.addAll(newTags);
    }


}
