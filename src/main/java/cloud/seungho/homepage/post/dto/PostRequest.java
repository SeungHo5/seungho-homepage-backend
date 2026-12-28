package cloud.seungho.homepage.post.dto;

import cloud.seungho.homepage.post.entity.Difficulty;
import cloud.seungho.homepage.post.entity.PostStatus;
import cloud.seungho.homepage.post.entity.PostType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.util.Set;

public record PostRequest(

        // 게시글 유형
        @NotNull(message = "게시글 유형은 필수입니다.")
        PostType postType,

        // 공통 게시글 정보
        @NotBlank(message = "게시글 제목은 필수입니다.")
        @Size(max = 200, message = "제목은 200자 이하여야 합니다.")
        String title,

        @Size(max = 500, message = "요약은 500자 이하여야 합니다.")
        String summary,

        String content,

        @Size(max = 50, message = "카테고리는 50자 이하여야 합니다.")
        String category,

        // 트러블슈팅 해결 상태
        PostStatus status,

        // 트러블 슈팅 상세 정보
        @Size(max = 200, message = "오류 코드는 200자 이하여야 합니다.")
        String errorCode,

        String errorMsg,

        @Size(max = 500, message = "환경 정보는 500자 이하여야 합니다.")
        String environment,

        Difficulty difficulty,

        String problem,

        String investigation,

        String cause,

        String solution,

        // 게시글 화면 표시 정보
        @Size(max = 10, message = "표시 날짜는 10자 이하여야 합니다.")
        String displayDate,

        @Positive(message = "예상 읽기 시간은 1분 이상이어야 합니다.")
        Integer readTimeMinutes,

        // 게시글 태그
        Set<
                        @NotBlank(message = "태그는 공백일 수 없습니다.")
                        @Size(max = 50, message = "태그는 50자 이하여야 합니다.")
                        String
        > tags
) {
}
