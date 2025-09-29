package uz.pdp.resttemplate2.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import uz.pdp.resttemplate2.client.CommentClient;
import uz.pdp.resttemplate2.dto.Comment;
import uz.pdp.resttemplate2.dto.CommentCreateDTO;
import uz.pdp.resttemplate2.dto.PostCreatorDto;
import uz.pdp.resttemplate2.dto.PostResponseDto;
import uz.pdp.resttemplate2.entity.Post;
import uz.pdp.resttemplate2.repository.PostRepository;
import uz.pdp.resttemplate2.service.PostService;

import java.util.List;

@Service
@Slf4j
public class PostServiceImpl implements PostService {
    private final PostRepository postRepository;
    private final CommentClient commentClient;

    @Value("${posts.saveAllUrl}")
    private String saveAllUrl;

    @Value("${posts.getAllByCommentIdUrl}")
    private String getAllByCommentIdUrl;

    public PostServiceImpl(PostRepository postRepository, CommentClient commentClient) {
        this.postRepository = postRepository;
        this.commentClient = commentClient;
    }


    @Override
    public void create(PostCreatorDto dto) {
        postRepository.save(
                Post.builder()
                        .title(dto.title())
                        .body(dto.body())
                        .build()
        );
    }

    @Override
    public PostResponseDto getById(Integer id) {
        Post post = postRepository.findById(id).orElse(null);
        if (post != null) {
            return PostResponseDto.builder()
                    .id(post.getId())
                    .title(post.getTitle())
                    .body(post.getBody())
                    .build();
        }
        return null;
    }

    @Override
    public void saveComments(List<CommentCreateDTO> dtos) {
        ResponseEntity<Void> responseEntity = commentClient.createList(dtos);
        log.info("Comments saved successfully: {}", responseEntity.getBody());
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Comment> getCommentsByPostId(Integer postId) {
        ResponseEntity<List<Comment>> responseEntity = commentClient.getAllByPostId(postId);
        log.info("CommentList is retrieved: {}", responseEntity.getBody());
        return responseEntity.getBody();
    }
}
