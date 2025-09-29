package uz.pdp.resttemplate2.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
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
    private final RestTemplate restTemplate;

    @Value("${posts.saveAllUrl}")
    private String saveAllUrl;

    @Value("${posts.getAllByCommentIdUrl}")
    private String getAllByCommentIdUrl;

    public PostServiceImpl(PostRepository postRepository, RestTemplate restTemplate) {
        this.postRepository = postRepository;
        this.restTemplate = restTemplate;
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
        Void done = restTemplate.postForObject(saveAllUrl, dtos, Void.class);
        log.info("Comments saved successfully: {}", done);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Comment> getCommentsByPostId(Integer postId) {
//        ResponseEntity<List> entity = restTemplate.getForEntity(url, List.class, postId);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json");
        headers.set(HttpHeaders.CONTENT_TYPE, "application/json");
        headers.setBearerAuth("your_token_here"); // If authentication is needed

        ResponseEntity<List<Comment>> exchange = restTemplate.exchange(
                getAllByCommentIdUrl,
                HttpMethod.GET,
                new HttpEntity<>(headers), //                HttpEntity.EMPTY,
                new ParameterizedTypeReference<List<Comment>>() {
                },
                postId
        );

        return exchange.getBody();
    }
}
