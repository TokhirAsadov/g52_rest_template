package uz.pdp.resttemplate2.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import uz.pdp.resttemplate2.dto.Comment;
import uz.pdp.resttemplate2.dto.CommentCreateDTO;

import java.util.List;

@FeignClient(name = "CommentClient", url = "http://localhost:9595/api/comments")
public interface CommentClient {

    @PostMapping("/saveAll")
    ResponseEntity<Void> createList(@RequestBody List<CommentCreateDTO> dtos);

    @GetMapping("/{id}/post")
    ResponseEntity<List<Comment>> getAllByPostId(@PathVariable Integer id);

}
