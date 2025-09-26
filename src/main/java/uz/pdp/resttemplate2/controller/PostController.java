package uz.pdp.resttemplate2.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uz.pdp.resttemplate2.dto.Comment;
import uz.pdp.resttemplate2.dto.CommentCreateDTO;
import uz.pdp.resttemplate2.dto.PostCreatorDto;
import uz.pdp.resttemplate2.dto.PostResponseDto;
import uz.pdp.resttemplate2.service.PostService;

import java.util.List;

@RestController
@RequestMapping("/post")
@Slf4j
public class PostController {
    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody PostCreatorDto dto){
        postService.create(dto);
        log.info("Post created: {}", dto);
        return ResponseEntity.status(201).build();
    }
    @PostMapping("/saveComments")
    public ResponseEntity<Void> saveComments(@RequestBody List<CommentCreateDTO> dtos){
        postService.saveComments(dtos);
        log.info("Comments are created: {}", dtos);
        return ResponseEntity.status(201).build();
    }

    @GetMapping("findById/{id}")
    public ResponseEntity<PostResponseDto> getById(@PathVariable Integer id){
        PostResponseDto responseDto = postService.getById(id);
        log.info("Post retrieved with id {}: {}", id, responseDto);
        return ResponseEntity.status(responseDto != null ? 200 : 404).body(responseDto);
    }

    @GetMapping("/getCommentsByPostId/{id}")
    public ResponseEntity<List<Comment>> getCommentsByPostId(@PathVariable Integer id){
        List<Comment> comments = postService.getCommentsByPostId(id);
        log.info("Comments retrieved for post id {}: {}", id, comments);
        return ResponseEntity.status(comments != null ? 200 : 404).body(comments);
    }
}
