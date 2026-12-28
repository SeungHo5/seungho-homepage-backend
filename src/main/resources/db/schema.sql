-- ==========================================
-- 1. 게시글 테이블
-- ==========================================

CREATE TABLE posts
(
    -- 게시글 고유 식별자 (자동 생성)
    id                BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,

    -- 게시글 유형
    post_type         VARCHAR(20)  NOT NULL
        CHECK (post_type IN ('BLOG', 'TROUBLESHOOTING')),

    -- 공통 게시글 정보
    title             VARCHAR(200) NOT NULL,
    summary           VARCHAR(500),
    content           TEXT,
    category          VARCHAR(50),

    -- 트러블 슈팅 해결 상태
    status            VARCHAR(20)
        CHECK ( status IN ('SOLVED', 'IN_PROGRESS', 'INVESTIGATING')),

    -- 트러블 슈팅 상세 정보
    error_code        VARCHAR(200),
    error_msg         TEXT,
    environment       VARCHAR(500),

    difficulty        VARCHAR(10)
        CHECK ( difficulty IN ('LOW', 'MEDIUM', 'HIGH')),
    problem           TEXT,
    investigation     TEXT,
    cause             TEXT,
    solution          TEXT,

    -- 게시글 화면 표시 정보
    display_date      VARCHAR(10),

    read_time_minutes INTEGER
        CHECK ( read_time_minutes > 0 ),

    -- 게시글 생성 및 수정 시간
    created_at        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at        TIMESTAMPTZ  NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ==========================================
-- 2. 게시글 태그 테이블
-- ==========================================

CREATE TABLE post_tags
(
    -- 게시글 식별자
    post_id BIGINT      NOT NULL,

    -- 태그 이름
    tag     VARCHAR(50) NOT NULL,

    -- 복합 기본키
    PRIMARY KEY (post_id, tag),

    -- 게시글 테이블 참조
    CONSTRAINT fk_post_tags_post
        FOREIGN KEY (post_id)
            REFERENCES posts (id)
            ON DELETE CASCADE
);