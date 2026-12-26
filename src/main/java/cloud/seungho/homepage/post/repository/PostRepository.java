package cloud.seungho.homepage.post.repository;

import cloud.seungho.homepage.post.entity.Post;
import org.springframework.data.jpa.repository.JpaRepository;


public interface PostRepository extends JpaRepository<Post, Long> {


}
