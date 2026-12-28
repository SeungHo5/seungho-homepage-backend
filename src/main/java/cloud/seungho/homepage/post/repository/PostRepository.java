package cloud.seungho.homepage.post.repository;

import cloud.seungho.homepage.post.entity.Post;
import cloud.seungho.homepage.post.entity.PostType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;


public interface PostRepository extends JpaRepository<Post, Long> {

    // 전체 게시글 최신순 조회
    @EntityGraph(attributePaths = "tags")
    List<Post> findAllByOrderByCreatedAtDescIdDesc();

    // 게시글 유형별 최신순 조회
    @EntityGraph(attributePaths = "tags")
    List<Post> findAllByPostTypeOrderByCreatedAtDescIdDesc(PostType postType);
}
