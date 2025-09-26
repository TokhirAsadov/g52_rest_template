package uz.pdp.resttemplate2.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    public PostServiceImpl(PostRepository postRepository) {
        this.postRepository = postRepository;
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
        String url = "http://localhost:9595/api/comments/saveAll";
        RestTemplate restTemplate = new RestTemplate();

        Void done = restTemplate.postForObject(url, dtos, Void.class);
        log.info("Comments saved successfully: {}", done);
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Comment> getCommentsByPostId(Integer postId) {
        String url = "http://localhost:9595/api/comments/{0}/post";
        RestTemplate restTemplate = new RestTemplate();
//        ResponseEntity<List> entity = restTemplate.getForEntity(url, List.class, postId);

        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json");
        headers.set(HttpHeaders.CONTENT_TYPE, "application/json");
        headers.setBearerAuth("your_token_here"); // If authentication is needed

        ResponseEntity<List<Comment>> exchange = restTemplate.exchange(
                url,
                HttpMethod.GET,
                new HttpEntity<>(headers), //                HttpEntity.EMPTY,
                new ParameterizedTypeReference<List<Comment>>() {
                },
                postId
        );

        return exchange.getBody();
    }
}
