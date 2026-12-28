package cloud.seungho.homepage.post.controller;

import cloud.seungho.homepage.post.dto.PostRequest;
import cloud.seungho.homepage.post.dto.PostResponse;
import cloud.seungho.homepage.post.entity.PostType;
import cloud.seungho.homepage.post.service.PostService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    // 게시글 목록 조회
    @GetMapping
    public ResponseEntity<List<PostResponse>> getPosts(
            @RequestParam(name = "type", required = false) PostType postType
    ) {
        return ResponseEntity.ok(postService.getPosts(postType));
    }

    // 게시글 단건 조회
    @GetMapping("/{id}")
    public ResponseEntity<PostResponse> getPost(
            @PathVariable("id") Long id
    ) {
        return ResponseEntity.ok(postService.getPost(id));
    }

    // 게시글 생성
    @PostMapping
    public ResponseEntity<PostResponse> createPost(
            @Valid @RequestBody PostRequest request
    ) {
        PostResponse response = postService.createPost(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // 게시글 수정
    @PutMapping("/{id}")
    public ResponseEntity<PostResponse> updatePost(
            @PathVariable("id") Long id,
            @Valid @RequestBody PostRequest request
    ) {
        PostResponse response = postService.updatePost(id, request);

        return ResponseEntity.ok(response);
    }

    // 게시글 삭제
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePost(
            @PathVariable("id") Long id
    ) {
        postService.deletePost(id);

        return ResponseEntity.noContent().build();
    }
}
