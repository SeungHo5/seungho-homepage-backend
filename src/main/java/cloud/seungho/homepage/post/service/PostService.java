package cloud.seungho.homepage.post.service;

import cloud.seungho.homepage.post.dto.PostRequest;
import cloud.seungho.homepage.post.dto.PostResponse;
import cloud.seungho.homepage.post.entity.Post;
import cloud.seungho.homepage.post.entity.PostType;
import cloud.seungho.homepage.post.exception.InvalidPostException;
import cloud.seungho.homepage.post.exception.PostNotFoundException;
import cloud.seungho.homepage.post.repository.PostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Transactional
    public PostResponse createPost(PostRequest request) {

        if (request.postType() == null) {
            throw new InvalidPostException("게시글 유형은 필수입니다.");
        }

        Post post = switch (request.postType()) {

            case BLOG -> Post.createBlog(
                    request.title(),
                    request.summary(),
                    request.content(),
                    request.category(),
                    request.displayDate(),
                    request.readTimeMinutes(),
                    request.tags()
            );

            case TROUBLESHOOTING -> {
                validateErrorCode(request.errorCode());

                yield Post.createTroubleshooting(
                        request.title(),
                        request.status(),
                        request.errorCode(),
                        request.errorMsg(),
                        request.environment(),
                        request.difficulty(),
                        request.problem(),
                        request.investigation(),
                        request.cause(),
                        request.solution(),
                        request.displayDate(),
                        request.tags()
                );
            }
        };

        Post savedPost = postRepository.save(post);

        return PostResponse.from(savedPost);
    }

    // 게시글 단건 조회
    @Transactional(readOnly = true)
    public PostResponse getPost(Long id) {

        Post post = findPostById(id);

        return PostResponse.from(post);
    }

    // 게시글 목록 조회
    @Transactional(readOnly = true)
    public List<PostResponse> getPosts(PostType postType) {

        List<Post> posts;

        if (postType == null) {
            posts = postRepository.findAllByOrderByCreatedAtDescIdDesc();
        } else {
            posts = postRepository
                    .findAllByPostTypeOrderByCreatedAtDescIdDesc(postType);
        }

        return posts.stream()
                .map(PostResponse::from)
                .toList();
    }

    // 게시글 수정
    @Transactional
    public PostResponse updatePost(Long id, PostRequest request) {

        Post post = findPostById(id);

        if (post.getPostType() != request.postType()) {
            throw new InvalidPostException("게시글 유형은 변경할 수 없습니다.");
        }

        switch (post.getPostType()) {

            case BLOG -> post.updateBlog(
                    request.title(),
                    request.summary(),
                    request.content(),
                    request.category(),
                    request.displayDate(),
                    request.readTimeMinutes(),
                    request.tags()
            );

            case TROUBLESHOOTING -> {
                validateErrorCode(request.errorCode());

                post.updateTroubleshooting(
                        request.title(),
                        request.status(),
                        request.errorCode(),
                        request.errorMsg(),
                        request.environment(),
                        request.difficulty(),
                        request.problem(),
                        request.investigation(),
                        request.cause(),
                        request.solution(),
                        request.displayDate(),
                        request.tags()
                );
            }
        }

        postRepository.flush();

        return PostResponse.from(post);
    }

    // 게시글 삭제
    @Transactional
    public void deletePost(Long id) {

        Post post = findPostById(id);

        postRepository.delete(post);
    }

    // 게시글 조회 및 존재 여부 확인
    private Post findPostById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(PostNotFoundException::new);
    }

    // 트러블슈팅 오류 코드 필수 검증
    private void validateErrorCode(String errorCode) {
        if (errorCode == null || errorCode.isBlank()) {
            throw new InvalidPostException("트러블슈팅 오류 코드는 필수입니다.");
        }
    }
}
