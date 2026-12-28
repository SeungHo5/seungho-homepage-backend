package cloud.seungho.homepage.post.dto;

import cloud.seungho.homepage.post.entity.Difficulty;
import cloud.seungho.homepage.post.entity.Post;
import cloud.seungho.homepage.post.entity.PostStatus;
import cloud.seungho.homepage.post.entity.PostType;

import java.time.Instant;
import java.util.Set;

public record PostResponse(

        // 게시글 식별자
        Long id,

        // 게시글 유형
        PostType postType,

        // 공통 게시글 정보
        String title,
        String summary,
        String content,
        String category,

        // 트러블슈팅 해결 상태
        PostStatus status,

        // 트러블슈팅 상세 정보
        String errorCode,
        String errorMsg,
        String environment,
        Difficulty difficulty,
        String problem,
        String investigation,
        String cause,
        String solution,

        // 게시글 화면 표시 정보
        String displayDate,
        Integer readTimeMinutes,

        // 게시글 생성 및 수정 시간
        Instant createdAt,
        Instant updatedAt,

        // 게시글 태그
        Set<String> tags
) {

    // Post Entity를 응답 DTO로 변환
    public static PostResponse from(Post post) {
        return new PostResponse(
                post.getId(),
                post.getPostType(),
                post.getTitle(),
                post.getSummary(),
                post.getContent(),
                post.getCategory(),
                post.getStatus(),
                post.getErrorCode(),
                post.getErrorMsg(),
                post.getEnvironment(),
                post.getDifficulty(),
                post.getProblem(),
                post.getInvestigation(),
                post.getCause(),
                post.getSolution(),
                post.getDisplayDate(),
                post.getReadTimeMinutes(),
                post.getCreatedAt(),
                post.getUpdatedAt(),
                Set.copyOf(post.getTags())
        );
    }
}
