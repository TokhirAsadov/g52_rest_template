package uz.pdp.resttemplate2.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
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
    private final WebClient webClient;

    @Value("${posts.saveAllUrl}")
    private String saveAllUrl;

    @Value("${posts.getAllByCommentIdUrl}")
    private String getAllByCommentIdUrl;

    public PostServiceImpl(PostRepository postRepository, WebClient webClient) {
        this.postRepository = postRepository;
        this.webClient = webClient;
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
        Void done = webClient.post()
                .uri(saveAllUrl)
                .bodyValue(dtos)
                .headers(httpHeaders -> {
                    httpHeaders.set("Accept", "application/json");
                    httpHeaders.set(HttpHeaders.CONTENT_TYPE, "application/json");
                    httpHeaders.setBearerAuth("your_token_here"); // If authentication is needed
                })
                .retrieve()
                .bodyToMono(Void.class)
                .block();
        log.info("Comments saved successfully: {}", done);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Comment> getCommentsByPostId(Integer postId) {
        List<Comment> commentList = webClient.get()
                .uri(getAllByCommentIdUrl, postId)
                .retrieve()
                .bodyToMono(new ParameterizedTypeReference<List<Comment>>() {
                })
                .block();
        log.info("CommentList is retrieved: {}", commentList);
        return commentList;
    }
}
